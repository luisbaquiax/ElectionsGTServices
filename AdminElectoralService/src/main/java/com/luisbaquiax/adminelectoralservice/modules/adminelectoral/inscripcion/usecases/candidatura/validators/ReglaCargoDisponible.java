package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PositionAlreadyTakenException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Un partido tiene una sola candidatura activa por cargo y municipio.
 * Da un error claro antes de escribir; los índices únicos son la garantía.
 */
@Component
@RequiredArgsConstructor
public class ReglaCargoDisponible {

    private final ICandidaturaRepository candidaturas;

    /** @param propiaId candidatura que se corrige, o nulo si es nueva */
    public void validar(long partidoId, Long propiaId, Cargo cargo, String municipio) {
        candidaturas.buscarActivaEnCargo(partidoId, cargo, municipio)
                .filter(otra -> !otra.id().equals(propiaId))
                .ifPresent(otra -> {
                    throw new PositionAlreadyTakenException();
                });
    }
}
