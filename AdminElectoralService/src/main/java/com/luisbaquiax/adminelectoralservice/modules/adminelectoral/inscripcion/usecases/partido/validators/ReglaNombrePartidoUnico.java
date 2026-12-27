package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.validators;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PartyAcronymTakenException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PartyNameTakenException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Nombre y siglas no se repiten entre los partidos activos de la elección.
 * Da un error claro antes de escribir; los índices únicos son la garantía.
 */
@Component
@RequiredArgsConstructor
public class ReglaNombrePartidoUnico {

    private final IPartidoRepository partidos;

    /** @param propioId partido que se corrige, o nulo si es nuevo */
    public void validar(long eleccionId, Long propioId, String nombre, String siglas) {
        partidos.buscarActivosConNombreOSiglas(eleccionId, nombre, siglas)
                .stream()
                .filter(otro -> !otro.id().equals(propioId))
                .findFirst()
                .ifPresent(otro -> {
                    if (otro.nombre().equalsIgnoreCase(nombre))
                        throw new PartyNameTakenException();
                    throw new PartyAcronymTakenException();
                });
    }
}
