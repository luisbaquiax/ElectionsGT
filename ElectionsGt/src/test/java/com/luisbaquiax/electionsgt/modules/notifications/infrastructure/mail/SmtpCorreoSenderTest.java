package com.luisbaquiax.electionsgt.modules.notifications.infrastructure.mail;

import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.ResultadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Mensaje;
import jakarta.mail.SendFailedException;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.mail.MailParseException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

class SmtpCorreoSenderTest {

    private static final String SECRETO = "ana@example.com clave-secreta";

    private final JavaMailSender servidor = mock(JavaMailSender.class);
    private final SmtpCorreoSender correo = new SmtpCorreoSender(servidor, "e@example.com");

    @Test
    void cadaFalloTieneUnaCausaCortaSinDatosDelServidor() {
        comprueba(new MailAuthenticationException(SECRETO), "credenciales");
        comprueba(new MailParseException(SECRETO), "no es válido");
        comprueba(new MailSendException(SECRETO), "No se pudo conectar");
        comprueba(new MailSendException(Map.of(
                SECRETO, new SendFailedException(SECRETO))), "rechazó el mensaje");
    }

    private void comprueba(MailException fallo, String causa) {
        doThrow(fallo).when(servidor).send(any(SimpleMailMessage.class));

        ResultadoEnvio resultado = correo.enviar("ana@example.com", new Mensaje("A", "B"));

        assertThat(resultado.error()).contains(causa).doesNotContain("ana@", "secreta");
    }
}
