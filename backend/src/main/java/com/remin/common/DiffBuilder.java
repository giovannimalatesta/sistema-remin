package com.remin.common;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Construye descripciones "campo: 'antes' → 'después'" para auditoría. */
public class DiffBuilder {

    public static final int MAX = 1000;
    private final List<String> partes = new ArrayList<>();

    public DiffBuilder campo(String nombre, Object antes, Object despues) {
        String a = formatear(antes);
        String d = formatear(despues);
        if (!Objects.equals(a, d)) {
            partes.add(nombre + ": '" + a + "' → '" + d + "'");
        }
        return this;
    }

    public DiffBuilder texto(String texto) {
        if (texto != null && !texto.isBlank()) {
            partes.add(texto);
        }
        return this;
    }

    public boolean vacio() {
        return partes.isEmpty();
    }

    public String construir() {
        String s = String.join("; ", partes);
        return s.length() > MAX ? s.substring(0, MAX - 1) + "…" : s;
    }

    static String formatear(Object v) {
        if (v == null) {
            return "(vacío)";
        }
        if (v instanceof Boolean b) {
            return b ? "Sí" : "No";
        }
        if (v instanceof BigDecimal bd) {
            return bd.stripTrailingZeros().toPlainString();
        }
        String s = v.toString();
        return s.isBlank() ? "(vacío)" : s;
    }
}
