package com.remin.storage;

import java.util.concurrent.TimeUnit;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.remin.common.error.ApiException;

/** Proxy público de imágenes (los buckets de Railway son privados). */
@RestController
@RequestMapping("/api/archivos")
public class ArchivoController {

    private final StorageService storage;

    public ArchivoController(StorageService storage) {
        this.storage = storage;
    }

    @GetMapping("/{carpeta}/{nombre}")
    public ResponseEntity<InputStreamResource> servir(@PathVariable String carpeta, @PathVariable String nombre) {
        if (!ArchivoValidator.CARPETAS.contains(carpeta) || !ArchivoValidator.NOMBRE.matcher(nombre).matches()) {
            throw ApiException.notFound("Archivo no encontrado");
        }
        RecursoArchivo r = storage.leer(carpeta + "/" + nombre);
        ResponseEntity.BodyBuilder b = ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(r.contentType()))
                .cacheControl(CacheControl.maxAge(86400, TimeUnit.SECONDS).cachePublic())
                .header("X-Content-Type-Options", "nosniff")
                .header("Content-Security-Policy", "default-src 'none'; style-src 'unsafe-inline'; img-src data:");
        if (r.tamanio() >= 0) {
            b.contentLength(r.tamanio());
        }
        return b.body(new InputStreamResource(r.stream()));
    }
}
