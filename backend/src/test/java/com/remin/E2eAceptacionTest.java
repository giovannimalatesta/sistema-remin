package com.remin;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Clock;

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

import com.remin.common.seed.DataSeeder;
import com.remin.empleado.EmpleadoRepository;
import com.remin.empleado.ModificacionEmpleadoRepository;
import com.remin.propiedad.ModificacionPropiedadRepository;
import com.remin.propiedad.PropiedadRepository;
import com.remin.storage.StorageService;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Verifica end-to-end los 7 criterios de aceptación de specs/spec.md §6. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class E2eAceptacionTest {

    private static final byte[] PNG_BYTES = new byte[] {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00, 0x00, 0x0D
    };

    @Autowired MockMvc mvc;
    @Autowired EmpleadoRepository empleadoRepo;
    @Autowired ModificacionEmpleadoRepository modEmpRepo;
    @Autowired PropiedadRepository propiedadRepo;
    @Autowired ModificacionPropiedadRepository modPropRepo;
    @Autowired StorageService storage;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired Clock clock;
    @Autowired ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        modPropRepo.deleteAll();
        propiedadRepo.deleteAll();
        modEmpRepo.deleteAll();
        empleadoRepo.deleteAll();

        DataSeeder seeder = new DataSeeder(empleadoRepo, propiedadRepo, storage, passwordEncoder, clock,
                "Gerente123", "Empleado123");
        seeder.seedEmpleados();
        seeder.seedPropiedades();
    }

    @Test
    void flujoCompletoAceptacionSpecSeccion6() throws Exception {
        // 1. Login gerente → ve catálogo con 9 propiedades (VENDIDA oculta) y top-4 destacadas primero
        String tokenGerente = login("gerente", "Gerente123");
        mvc.perform(get("/api/propiedades").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenGerente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(9))
                .andExpect(jsonPath("$.contenido[0].destacada").value(true))
                .andExpect(jsonPath("$.contenido[1].destacada").value(true))
                .andExpect(jsonPath("$.contenido[2].destacada").value(true))
                .andExpect(jsonPath("$.contenido[3].destacada").value(true));

        // 2. Alta de empleado jperez → aparece en lista; duplicado da 409
        String jperezJson = """
                {"nombre":"Juan","apellido":"Pérez","tipoDocumento":"DNI","documento":"41222333",
                 "telefono":"+54 342 400-1234","email":"jperez@remin.com.ar","username":"jperez",
                 "clave":"Jperez123","rol":"EMPLEADO","descripcionPersonal":"Agente"}
                """;
        MockMultipartFile jperezPart = new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                jperezJson.getBytes(StandardCharsets.UTF_8));
        MvcResult altaEmp = mvc.perform(multipart("/api/empleados").file(jperezPart)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenGerente))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensaje").value("Empleado registrado correctamente"))
                .andReturn();
        long jperezId = objectMapper.readTree(altaEmp.getResponse().getContentAsString())
                .get("empleado").get("id").asLong();

        mvc.perform(multipart("/api/empleados").file(jperezPart)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenGerente))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erroresPorCampo.username").value("El nombre de usuario ya está en uso"));

        // 3. Desactivar jperez → no puede loguear; reactivar → devuelve correoSimulado
        mvc.perform(patch("/api/empleados/" + jperezId + "/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"INACTIVO\"}")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenGerente))
                .andExpect(status().isOk());

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identificador\":\"jperez\",\"clave\":\"Jperez123\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("El usuario se encuentra inactivo. Contacte al gerente"));

        mvc.perform(patch("/api/empleados/" + jperezId + "/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"ACTIVO\"}")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenGerente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correoSimulado").value("jperez@remin.com.ar"));

        // 4. Login empleado → /api/empleados inaccesible (403)
        String tokenEmpleado = login("empleado", "Empleado123");
        mvc.perform(get("/api/empleados").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenEmpleado))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje").value("No tiene permisos para realizar esta acción"));

        // 5. Alta de propiedad con 2 fotos → éxito, fotos accesibles por /api/archivos/...
        String propJson = """
                {"tipo":"DEPARTAMENTO","direccion":"San Jerónimo 2100","cantHabitaciones":2,"cantCocheras":1,
                 "descripcion":"Depto céntrico con balcón","moneda":"USD","precio":120000,
                 "operacion":"VENTA","estado":"ACTIVA","destacada":false,"indicePrincipal":0}
                """;
        MvcResult altaProp = mvc.perform(multipart("/api/propiedades")
                        .file(new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                                propJson.getBytes(StandardCharsets.UTF_8)))
                        .file(new MockMultipartFile("fotos", "a.png", "image/png", PNG_BYTES))
                        .file(new MockMultipartFile("fotos", "b.png", "image/png", PNG_BYTES))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenEmpleado))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensaje").value("Propiedad añadida con éxito"))
                .andReturn();
        JsonNode propNode = objectMapper.readTree(altaProp.getResponse().getContentAsString()).get("propiedad");
        long propId = propNode.get("id").asLong();
        String fotoPrincipal = propNode.get("fotoPrincipal").asText();

        mvc.perform(get("/api/archivos/" + fotoPrincipal)).andExpect(status().isOk());

        // 6. Modificar precio + estado a VENDIDA sin motivo → 400; con motivo → 200 y desaparece del catálogo default
        String sinMotivo = """
                {"tipo":"DEPARTAMENTO","direccion":"San Jerónimo 2100","cantHabitaciones":2,"cantCocheras":1,
                 "descripcion":"Depto céntrico con balcón","moneda":"USD","precio":115000,
                 "operacion":"VENTA","estado":"VENDIDA","destacada":false,"motivo":""}
                """;
        mvc.perform(multipart(HttpMethod.PUT, "/api/propiedades/" + propId)
                        .file(new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                                sinMotivo.getBytes(StandardCharsets.UTF_8)))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenEmpleado))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erroresPorCampo.motivo").value("Debe indicar el motivo del cambio de estado"));

        String conMotivo = """
                {"tipo":"DEPARTAMENTO","direccion":"San Jerónimo 2100","cantHabitaciones":2,"cantCocheras":1,
                 "descripcion":"Depto céntrico con balcón","moneda":"USD","precio":115000,
                 "operacion":"VENTA","estado":"VENDIDA","destacada":false,"motivo":"Venta cerrada"}
                """;
        mvc.perform(multipart(HttpMethod.PUT, "/api/propiedades/" + propId)
                        .file(new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                                conMotivo.getBytes(StandardCharsets.UTF_8)))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenEmpleado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Los datos han sido modificados exitosamente"));

        // Catálogo por defecto vuelve a tener 9 (la nueva vendida queda oculta)
        mvc.perform(get("/api/propiedades").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenEmpleado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(9));

        // 7. Historial muestra antes→después y motivo
        mvc.perform(get("/api/propiedades/" + propId + "/historial")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenEmpleado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].detalle").value(allOf(
                        containsString("precio: '120000' → '115000'"),
                        containsString("estado: 'ACTIVA' → 'VENDIDA' (motivo: Venta cerrada)"))));
    }

    private String login(String user, String clave) throws Exception {
        MvcResult res = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identificador\":\"" + user + "\",\"clave\":\"" + clave + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("token").asText();
    }
}
