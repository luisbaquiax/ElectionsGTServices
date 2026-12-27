package com.luisbaquiax.padronservice.modules.padron.usecases.listarejecuciones.application;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.IEleccionRepository;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.ISagaRepository;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EleccionReferencia;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EstadoSaga;
import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.Pagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Las ejecuciones de la SAGA con su historial de pasos. */
@Service
@RequiredArgsConstructor
public class ListarEjecucionesUseCase {

    private final IEleccionRepository elecciones;
    private final ISagaRepository sagas;

    @Transactional(readOnly = true)
    public Pagina<ListarEjecucionesResult> ejecutar(ListarEjecucionesQuery query) {
        EleccionReferencia eleccion = elecciones.buscar(query.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        EstadoSaga estado = query.estado() == null ? null : EstadoSaga.valueOf(query.estado());
        return sagas.listar(eleccion.id(), estado, query.pagina())
                .convertir(ListarEjecucionesResult::desde);
    }
}
