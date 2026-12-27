package com.luisbaquiax.padronservice.modules.padron.usecases.consultarsolicitudes.application;

import com.luisbaquiax.padronservice.modules.shared.Cui;

public record ConsultarSolicitudesQuery(String eleccion, Cui ciudadano) {
}
