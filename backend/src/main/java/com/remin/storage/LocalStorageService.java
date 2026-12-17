package com.remin.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.remin.common.error.ApiException;

/** Almacenamiento en disco local (perfil dev). Protegido contra path traversal. */
@Service
@ConditionalOnProperty(name = "app.storage.type", havingValue = "local", matchIfMissing = true)
public class LocalStorageService implements StorageService {

    private static final Logger log = LoggerFactory.getLogger(LocalStorageService.class);
    private final Path raiz;

    public LocalStorageService(@Value("${app.storage.local-dir:./uploads}") String dir) {
        this.raiz = Path.of(dir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(raiz);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo crear el directorio de uploads: " + raiz, e);
        }
        log.info("LocalStorageService activo en {}", raiz);
    }

    @Override
    public String guardar(MultipartFile archivo, String carpeta) {
        ArchivoValidator.validarCarpeta(carpeta);
        String ext = ArchivoValidator.validarImagen(archivo);
        String clave = ArchivoValidator.nuevaClave(carpeta, ext);
        Path destino = resolver(clave);
        try (InputStream in = archivo.getInputStream()) {
            Files.createDirectories(destino.getParent());
            Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar el archivo", e);
        }
        return clave;
    }

    @Override
    public String guardarBytes(byte[] contenido, String carpeta, String extension, String contentType) {
        ArchivoValidator.validarCarpeta(carpeta);
        String clave = ArchivoValidator.nuevaClave(carpeta, extension);
        Path destino = resolver(clave);
        try {
            Files.createDirectories(destino.getParent());
            Files.write(destino, contenido);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar el archivo", e);
        }
        return clave;
    }

    @Override
    public RecursoArchivo leer(String clave) {
        ArchivoValidator.validarClave(clave);
        Path p = resolver(clave);
        if (!Files.isRegularFile(p)) {
            throw ApiException.notFound("Archivo no encontrado");
        }
        try {
            return new RecursoArchivo(Files.newInputStream(p), ArchivoValidator.contentType(clave), Files.size(p));
        } catch (IOException e) {
            throw ApiException.notFound("Archivo no encontrado");
        }
    }

    @Override
    public void eliminar(String clave) {
        if (clave == null) {
            return;
        }
        try {
            Files.deleteIfExists(resolver(clave));
        } catch (IOException | ApiException e) {
            log.warn("No se pudo eliminar el archivo {}: {}", clave, e.getMessage());
        }
    }

    Path resolver(String clave) {
        Path p = raiz.resolve(clave).normalize();
        if (!p.startsWith(raiz) || p.equals(raiz)) {
            throw ApiException.badRequest("Ruta de archivo inválida");
        }
        return p;
    }
}
