package com.remin.auth;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.remin.auth.dto.AuthDtos.LoginRequest;
import com.remin.auth.dto.AuthDtos.LoginResponse;
import com.remin.common.error.ApiException;
import com.remin.common.mail.MailSimulado;
import com.remin.common.security.JwtAuthFilter;
import com.remin.common.security.JwtService;
import com.remin.empleado.Empleado;
import com.remin.empleado.EmpleadoRepository;
import com.remin.empleado.dto.EmpleadoDtos.UsuarioDto;

@Service
public class AuthService {

    public static final String MSG_CAMPOS_VACIOS = "Debe ingresar usuario y contraseña";
    public static final String MSG_CREDENCIALES = "Usuario o contraseña incorrectos";
    public static final String MSG_OLVIDE = "Si el usuario existe, se envió un correo con instrucciones para restablecer la contraseña";

    private final EmpleadoRepository empleadoRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final MailSimulado mailSimulado;

    public AuthService(EmpleadoRepository empleadoRepo, PasswordEncoder passwordEncoder,
            JwtService jwtService, MailSimulado mailSimulado) {
        this.empleadoRepo = empleadoRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.mailSimulado = mailSimulado;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        if (req == null || req.identificador() == null || req.identificador().isBlank()
                || req.clave() == null || req.clave().isBlank()) {
            throw ApiException.badRequest(MSG_CAMPOS_VACIOS);
        }
        String ident = req.identificador().trim().toLowerCase(Locale.ROOT);
        Empleado empleado = empleadoRepo.findByUsername(ident)
                .or(() -> empleadoRepo.findByEmail(ident))
                .orElseThrow(() -> ApiException.unauthorized(MSG_CREDENCIALES));

        if (!passwordEncoder.matches(req.clave(), empleado.getClave())) {
            throw ApiException.unauthorized(MSG_CREDENCIALES);
        }
        if (!empleado.isActivo()) {
            throw ApiException.unauthorized(JwtAuthFilter.MSG_INACTIVO);
        }

        String token = jwtService.generarToken(empleado);
        return new LoginResponse(token, UsuarioDto.de(empleado));
    }

    @Transactional(readOnly = true)
    public String olvideClave(String identificador) {
        if (identificador != null && !identificador.isBlank()) {
            String ident = identificador.trim().toLowerCase(Locale.ROOT);
            empleadoRepo.findByUsername(ident)
                    .or(() -> empleadoRepo.findByEmail(ident))
                    .filter(Empleado::isActivo)
                    .ifPresent(e -> mailSimulado.enviarRestablecimientoClave(e.getEmail(), e.getUsername()));
        }
        return MSG_OLVIDE;
    }
}
