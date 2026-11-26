package co.edu.uts.forentrack.servicio;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Envio de correo simulado: el mensaje se escribe en la consola del servidor.
 * Para enviar correos reales se reemplaza por JavaMailSender (spring-boot-starter-mail).
 */
@Service
public class CorreoService {

    private static final Logger LOG = LoggerFactory.getLogger(CorreoService.class);

    public void enviar(String para, String asunto, String cuerpo) {
        LOG.info("[CORREO SIMULADO] Para: {} | Asunto: {} | {}", para, asunto, cuerpo);
    }
}
