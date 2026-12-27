package com.luisbaquiax.users.modules.users.usecases.consultarcontacto.http;

import com.luisbaquiax.users.modules.users.usecases.consultarcontacto.application.ConsultarContactoQuery;
import com.luisbaquiax.users.modules.users.usecases.consultarcontacto.application.ConsultarContactoResult;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ConsultarContactoHttpMapper {

    private ConsultarContactoHttpMapper() {
    }

    static ConsultarContactoQuery aQuery(ConsultarContactoRequest request) {
        return new ConsultarContactoQuery(request.cui());
    }

    static ConsultarContactoResponse aResponse(ConsultarContactoResult result) {
        return new ConsultarContactoResponse(result.correo());
    }
}
