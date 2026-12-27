package com.luisbaquiax.notificationservice.modules.notifications.usecases.enviarpendientes.application;

import com.luisbaquiax.electionsgt.eventos.contexto.ContextoTraza;
import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.IContactoLookup;
import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.ICorreoSender;
import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.IPlantillaCorreo;
import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.ResultadoEnvio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Destinatario;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Mensaje;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.notificationservice.modules.notifications.domain.services.PoliticaEnvio;
import com.luisbaquiax.notificationservice.modules.shared.application.api.errors.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Optional;

/** Envía las notificaciones cuyo intento ya venció. Lo ejecuta un proceso programado. */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnviarPendientesUseCase {

    private final IContactoLookup contactos;
    private final IPlantillaCorreo plantillas;
    private final ICorreoSender correo;
    private final RegistroEnvio registro;
    private final PoliticaEnvio politica;
    private final Clock reloj;

    // Sin @Transactional a propósito: llama a Users y al servidor SMTP (ADR 0004). RegistroEnvio
    // aparta la notificación en una transacción y guarda el resultado en otra.
    public void ejecutar() {
        for (int i = 0; i < politica.lote(); i++) {
            Optional<Notificacion> siguiente = registro.apartarSiguiente();
            if (siguiente.isEmpty())
                return;
            procesar(siguiente.get());
        }
    }

    /** Los logs y la llamada a Users conservan la traza de la petición original. */
    private void procesar(Notificacion notificacion) {
        ContextoTraza.fijar(notificacion.origen().trazaId());
        try {
            registro.guardar(intentar(notificacion));
        } finally {
            ContextoTraza.limpiar();
        }
    }

    private Notificacion intentar(Notificacion notificacion) {
        Optional<String> direccion;
        try {
            direccion = buscarCorreo(notificacion.destinatario());
        } catch (ExternalServiceException ex) {
            // Fallback: nadie espera la respuesta, así que sigue PENDIENTE para otro ciclo.
            return notificacion.aplazar(ex.getMessage(), politica, reloj.instant());
        }
        if (direccion.isEmpty())
            return notificacion.descartar("El destinatario no tiene una cuenta registrada.");
        return enviar(notificacion.conCorreo(direccion.get()));
    }

    private Optional<String> buscarCorreo(Destinatario destinatario) {
        return destinatario.tieneCorreo()
                ? Optional.of(destinatario.correo())
                : contactos.buscarCorreo(destinatario.cui());
    }

    private Notificacion enviar(Notificacion notificacion) {
        ResultadoEnvio resultado = llenarYEnviar(notificacion);
        return resultado.esCorrecto()
                ? notificacion.enviada(reloj.instant())
                : notificacion.fallida(resultado.error(), politica, reloj.instant());
    }

    /** Una plantilla con errores también queda registrada, para reintentar al corregirla. */
    private ResultadoEnvio llenarYEnviar(Notificacion notificacion) {
        Mensaje mensaje;
        try {
            mensaje = plantillas.llenar(notificacion);
        } catch (RuntimeException ex) {
            log.error("Plantilla inválida en la notificación {}: {}",
                    notificacion.id(), ex.getMessage());
            return ResultadoEnvio.fallido("No se pudo generar el contenido del correo.");
        }
        return correo.enviar(notificacion.destinatario().correo(), mensaje);
    }
}
