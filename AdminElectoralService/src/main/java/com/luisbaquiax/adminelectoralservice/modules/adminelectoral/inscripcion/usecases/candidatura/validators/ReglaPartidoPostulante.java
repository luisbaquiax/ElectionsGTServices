package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PartyNotApprovedException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Quien inscribe representa a un partido aprobado en la elección. */
@Component
@RequiredArgsConstructor
public class ReglaPartidoPostulante {

    private final IPartidoRepository partidos;

    /** @return el partido que postula la candidatura */
    public Partido validar(long eleccionId, Cui representante) {
        return partidos.buscarActivoDe(eleccionId, representante)
                .filter(partido -> partido.estado() == EstadoSolicitud.APROBADO)
                .orElseThrow(PartyNotApprovedException::new);
    }
}
