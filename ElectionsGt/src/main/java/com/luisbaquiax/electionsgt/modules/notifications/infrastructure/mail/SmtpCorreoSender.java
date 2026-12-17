package com.luisbaquiax.electionsgt.modules.notifications.infrastructure.mail;

import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.ICorreoSender;
import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.ResultadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Mensaje;
import jakarta.mail.SendFailedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.mail.MailParseException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
class SmtpCorreoSender implements ICorreoSender {

    private final JavaMailSender servidor;
    private final String remitente;

    SmtpCorreoSender(
            JavaMailSender servidor,
            @Value("${app.correo.remitente}") String remitente) {

        this.servidor = servidor;
        this.remitente = remitente;
    }

    @Override
    public ResultadoEnvio enviar(String destinatario, Mensaje mensaje) {
        SimpleMailMessage correo = new SimpleMailMessage();
        correo.setFrom(remitente);
        correo.setTo(destinatario);
        correo.setSubject(mensaje.asunto());
        correo.setText(mensaje.cuerpo());
        try {
            servidor.send(correo);
            return ResultadoEnvio.correcto();
        } catch (MailException ex) {
            return ResultadoEnvio.fallido(causa(ex));
        }
    }

    /** No usa el texto de la excepción: puede incluir direcciones o datos del servidor. */
    private static String causa(MailException ex) {
        return switch (ex) {
            case MailAuthenticationException _ -> "El servidor rechazó las credenciales.";
            case MailParseException _ -> "El remitente o el destinatario no es válido.";
            case MailSendException envio when rechazado(envio) ->
                    "El servidor rechazó el mensaje o al destinatario.";
            default -> "No se pudo conectar con el servidor de correo o no respondió.";
        };
    }

    private static boolean rechazado(MailSendException ex) {
        for (Exception detalle : ex.getMessageExceptions())
            if (detalle instanceof SendFailedException)
                return true;
        return false;
    }
}
