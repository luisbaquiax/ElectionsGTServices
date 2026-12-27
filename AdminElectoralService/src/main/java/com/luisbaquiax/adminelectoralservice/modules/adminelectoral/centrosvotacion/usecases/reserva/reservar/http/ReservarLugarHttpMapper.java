package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.reservar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.reservar.application.ReservarLugarCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.reservar.application.ReservarLugarResult;

import java.util.UUID;

final class ReservarLugarHttpMapper {

    private ReservarLugarHttpMapper() {
    }

    static ReservarLugarCommand aCommand(UUID sagaId, ReservarLugarRequest request) {
        return new ReservarLugarCommand(sagaId, request.eleccionId(), request.municipio());
    }

    static ReservarLugarResponse aResponse(ReservarLugarResult result) {
        return new ReservarLugarResponse(
                result.mesaId(),
                result.mesa(),
                result.centro(),
                result.nombreCentro(),
                result.direccion(),
                result.reservadaEn());
    }
}
