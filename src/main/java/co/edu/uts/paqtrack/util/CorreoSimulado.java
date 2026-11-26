package co.edu.uts.paqtrack.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Envio de correo simulado: el mensaje se escribe en la consola del servidor con la etiqueta
 * [CORREO SIMULADO]. Para enviar correos reales se reemplaza por JavaMailSender.
 */
public final class CorreoSimulado {

    private static final Logger LOG = LoggerFactory.getLogger(CorreoSimulado.class);

    private CorreoSimulado() {
    }

    public static void enviar(String para, String asunto, String cuerpo) {
        LOG.info("[CORREO SIMULADO] Para: {} | Asunto: {} | {}", para, asunto, cuerpo);
    }
}
