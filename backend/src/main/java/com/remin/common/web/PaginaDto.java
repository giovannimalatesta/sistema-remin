package com.remin.common.web;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

/** Respuesta paginada estándar de la API. */
public record PaginaDto<T>(List<T> contenido, int pagina, int tamanio, long totalElementos, int totalPaginas) {

    public static <E, T> PaginaDto<T> de(Page<E> page, Function<E, T> mapper) {
        return new PaginaDto<>(page.getContent().stream().map(mapper).toList(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }

    public static <T> PaginaDto<T> de(List<T> contenido, int pagina, int tamanio, long total) {
        int totalPaginas = tamanio == 0 ? 0 : (int) Math.ceil((double) total / tamanio);
        return new PaginaDto<>(contenido, pagina, tamanio, total, totalPaginas);
    }
}
