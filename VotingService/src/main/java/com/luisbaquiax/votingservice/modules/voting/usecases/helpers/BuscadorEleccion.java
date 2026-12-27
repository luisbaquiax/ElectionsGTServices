package com.luisbaquiax.votingservice.modules.voting.usecases.helpers;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.IEleccionRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Busca la elección por código; la usan todos los casos de uso con código en la ruta. */
@Component
@RequiredArgsConstructor
public class BuscadorEleccion {

    private final IEleccionRepository elecciones;

    public EleccionReferencia buscar(String codigo) {
        return elecciones.buscar(codigo).orElseThrow(ElectionNotFoundException::new);
    }
}
