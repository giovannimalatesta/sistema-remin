package com.remin.auth;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.remin.auth.dto.AuthDtos.LoginRequest;
import com.remin.auth.dto.AuthDtos.LoginResponse;
import com.remin.auth.dto.AuthDtos.OlvideClaveRequest;
import com.remin.common.web.MensajeDto;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody(required = false) LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/olvide-clave")
    public MensajeDto olvideClave(@RequestBody(required = false) OlvideClaveRequest request) {
        String ident = request == null ? null : request.identificador();
        return new MensajeDto(authService.olvideClave(ident));
    }
}
