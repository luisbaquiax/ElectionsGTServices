package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.mail;

import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.ICorreoSender;
import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.ResultadoEnvio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Mensaje;
import jakarta.mail.MessagingException;
import jakarta.mail.SendFailedException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.mail.MailParseException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
class SmtpCorreoSender implements ICorreoSender {

    private static final String DIRECCION_INVALIDA =
            "El remitente o el destinatario no es válido.";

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
        try {
            servidor.send(crear(destinatario, mensaje));
            return ResultadoEnvio.correcto();
        } catch (MessagingException _) {
            return ResultadoEnvio.fallido(DIRECCION_INVALIDA);
        } catch (MailException ex) {
            return ResultadoEnvio.fallido(causa(ex));
        }
    }

    /** HTML con texto plano alternativo. */
    private MimeMessage crear(String destinatario, Mensaje mensaje) throws MessagingException {
        MimeMessage correo = servidor.createMimeMessage();
        MimeMessageHelper partes = new MimeMessageHelper(
                correo,
                MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                StandardCharsets.UTF_8.name());
        partes.setFrom(remitente);
        partes.setTo(destinatario);
        partes.setSubject(mensaje.asunto());
        partes.setText(TextoPlano.desde(mensaje.html()), mensaje.html());
        return correo;
    }

    /** No usa el texto de la excepción: puede incluir direcciones o datos del servidor. */
    private static String causa(MailException ex) {
        return switch (ex) {
            case MailAuthenticationException _ -> "El servidor rechazó las credenciales.";
            case MailParseException _ -> DIRECCION_INVALIDA;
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
