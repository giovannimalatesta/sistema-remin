package com.remin.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import com.remin.common.error.ApiException;

class LocalStorageServiceTest {

    private static final byte[] PNG_BYTES = new byte[] {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00, 0x00, 0x0D
    };

    @Test
    void guardarLeerEliminarYAntiPathTraversal(@TempDir Path tempDir) throws Exception {
        LocalStorageService storage = new LocalStorageService(tempDir.toString());
        MockMultipartFile file = new MockMultipartFile("foto", "casa.png", "image/png", PNG_BYTES);

        String clave = storage.guardar(file, "propiedades");
        assertThat(clave).startsWith("propiedades/").endsWith(".png");

        RecursoArchivo recurso = storage.leer(clave);
        assertThat(recurso.contentType()).isEqualTo("image/png");
        assertThat(recurso.stream().readAllBytes()).isEqualTo(PNG_BYTES);

        storage.eliminar(clave);
        assertThatThrownBy(() -> storage.leer(clave)).isInstanceOf(ApiException.class);

        // Path traversal bloqueado
        assertThatThrownBy(() -> storage.resolver("../../etc/passwd")).isInstanceOf(ApiException.class);

        // Archivo inválido (magic bytes falsos)
        MockMultipartFile fake = new MockMultipartFile("foto", "trucho.png", "image/png", "not-a-png".getBytes());
        assertThatThrownBy(() -> storage.guardar(fake, "propiedades"))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Formato de imagen no permitido");
    }
}
