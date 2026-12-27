package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.mail;

import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.ResultadoEnvio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Mensaje;
import jakarta.mail.SendFailedException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.mail.MailParseException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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
        when(servidor.createMimeMessage()).thenReturn(new MimeMessage((Session) null));
        doThrow(fallo).when(servidor).send(any(MimeMessage.class));

        ResultadoEnvio resultado = correo.enviar("ana@example.com", new Mensaje("A", "<p>B</p>"));

        assertThat(resultado.error()).contains(causa).doesNotContain("ana@", "secreta");
    }
}
