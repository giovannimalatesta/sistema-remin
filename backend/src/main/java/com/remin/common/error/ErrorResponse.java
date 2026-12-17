package com.remin.common.error;

import java.util.Map;

/** Formato único de error de la API. */
public record ErrorResponse(String mensaje, Map<String, String> erroresPorCampo) {

    public static ErrorResponse of(String mensaje) {
        return new ErrorResponse(mensaje, Map.of());
    }
}
