package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.validators;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.RepresentativeAlreadyHasPartyException;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Un ciudadano representa a un solo partido activo por elección.
 * Da un error claro antes de escribir; el índice único es la garantía.
 */
@Component
@RequiredArgsConstructor
public class ReglaRepresentanteUnico {

    private final IPartidoRepository partidos;

    /** @param propioId partido que se corrige, o nulo si es nuevo */
    public void validar(long eleccionId, Long propioId, Cui representante) {
        partidos.buscarActivoDe(eleccionId, representante)
                .filter(otro -> !otro.id().equals(propioId))
                .ifPresent(otro -> {
                    throw new RepresentativeAlreadyHasPartyException();
                });
    }
}
