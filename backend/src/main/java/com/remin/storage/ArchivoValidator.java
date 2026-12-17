package com.remin.storage;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

import com.remin.common.error.ApiException;

/** Reglas de validación de archivos y claves de almacenamiento. */
public final class ArchivoValidator {

    public static final long MAX_BYTES = 5L * 1024 * 1024;
    public static final Set<String> CARPETAS = Set.of("propiedades", "perfiles");
    private static final Map<String, String> MIME_SUBIDA = Map.of(
            "jpg", "image/jpeg", "jpeg", "image/jpeg", "png", "image/png", "webp", "image/webp");
    private static final Map<String, String> MIME_LECTURA = Map.of(
            "jpg", "image/jpeg", "jpeg", "image/jpeg", "png", "image/png", "webp", "image/webp", "svg", "image/svg+xml");
    public static final Pattern NOMBRE = Pattern.compile(
            "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|jpeg|png|webp|svg)$");

    private ArchivoValidator() {
    }

    public static void validarCarpeta(String carpeta) {
        if (carpeta == null || !CARPETAS.contains(carpeta)) {
            throw ApiException.badRequest("Carpeta de almacenamiento no permitida");
        }
    }

    /** Valida extensión, MIME, tamaño y firma binaria. Devuelve la extensión normalizada. */
    public static String validarImagen(MultipartFile archivo) {
        String nombre = archivo == null ? null : archivo.getOriginalFilename();
        String visible = nombre == null ? "(sin nombre)" : nombre;
        if (archivo == null || archivo.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El archivo " + visible + " está vacío");
        }
        String ext = extension(nombre);
        String mime = archivo.getContentType() == null ? "" : archivo.getContentType().toLowerCase(Locale.ROOT);
        if (ext == null || !MIME_SUBIDA.containsKey(ext) || !MIME_SUBIDA.get(ext).equals(mime)) {
            throw new ApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Formato de imagen no permitido: " + visible);
        }
        if (archivo.getSize() > MAX_BYTES) {
            throw new ApiException(HttpStatus.CONTENT_TOO_LARGE, "La imagen " + visible + " supera los 5 MB");
        }
        if (!firmaValida(archivo, ext)) {
            throw new ApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Formato de imagen no permitido: " + visible);
        }
        return ext;
    }

    public static void validarClave(String clave) {
        if (clave == null) {
            throw ApiException.notFound("Archivo no encontrado");
        }
        int i = clave.indexOf('/');
        if (i < 0 || !CARPETAS.contains(clave.substring(0, i)) || !NOMBRE.matcher(clave.substring(i + 1)).matches()) {
            throw ApiException.notFound("Archivo no encontrado");
        }
    }

    public static String nuevaClave(String carpeta, String ext) {
        return carpeta + "/" + UUID.randomUUID() + "." + ext;
    }

    public static String contentType(String clave) {
        String ext = extension(clave);
        return ext == null ? "application/octet-stream" : MIME_LECTURA.getOrDefault(ext, "application/octet-stream");
    }

    static String extension(String nombre) {
        if (nombre == null) {
            return null;
        }
        int i = nombre.lastIndexOf('.');
        return i < 0 || i == nombre.length() - 1 ? null : nombre.substring(i + 1).toLowerCase(Locale.ROOT);
    }

    private static boolean firmaValida(MultipartFile archivo, String ext) {
        byte[] h = new byte[12];
        int n;
        try (InputStream in = archivo.getInputStream()) {
            n = in.readNBytes(h, 0, 12);
        } catch (IOException e) {
            return false;
        }
        return switch (ext) {
            case "jpg", "jpeg" -> n >= 3 && (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF;
            case "png" -> n >= 4 && (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G';
            case "webp" -> n >= 12 && h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                    && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P';
            default -> false;
        };
    }
}
