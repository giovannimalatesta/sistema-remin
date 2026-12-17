package com.remin.common.error;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;

/** Excepción de negocio con estado HTTP y errores por campo opcionales. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final Map<String, String> erroresPorCampo;

    public ApiException(HttpStatus status, String mensaje, Map<String, String> erroresPorCampo) {
        super(mensaje);
        this.status = status;
        this.erroresPorCampo = erroresPorCampo == null ? Map.of() : new LinkedHashMap<>(erroresPorCampo);
    }

    public ApiException(HttpStatus status, String mensaje) {
        this(status, mensaje, Map.of());
    }

    public static ApiException badRequest(String mensaje) {
        return new ApiException(HttpStatus.BAD_REQUEST, mensaje);
    }

    public static ApiException campo(String campo, String mensaje) {
        return new ApiException(HttpStatus.BAD_REQUEST, mensaje, Map.of(campo, mensaje));
    }

    public static ApiException notFound(String mensaje) {
        return new ApiException(HttpStatus.NOT_FOUND, mensaje);
    }

    public static ApiException conflict(Map<String, String> errores) {
        String msg = errores.size() == 1 ? errores.values().iterator().next() : "Existen datos duplicados";
        return new ApiException(HttpStatus.CONFLICT, msg, errores);
    }

    public static ApiException unauthorized(String mensaje) {
        return new ApiException(HttpStatus.UNAUTHORIZED, mensaje);
    }

    public static ApiException forbidden(String mensaje) {
        return new ApiException(HttpStatus.FORBIDDEN, mensaje);
    }

    public HttpStatus getStatus() {
        return status;
    }

    public Map<String, String> getErroresPorCampo() {
        return erroresPorCampo;
    }
}
