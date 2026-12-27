package com.luisbaquiax.padronservice.modules.padron.usecases.listarejecuciones.http;

import com.luisbaquiax.padronservice.modules.padron.usecases.listarejecuciones.application.ListarEjecucionesQuery;
import com.luisbaquiax.padronservice.modules.padron.usecases.listarejecuciones.application.ListarEjecucionesResult;
import com.luisbaquiax.padronservice.modules.shared.HoraGuatemala;
import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.SolicitudPagina;

import java.time.Instant;
import java.time.OffsetDateTime;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ListarEjecucionesHttpMapper {

    private ListarEjecucionesHttpMapper() {
    }

    static ListarEjecucionesQuery aQuery(
            String eleccion,
            ListarEjecucionesRequest request,
            SolicitudPagina pagina) {

        return new ListarEjecucionesQuery(eleccion, request.estado(), pagina);
    }

    static ListarEjecucionesResponse aResponse(ListarEjecucionesResult result) {
        return new ListarEjecucionesResponse(
                result.id(),
                result.ciudadano(),
                result.estado(),
                result.paso(),
                result.mesaId(),
                result.codigo(),
                result.motivo(),
                result.intentos(),
                fecha(result.proximoIntentoEn()),
                result.traceId(),
                fecha(result.iniciadaEn()),
                fecha(result.finalizadaEn()),
                result.pasos().stream().map(ListarEjecucionesHttpMapper::paso).toList());
    }

    private static ListarEjecucionesResponse.Paso paso(ListarEjecucionesResult.Paso paso) {
        return new ListarEjecucionesResponse.Paso(
                paso.paso(),
                paso.resultado(),
                paso.detalle(),
                fecha(paso.ocurridoEn()));
    }

    private static OffsetDateTime fecha(Instant instante) {
        return instante == null ? null : HoraGuatemala.desde(instante);
    }
}
