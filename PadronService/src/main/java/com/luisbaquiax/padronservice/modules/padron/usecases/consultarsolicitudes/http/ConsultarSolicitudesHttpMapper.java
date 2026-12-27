package com.luisbaquiax.padronservice.modules.padron.usecases.consultarsolicitudes.http;

import com.luisbaquiax.padronservice.modules.padron.usecases.consultarsolicitudes.application.ConsultarSolicitudesResult;
import com.luisbaquiax.padronservice.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ConsultarSolicitudesHttpMapper {

    private ConsultarSolicitudesHttpMapper() {
    }

    static ConsultarSolicitudesResponse aResponse(ConsultarSolicitudesResult result) {
        return new ConsultarSolicitudesResponse(
                result.id(),
                result.estado(),
                result.paso(),
                result.codigo(),
                result.motivo(),
                HoraGuatemala.desde(result.iniciadaEn()),
                result.finalizadaEn() == null ? null : HoraGuatemala.desde(result.finalizadaEn()));
    }
}
