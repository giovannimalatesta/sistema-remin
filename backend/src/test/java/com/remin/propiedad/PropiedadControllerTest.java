package com.remin.propiedad;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.remin.common.security.JwtService;
import com.remin.empleado.Empleado;
import com.remin.empleado.EmpleadoRepository;
import com.remin.empleado.Enums.EstadoEmpleado;
import com.remin.empleado.Enums.Rol;
import com.remin.empleado.Enums.TipoDocumento;
import com.remin.empleado.ModificacionEmpleadoRepository;
import com.remin.propiedad.PropiedadEnums.EstadoPropiedad;
import com.remin.propiedad.PropiedadEnums.Moneda;
import com.remin.propiedad.PropiedadEnums.Operacion;
import com.remin.propiedad.PropiedadEnums.TipoPropiedad;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PropiedadControllerTest {

    // PNG mínimo válido (magic bytes 89 50 4E 47)
    private static final byte[] PNG_BYTES = new byte[] {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00, 0x00, 0x0D
    };

    @Autowired MockMvc mvc;
    @Autowired PropiedadRepository propiedadRepo;
    @Autowired ModificacionPropiedadRepository modRepo;
    @Autowired ModificacionEmpleadoRepository modEmpRepo;
    @Autowired EmpleadoRepository empleadoRepo;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtService jwtService;
    @Autowired ObjectMapper objectMapper;

    private Empleado autor;
    private String token;

    @BeforeEach
    void setUp() {
        modRepo.deleteAll();
        propiedadRepo.deleteAll();
        modEmpRepo.deleteAll();
        empleadoRepo.deleteAll();

        Empleado emp = new Empleado();
        emp.setNombre("Lucía");
        emp.setApellido("Fernández");
        emp.setTipoDocumento(TipoDocumento.DNI);
        emp.setDocumento("35222333");
        emp.setEmail("empleado@remin.com.ar");
        emp.setUsername("empleado");
        emp.setClave(passwordEncoder.encode("Empleado123"));
        emp.setRol(Rol.EMPLEADO);
        emp.setEstado(EstadoEmpleado.ACTIVO);
        emp.setFechaIngreso(LocalDate.of(2026, 1, 1));
        autor = empleadoRepo.save(emp);
        token = jwtService.generarToken(autor);
    }

    @Test
    void altaMultipartModificarConYSinMotivoYHistorial() throws Exception {
        String altaJson = """
                {"tipo":"CASA","direccion":"Bv. Gálvez 1500","cantHabitaciones":3,"cantCocheras":2,
                 "descripcion":"Excelente casa en Candioti Sur","moneda":"USD","precio":120000,
                 "operacion":"VENTA","estado":"ACTIVA","destacada":false,"indicePrincipal":1}
                """;
        MockMultipartFile datos = new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                altaJson.getBytes(StandardCharsets.UTF_8));
        MockMultipartFile foto1 = new MockMultipartFile("fotos", "frente.png", "image/png", PNG_BYTES);
        MockMultipartFile foto2 = new MockMultipartFile("fotos", "living.png", "image/png", PNG_BYTES);

        MvcResult res = mvc.perform(multipart("/api/propiedades")
                        .file(datos).file(foto1).file(foto2)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensaje").value("Propiedad añadida con éxito"))
                .andExpect(jsonPath("$.propiedad.imagenes.length()").value(2))
                .andExpect(jsonPath("$.propiedad.imagenes[1].esPrincipal").value(true))
                .andReturn();

        JsonNode body = objectMapper.readTree(res.getResponse().getContentAsString());
        long propId = body.get("propiedad").get("id").asLong();
        String rutaPrincipal = body.get("propiedad").get("fotoPrincipal").asText();

        // Proxy de archivo sirve la imagen públicamente
        mvc.perform(get("/api/archivos/" + rutaPrincipal))
                .andExpect(status().isOk());

        // Historial inicialmente vacío (D5)
        mvc.perform(get("/api/propiedades/" + propId + "/historial")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        // Cambio a VENDIDA sin motivo → 400
        String sinMotivo = """
                {"tipo":"CASA","direccion":"Bv. Gálvez 1500","cantHabitaciones":3,"cantCocheras":2,
                 "descripcion":"Excelente casa en Candioti Sur","moneda":"USD","precio":115000,
                 "operacion":"VENTA","estado":"VENDIDA","destacada":false,"motivo":""}
                """;
        mvc.perform(multipart(HttpMethod.PUT, "/api/propiedades/" + propId)
                        .file(new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                                sinMotivo.getBytes(StandardCharsets.UTF_8)))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erroresPorCampo.motivo").value("Debe indicar el motivo del cambio de estado"));

        // Cambio a VENDIDA con motivo → 200 y crea historial
        String conMotivo = """
                {"tipo":"CASA","direccion":"Bv. Gálvez 1500","cantHabitaciones":3,"cantCocheras":2,
                 "descripcion":"Excelente casa en Candioti Sur","moneda":"USD","precio":115000,
                 "operacion":"VENTA","estado":"VENDIDA","destacada":false,"motivo":"Escritura firmada"}
                """;
        mvc.perform(multipart(HttpMethod.PUT, "/api/propiedades/" + propId)
                        .file(new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                                conMotivo.getBytes(StandardCharsets.UTF_8)))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Los datos han sido modificados exitosamente"))
                .andExpect(jsonPath("$.propiedad.estado").value("VENDIDA"));

        // Historial muestra el cambio con antes→después y motivo
        mvc.perform(get("/api/propiedades/" + propId + "/historial")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].username").value("empleado"))
                .andExpect(jsonPath("$[0].detalle").value(org.hamcrest.Matchers.allOf(
                        org.hamcrest.Matchers.containsString("precio: '120000' → '115000'"),
                        org.hamcrest.Matchers.containsString("estado: 'ACTIVA' → 'VENDIDA' (motivo: Escritura firmada)"))));

        // Id inexistente → 404
        mvc.perform(get("/api/propiedades/999999").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("La propiedad no existe"));
    }

    @Test
    void accesoPublicoSoloMuestraActivasYProtegeHistorialYEscritura() throws Exception {
        Propiedad activa = crearPropiedad("Bv. Gálvez 100", EstadoPropiedad.ACTIVA);
        Propiedad archivada = crearPropiedad("San Martín 200", EstadoPropiedad.ARCHIVADA);
        Propiedad vendida = crearPropiedad("Urquiza 300", EstadoPropiedad.VENDIDA);

        // Anónimo en catálogo (con query params exactos del frontend): solo ve ACTIVA
        mvc.perform(get("/api/propiedades")
                        .param("orden", "RECIENTES")
                        .param("page", "0")
                        .param("size", "16"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.contenido[0].id").value(activa.getId()));

        // Anónimo pasando ?estado=ARCHIVADA o VENDIDA: igualmente forzado a ACTIVA
        mvc.perform(get("/api/propiedades").param("estado", "ARCHIVADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.contenido[0].estado").value("ACTIVA"));

        mvc.perform(get("/api/propiedades").param("estado", "VENDIDA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.contenido[0].estado").value("ACTIVA"));

        // Anónimo en detalle: 200 para ACTIVA, 404 para ARCHIVADA y VENDIDA
        mvc.perform(get("/api/propiedades/" + activa.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.direccion").value("Bv. Gálvez 100"));

        mvc.perform(get("/api/propiedades/" + archivada.getId()))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/propiedades/" + vendida.getId()))
                .andExpect(status().isNotFound());

        // Anónimo en historial y escritura → 401
        mvc.perform(get("/api/propiedades/" + activa.getId() + "/historial"))
                .andExpect(status().isUnauthorized());

        mvc.perform(multipart("/api/propiedades")
                        .file(new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE, "{}".getBytes())))
                .andExpect(status().isUnauthorized());

        // Autenticado sí puede ver detalle de ARCHIVADA y VENDIDA
        mvc.perform(get("/api/propiedades/" + archivada.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
    }

    private Propiedad crearPropiedad(String direccion, EstadoPropiedad estado) {
        Propiedad p = new Propiedad();
        p.setTipo(TipoPropiedad.CASA);
        p.setDireccion(direccion);
        p.setCantHabitaciones(3);
        p.setCantCocheras(1);
        p.setDescripcion("Descripción de prueba");
        p.setMoneda(Moneda.USD);
        p.setPrecio(new BigDecimal("150000.00"));
        p.setOperacion(Operacion.VENTA);
        p.setEstado(estado);
        p.setDestacada(false);
        p.setFechaPublicacion(LocalDate.of(2026, 6, 1));
        p.setEmpleado(autor);
        return propiedadRepo.save(p);
    }
}
