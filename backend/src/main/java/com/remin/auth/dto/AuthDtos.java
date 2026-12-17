package com.remin.auth.dto;

import com.remin.empleado.dto.EmpleadoDtos.UsuarioDto;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(String identificador, String clave) {
    }

    public record LoginResponse(String token, UsuarioDto usuario) {
    }

    public record OlvideClaveRequest(String identificador) {
    }
}
