package com.remin.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import com.remin.empleado.Empleado;
import com.remin.empleado.EmpleadoRepository;
import com.remin.empleado.Enums.EstadoEmpleado;
import com.remin.empleado.Enums.Rol;
import com.remin.empleado.Enums.TipoDocumento;
import com.remin.empleado.ModificacionEmpleadoRepository;
import com.remin.propiedad.ModificacionPropiedadRepository;
import com.remin.propiedad.PropiedadRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PerfilControllerTest {

    @Autowired MockMvc mvc;
    @Autowired EmpleadoRepository empleadoRepo;
    @Autowired ModificacionEmpleadoRepository modRepo;
    @Autowired PropiedadRepository propiedadRepo;
    @Autowired ModificacionPropiedadRepository modPropRepo;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtService jwtService;

    private Empleado empleado;
    private String token;

    @BeforeEach
    void setUp() {
        modPropRepo.deleteAll();
        propiedadRepo.deleteAll();
        modRepo.deleteAll();
        empleadoRepo.deleteAll();
        empleado = new Empleado();
        empleado.setNombre("Lucía");
        empleado.setApellido("Fernández");
        empleado.setTipoDocumento(TipoDocumento.DNI);
        empleado.setDocumento("35222333");
        empleado.setEmail("empleado@remin.com.ar");
        empleado.setUsername("empleado");
        empleado.setClave(passwordEncoder.encode("Empleado123"));
        empleado.setRol(Rol.EMPLEADO);
        empleado.setEstado(EstadoEmpleado.ACTIVO);
        empleado.setFechaIngreso(LocalDate.of(2026, 1, 10));
        empleado = empleadoRepo.save(empleado);
        token = jwtService.generarToken(empleado);
    }

    @Test
    void verYActualizarPerfilSinAuditoria() throws Exception {
        mvc.perform(get("/api/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("empleado"));

        String datos = """
                {"nombre":"Lucía","apellido":"Fernández","telefono":"+54 342 999-0000",
                 "email":"lucia.nueva@remin.com.ar","descripcionPersonal":"Actualizado","eliminarFoto":false}
                """;
        mvc.perform(multipart(HttpMethod.PUT, "/api/perfil")
                        .file(new MockMultipartFile("datos", "", MediaType.APPLICATION_JSON_VALUE,
                                datos.getBytes(StandardCharsets.UTF_8)))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Sus datos han sido actualizados correctamente"))
                .andExpect(jsonPath("$.empleado.email").value("lucia.nueva@remin.com.ar"));

        assertThat(modRepo.count()).isZero();
    }

    @Test
    void cambiarClaveValidacionesYExito() throws Exception {
        // Clave actual incorrecta
        mvc.perform(put("/api/perfil/clave")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"claveActual\":\"Mal12345\",\"claveNueva\":\"Nueva1234\",\"confirmacion\":\"Nueva1234\"}")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erroresPorCampo.claveActual").value("La contraseña actual es incorrecta"));

        // Confirmación no coincide
        mvc.perform(put("/api/perfil/clave")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"claveActual\":\"Empleado123\",\"claveNueva\":\"Nueva1234\",\"confirmacion\":\"Otra1234\"}")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erroresPorCampo.confirmacion").value("Las contraseñas no coinciden"));

        // Igual a la actual
        mvc.perform(put("/api/perfil/clave")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"claveActual\":\"Empleado123\",\"claveNueva\":\"Empleado123\",\"confirmacion\":\"Empleado123\"}")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erroresPorCampo.claveNueva").value("La nueva contraseña debe ser distinta a la actual"));

        // Éxito
        mvc.perform(put("/api/perfil/clave")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"claveActual\":\"Empleado123\",\"claveNueva\":\"NuevaClave1\",\"confirmacion\":\"NuevaClave1\"}")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Contraseña actualizada correctamente"));
    }
}
