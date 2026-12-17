package com.remin.storage;

import org.springframework.web.multipart.MultipartFile;

/** Abstracción de almacenamiento de archivos (local o Railway Bucket S3). */
public interface StorageService {

    /** Valida y guarda una imagen subida. Devuelve la clave relativa {@code <carpeta>/<uuid>.<ext>}. */
    String guardar(MultipartFile archivo, String carpeta);

    /** Guarda bytes generados por el sistema (ej. placeholders del seed). */
    String guardarBytes(byte[] contenido, String carpeta, String extension, String contentType);

    RecursoArchivo leer(String clave);

    void eliminar(String clave);
}
