package com.luisbaquiax.padronservice.modules.padron.usecases.consultar.http;

import com.luisbaquiax.padronservice.modules.padron.usecases.consultar.application.ConsultarEmpadronamientoResult;
import com.luisbaquiax.padronservice.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ConsultarEmpadronamientoHttpMapper {

    private ConsultarEmpadronamientoHttpMapper() {
    }

    static ConsultarEmpadronamientoResponse aResponse(ConsultarEmpadronamientoResult result) {
        return new ConsultarEmpadronamientoResponse(
                result.municipio(),
                result.centro(),
                result.nombreCentro(),
                result.direccion(),
                result.mesa(),
                HoraGuatemala.desde(result.registradoEn()));
    }
}
