package com.luisbaquiax.notificationservice.modules.notifications.usecases.listar.http;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.listar.application.ListarNotificacionesQuery;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.listar.application.ListarNotificacionesResult;
import com.luisbaquiax.notificationservice.modules.shared.HoraGuatemala;
import com.luisbaquiax.notificationservice.modules.shared.application.api.pagination.SolicitudPagina;

import java.time.Instant;
import java.time.OffsetDateTime;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ListarNotificacionesHttpMapper {

    private ListarNotificacionesHttpMapper() {
    }

    static ListarNotificacionesQuery aQuery(
            ListarNotificacionesRequest request,
            SolicitudPagina pagina) {

        EstadoEnvio estado = request.estado() == null
                ? null
                : EstadoEnvio.valueOf(request.estado());
        return new ListarNotificacionesQuery(estado, pagina);
    }

    static ListarNotificacionesResponse aResponse(ListarNotificacionesResult result) {
        return new ListarNotificacionesResponse(
                result.id(),
                result.destinatario(),
                result.tramite(),
                result.referenciaId(),
                result.estadoTramite(),
                result.motivo(),
                result.estado(),
                result.intentos(),
                hora(result.ultimoIntentoEn()),
                hora(result.proximoIntentoEn()),
                result.ultimoError(),
                hora(result.creadaEn()),
                hora(result.enviadaEn()));
    }

    private static OffsetDateTime hora(Instant instante) {
        return instante == null ? null : HoraGuatemala.desde(instante);
    }
}
