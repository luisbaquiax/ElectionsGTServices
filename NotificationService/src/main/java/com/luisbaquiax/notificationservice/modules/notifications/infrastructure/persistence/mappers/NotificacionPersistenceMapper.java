package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.persistence.mappers;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Contenido;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Destinatario;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Envio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Origen;
import com.luisbaquiax.notificationservice.modules.notifications.infrastructure.persistence.entities.NotificacionJpaEntity;

public final class NotificacionPersistenceMapper {

    private NotificacionPersistenceMapper() {
    }

    public static NotificacionJpaEntity aEntidad(Notificacion notificacion) {
        Envio envio = notificacion.envio();
        return new NotificacionJpaEntity(
                notificacion.id(),
                notificacion.origen().eventoId(),
                notificacion.origen().trazaId(),
                notificacion.destinatario().cui(),
                notificacion.destinatario().correo(),
                notificacion.tramite(),
                notificacion.referenciaId(),
                notificacion.estadoTramite(),
                notificacion.motivo(),
                notificacion.contenido().asunto(),
                notificacion.contenido().datos(),
                envio.estado(),
                envio.intentos(),
                envio.ultimoIntentoEn(),
                envio.proximoIntentoEn(),
                envio.ultimoError(),
                envio.enviadaEn(),
                notificacion.creadaEn());
    }

    public static Notificacion aDominio(NotificacionJpaEntity entidad) {
        return new Notificacion(
                entidad.getId(),
                new Origen(entidad.getEventId(), entidad.getTraceId()),
                new Destinatario(entidad.getRecipientCui(), entidad.getRecipientEmail()),
                entidad.getProcedureType(),
                entidad.getReferenceId(),
                entidad.getProcedureStatus(),
                entidad.getReason(),
                new Contenido(entidad.getSubject(), entidad.getData()),
                new Envio(
                        entidad.getSendStatus(),
                        entidad.getAttempts(),
                        entidad.getLastAttemptAt(),
                        entidad.getNextAttemptAt(),
                        entidad.getLastError(),
                        entidad.getSentAt()),
                entidad.getCreatedAt());
    }
}
