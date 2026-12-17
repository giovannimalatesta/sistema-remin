package com.remin.common.web;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.remin.common.error.ApiException;
import com.remin.common.error.GlobalExceptionHandler;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import tools.jackson.databind.ObjectMapper;

/** Parsea y valida la parte JSON "datos" de requests multipart devolviendo erroresPorCampo estándar. */
@Component
public class DtoValidator {

    private static final Set<String> PRIORIDAD = Set.of("NotBlank", "NotNull", "NotEmpty");

    private final ObjectMapper objectMapper;
    private final Validator validator;

    public DtoValidator(ObjectMapper objectMapper, Validator validator) {
        this.objectMapper = objectMapper;
        this.validator = validator;
    }

    public <T> T leerYValidar(String json, Class<T> tipo) {
        if (json == null || json.isBlank()) {
            throw ApiException.badRequest("La solicitud contiene datos inválidos o incompletos");
        }
        T dto;
        try {
            dto = objectMapper.readValue(json, tipo);
        } catch (Exception e) {
            throw ApiException.badRequest("La solicitud contiene datos inválidos o incompletos");
        }
        validar(dto);
        return dto;
    }

    public <T> void validar(T dto) {
        Set<ConstraintViolation<T>> violaciones = validator.validate(dto);
        if (violaciones.isEmpty()) {
            return;
        }
        Map<String, String> errores = new LinkedHashMap<>();
        for (ConstraintViolation<T> v : violaciones) {
            String campo = v.getPropertyPath().toString();
            String tipo = v.getConstraintDescriptor().getAnnotation().annotationType().getSimpleName();
            if (!errores.containsKey(campo) || PRIORIDAD.contains(tipo)) {
                errores.put(campo, v.getMessage());
            }
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, GlobalExceptionHandler.MSG_VALIDACION, errores);
    }
}
