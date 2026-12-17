package com.remin.empleado;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import com.remin.common.security.JwtService;
import com.remin.empleado.Enums.EstadoEmpleado;
import com.remin.empleado.Enums.Rol;
import com.remin.empleado.Enums.TipoDocumento;
import com.remin.propiedad.ModificacionPropiedadRepository;
import com.remin.propiedad.PropiedadRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmpleadoControllerTest {

    @Autowired MockMvc mvc;
    @Autowired EmpleadoRepository empleadoRepo;
    @Autowired ModificacionEmpleadoRepository modRepo;
    @Autowired PropiedadRepository propiedadRepo;
    @Autowired ModificacionPropiedadRepository modPropRepo;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtService jwtService;

    private Empleado gerente;
    private Empleado empleado;
    private String tokenGerente;
    private String tokenEmpleado;

    @BeforeEach
    void setUp() {
        modPropRepo.deleteAll();
        propiedadRepo.deleteAll();
        modRepo.deleteAll();
        empleadoRepo.deleteAll();
        gerente = crear("Martín", "Gómez", "30111222", "gerente@remin.com.ar", "gerente", Rol.GERENTE, EstadoEmpleado.ACTIVO);
        empleado = crear("Lucía", "Fernández", "35222333", "empleado@remin.com.ar", "empleado", Rol.EMPLEADO, EstadoEmpleado.ACTIVO);
        tokenGerente = jwtService.generarToken(gerente);
        tokenEmpleado = jwtService.generarToken(empleado);
    }

    private Empleado crear(String nombre, String apellido, String doc, String email, String user, Rol rol, EstadoEmpleado estado) {
        Empleado e = new Empleado();
        e.setNombre(nombre);
        e.setApellido(apellido);
        e.setTipoDocumento(TipoDocumento.DNI);
        e.setDocumento(doc);
        e.setEmail(email);
        e.setUsername(user);
        e.setClave(passwordEncoder.encode("Clave1234"));
        e.setRol(rol);
        e.setEstado(estado);
        e.setFechaIngreso(LocalDate.of(2026, 1, 10));
        return empleadoRepo.save(e);
    }

    @Test
    void altaDuplicado409YFiltros() throws Exception {
        String datosJson = """
                {"nombre":"Juan","apellido":"Pérez","tipoDocumento":"DNI","documento":"40123456",
                 "telefono":"+54 342 500-1111","email":"jperez@remin.com.ar","username":"jperez",
                 "clave":"Password1","rol":"EMPLEADO","descripcionPersonal":"Asesor"}
                """;
        MockMultipartFile datos = new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                datosJson.getBytes(StandardCharsets.UTF_8));

        mvc.perform(multipart("/api/empleados").file(datos)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenGerente))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensaje").value("Empleado registrado correctamente"))
                .andExpect(jsonPath("$.empleado.username").value("jperez"))
                .andExpect(jsonPath("$.empleado.estado").value("ACTIVO"));

        // Duplicado → 409 con erroresPorCampo
        mvc.perform(multipart("/api/empleados").file(datos)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenGerente))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erroresPorCampo.documento").value("Ya existe un empleado con ese documento"))
                .andExpect(jsonPath("$.erroresPorCampo.email").value("Ya existe un empleado con ese email"))
                .andExpect(jsonPath("$.erroresPorCampo.username").value("El nombre de usuario ya está en uso"));

        // Filtros
        mvc.perform(get("/api/empleados").param("username", "jper")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenGerente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.contenido[0].username").value("jperez"));

        // Empleado recibe 403
        mvc.perform(get("/api/empleados").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenEmpleado))
                .andExpect(status().isForbidden());
    }

    @Test
    void modificarAuditaSinCambios400YAutoproteccionRol() throws Exception {
        String sinCambios = """
                {"nombre":"Lucía","apellido":"Fernández","tipoDocumento":"DNI","documento":"35222333",
                 "telefono":null,"email":"empleado@remin.com.ar","username":"empleado",
                 "rol":"EMPLEADO","descripcionPersonal":null,"eliminarFoto":false}
                """;
        mvc.perform(multipart(HttpMethod.PUT, "/api/empleados/" + empleado.getId())
                        .file(new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                                sinCambios.getBytes(StandardCharsets.UTF_8)))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenGerente))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("No se detectaron cambios"));

        String conCambios = """
                {"nombre":"Lucía María","apellido":"Fernández","tipoDocumento":"DNI","documento":"35222333",
                 "telefono":"+54 342 444-5555","email":"empleado@remin.com.ar","username":"empleado",
                 "rol":"EMPLEADO","descripcionPersonal":"Senior","eliminarFoto":false}
                """;
        mvc.perform(multipart(HttpMethod.PUT, "/api/empleados/" + empleado.getId())
                        .file(new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                                conCambios.getBytes(StandardCharsets.UTF_8)))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenGerente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Los datos del empleado han sido actualizados correctamente"));

        assertThat(modRepo.findByTrabajadorIdOrderByFechaDescHoraDescIdDesc(empleado.getId()))
                .hasSize(1)
                .first()
                .extracting(ModificacionEmpleado::getDescripcionCambio)
                .asString()
                .contains("nombre: 'Lucía' → 'Lucía María'");

        // Gerente no puede quitarse su propio rol
        String quitarRol = """
                {"nombre":"Martín","apellido":"Gómez","tipoDocumento":"DNI","documento":"30111222",
                 "telefono":null,"email":"gerente@remin.com.ar","username":"gerente",
                 "rol":"EMPLEADO","descripcionPersonal":null,"eliminarFoto":false}
                """;
        mvc.perform(multipart(HttpMethod.PUT, "/api/empleados/" + gerente.getId())
                        .file(new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                                quitarRol.getBytes(StandardCharsets.UTF_8)))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenGerente))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erroresPorCampo.rol").value("No puede quitarse a sí mismo el rol de gerente"));
    }

    @Test
    void cambiarEstadoAuditaMailSimuladoYAutoproteccion() throws Exception {
        // Gerente no puede desactivarse a sí mismo
        mvc.perform(patch("/api/empleados/" + gerente.getId() + "/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"INACTIVO\"}")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenGerente))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("No puede desactivar su propio usuario"));

        // Desactivar empleado
        mvc.perform(patch("/api/empleados/" + empleado.getId() + "/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"INACTIVO\"}")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenGerente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("El estado del empleado ha sido actualizado"))
                .andExpect(jsonPath("$.empleado.estado").value("INACTIVO"));

        // Reactivar empleado → correoSimulado presente
        mvc.perform(patch("/api/empleados/" + empleado.getId() + "/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"ACTIVO\"}")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenGerente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.empleado.estado").value("ACTIVO"))
                .andExpect(jsonPath("$.correoSimulado").value("empleado@remin.com.ar"));

        assertThat(modRepo.findByTrabajadorIdOrderByFechaDescHoraDescIdDesc(empleado.getId())).hasSize(2);
    }
}
