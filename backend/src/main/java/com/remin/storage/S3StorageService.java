package com.remin.storage;

import java.io.IOException;
import java.io.InputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.remin.common.error.ApiException;

import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.S3Exception;

/** Almacenamiento en Railway Bucket (S3 compatible, privado). */
@Service
@ConditionalOnProperty(name = "app.storage.type", havingValue = "s3")
public class S3StorageService implements StorageService {

    private static final Logger log = LoggerFactory.getLogger(S3StorageService.class);
    private final S3Client s3;
    private final String bucket;

    public S3StorageService(S3Client s3, @Value("${app.storage.s3.bucket:}") String bucket) {
        if (!StringUtils.hasText(bucket)) {
            throw new IllegalStateException("Storage S3 requiere la variable BUCKET");
        }
        this.s3 = s3;
        this.bucket = bucket;
        log.info("S3StorageService activo (bucket={})", bucket);
    }

    @Override
    public String guardar(MultipartFile archivo, String carpeta) {
        ArchivoValidator.validarCarpeta(carpeta);
        String ext = ArchivoValidator.validarImagen(archivo);
        String clave = ArchivoValidator.nuevaClave(carpeta, ext);
        try (InputStream in = archivo.getInputStream()) {
            s3.putObject(b -> b.bucket(bucket).key(clave).contentType(ArchivoValidator.contentType(clave)),
                    RequestBody.fromInputStream(in, archivo.getSize()));
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo subido", e);
        }
        return clave;
    }

    @Override
    public String guardarBytes(byte[] contenido, String carpeta, String extension, String contentType) {
        ArchivoValidator.validarCarpeta(carpeta);
        String clave = ArchivoValidator.nuevaClave(carpeta, extension);
        s3.putObject(b -> b.bucket(bucket).key(clave).contentType(contentType), RequestBody.fromBytes(contenido));
        return clave;
    }

    @Override
    public RecursoArchivo leer(String clave) {
        ArchivoValidator.validarClave(clave);
        try {
            ResponseInputStream<GetObjectResponse> in = s3.getObject(b -> b.bucket(bucket).key(clave));
            GetObjectResponse r = in.response();
            String ct = StringUtils.hasText(r.contentType()) ? r.contentType() : ArchivoValidator.contentType(clave);
            long len = r.contentLength() == null ? -1 : r.contentLength();
            return new RecursoArchivo(in, ct, len);
        } catch (NoSuchKeyException e) {
            throw ApiException.notFound("Archivo no encontrado");
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                throw ApiException.notFound("Archivo no encontrado");
            }
            throw e;
        }
    }

    @Override
    public void eliminar(String clave) {
        if (clave == null) {
            return;
        }
        try {
            s3.deleteObject(b -> b.bucket(bucket).key(clave));
        } catch (RuntimeException e) {
            log.warn("No se pudo eliminar {} del bucket: {}", clave, e.getMessage());
        }
    }
}
