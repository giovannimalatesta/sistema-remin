package com.remin.common.seed;

import java.nio.charset.StandardCharsets;

/** Genera placeholders SVG limpios para las propiedades semilla (funciona igual local y S3). */
public final class SvgPlaceholderFactory {

    private static final String[][] PALETAS = {
            {"#0f172a", "#065f46", "#d4b26a"},
            {"#1e293b", "#0f766e", "#e2e8f0"},
            {"#1c1917", "#047857", "#d4b26a"},
            {"#0f172a", "#334155", "#c39b4a"},
            {"#1e3a5f", "#065f46", "#f1f5f9"}
    };

    private SvgPlaceholderFactory() {
    }

    public static byte[] crear(String titulo, String subtitulo, int indice) {
        String[] p = PALETAS[Math.abs(indice) % PALETAS.length];
        String svg = """
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 800 520" width="800" height="520">
                  <defs>
                    <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
                      <stop offset="0%%" stop-color="%s"/>
                      <stop offset="100%%" stop-color="%s"/>
                    </linearGradient>
                  </defs>
                  <rect width="800" height="520" fill="url(#bg)"/>
                  <g fill="none" stroke="%s" stroke-opacity="0.22" stroke-width="2">
                    <rect x="60" y="60" width="680" height="400" rx="16"/>
                    <path d="M180 350 L400 185 L620 350 M240 350 V275 H560 V350 M355 350 V295 H445 V350"/>
                  </g>
                  <text x="88" y="112" fill="%s" font-family="Georgia, serif" font-size="22" letter-spacing="6">RE\\MIN</text>
                  <text x="88" y="395" fill="#ffffff" font-family="system-ui, sans-serif" font-size="30" font-weight="600">%s</text>
                  <text x="88" y="430" fill="#cbd5e1" font-family="system-ui, sans-serif" font-size="18">%s</text>
                </svg>
                """.formatted(p[0], p[1], p[2], p[2], escapar(titulo), escapar(subtitulo));
        return svg.getBytes(StandardCharsets.UTF_8);
    }

    private static String escapar(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
