package com.remin.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.remin.empleado.Empleado;
import com.remin.empleado.EmpleadoRepository;
import com.remin.empleado.Enums.EstadoEmpleado;
import com.remin.empleado.Enums.Rol;
import com.remin.empleado.Enums.TipoDocumento;
import com.remin.empleado.ModificacionEmpleadoRepository;
import com.remin.propiedad.ModificacionPropiedadRepository;
import com.remin.propiedad.PropiedadRepository;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired MockMvc mvc;
    @Autowired EmpleadoRepository empleadoRepo;
    @Autowired ModificacionEmpleadoRepository modEmpRepo;
    @Autowired PropiedadRepository propiedadRepo;
    @Autowired ModificacionPropiedadRepository modPropRepo;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired ObjectMapper objectMapper;

    private Empleado gerente;
    private Empleado empleado;

    @BeforeEach
    void setUp() {
        modPropRepo.deleteAll();
        propiedadRepo.deleteAll();
        modEmpRepo.deleteAll();
        empleadoRepo.deleteAll();
        gerente = crear("gerente", "gerente@remin.com.ar", "30111222", Rol.GERENTE, EstadoEmpleado.ACTIVO, "Gerente123");
        empleado = crear("empleado", "empleado@remin.com.ar", "35222333", Rol.EMPLEADO, EstadoEmpleado.ACTIVO, "Empleado123");
    }

    private Empleado crear(String user, String email, String doc, Rol rol, EstadoEmpleado estado, String clave) {
        Empleado e = new Empleado();
        e.setNombre("Test");
        e.setApellido("User");
        e.setTipoDocumento(TipoDocumento.DNI);
        e.setDocumento(doc);
        e.setEmail(email);
        e.setUsername(user);
        e.setClave(passwordEncoder.encode(clave));
        e.setRol(rol);
        e.setEstado(estado);
        e.setFechaIngreso(LocalDate.of(2026, 1, 10));
        return empleadoRepo.save(e);
    }

    @Test
    void loginConUsernameYEmailOk() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identificador\":\"gerente\",\"clave\":\"Gerente123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.username").value("gerente"))
                .andExpect(jsonPath("$.usuario.rol").value("GERENTE"));

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identificador\":\"EMPLEADO@REMIN.COM.AR\",\"clave\":\"Empleado123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.username").value("empleado"));
    }

    @Test
    void loginErroresValidacionCredencialesEInactivo() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identificador\":\"\",\"clave\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Debe ingresar usuario y contraseña"));

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identificador\":\"gerente\",\"clave\":\"Mala1234\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Usuario o contraseña incorrectos"));

        empleado.setEstado(EstadoEmpleado.INACTIVO);
        empleadoRepo.save(empleado);

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identificador\":\"empleado\",\"clave\":\"Empleado123\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("El usuario se encuentra inactivo. Contacte al gerente"));
    }

    @Test
    void tokenDeUsuarioDesactivadoDevuelve401YEmpleadoEnRutaGerenteDevuelve403() throws Exception {
        MvcResult res = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identificador\":\"empleado\",\"clave\":\"Empleado123\"}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        String token = json.get("token").asText();

        // Sin token → 401
        mvc.perform(get("/api/empleados"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Debe iniciar sesión"));

        // EMPLEADO en /api/empleados → 403
        mvc.perform(get("/api/empleados").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje").value("No tiene permisos para realizar esta acción"));

        // Desactivar usuario → siguiente request devuelve 401 con mensaje inactivo
        empleado.setEstado(EstadoEmpleado.INACTIVO);
        empleadoRepo.save(empleado);

        mvc.perform(get("/api/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("El usuario se encuentra inactivo. Contacte al gerente"));
    }

    @Test
    void olvideClaveSiempreResponde200() throws Exception {
        mvc.perform(post("/api/auth/olvide-clave")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identificador\":\"noexiste\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value(AuthService.MSG_OLVIDE));
    }
}
