package com.remin.common.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Simulación de envío de correo: NO usa SMTP, solo registra un log estructurado. */
@Component
public class MailSimulado {

    private static final Logger log = LoggerFactory.getLogger(MailSimulado.class);

    public void enviar(String destinatario, String asunto, String cuerpo) {
        log.info("[MAIL-SIMULADO] to={} asunto=\"{}\" cuerpo=\"{}\"", destinatario, asunto, cuerpo);
    }

    public void enviarRestablecimientoClave(String destinatario, String username) {
        enviar(destinatario, "Restablecimiento de contraseña RE\\MIN",
                "Hola " + username + ", siga las instrucciones para restablecer su contraseña de RE\\MIN.");
    }
}
