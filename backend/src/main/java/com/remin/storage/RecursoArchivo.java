package com.remin.storage;

import java.io.InputStream;

public record RecursoArchivo(InputStream stream, String contentType, long tamanio) {
}
