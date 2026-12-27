package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.cambiarestado.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

/** Pasa la elección a PROGRAMADA, ABIERTA o CERRADA. */
@Service
@RequiredArgsConstructor
public class CambiarEstadoUseCase {

    private final IEleccionRepository elecciones;
    private final CambiarEstadoValidator validator;
    private final AvisoCambioEstado aviso;
    private final Clock reloj;

    /**
     * El bloqueo exclusivo impide cambios de estructura mientras se comprueba. El cierre no
     * espera al escrutinio: lo hace VotingService al recibir el evento (ADR 0018).
     */
    @Transactional
    public CambiarEstadoResult ejecutar(CambiarEstadoCommand command) {
        Eleccion actual = elecciones.bloquear(command.codigo())
                .orElseThrow(ElectionNotFoundException::new);
        validator.validarDestino(command.destino());
        Instant ahora = reloj.instant();
        Eleccion nueva = actual.cambiarA(command.destino(), ahora);
        if (command.destino() == EstadoEleccion.PROGRAMADA)
            validator.validarCompleta(actual.id());

        Eleccion guardada = elecciones.guardar(nueva);
        aviso.registrar(guardada, ahora);
        return CambiarEstadoResult.desde(guardada);
    }
}
