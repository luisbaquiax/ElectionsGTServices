package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.marcarpublicada.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

/** Pasa la elección de CERRADA a PUBLICADA cuando se publican los resultados definitivos. */
@Service
@RequiredArgsConstructor
public class MarcarPublicadaUseCase {

    private final IEleccionRepository elecciones;
    private final Clock reloj;

    /** Se une a la transacción del consumidor, que también registra el evento procesado. */
    @Transactional
    public void ejecutar(MarcarPublicadaCommand command) {
        Eleccion eleccion = elecciones.bloquearPorId(command.eleccionId())
                .orElseThrow(ElectionNotFoundException::new);
        if (eleccion.estado() != EstadoEleccion.PUBLICADA)
            elecciones.guardar(eleccion.cambiarA(EstadoEleccion.PUBLICADA, reloj.instant()));
    }
}
