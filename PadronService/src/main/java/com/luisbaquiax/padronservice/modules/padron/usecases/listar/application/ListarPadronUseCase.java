package com.luisbaquiax.padronservice.modules.padron.usecases.listar.application;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.FiltroPadron;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.IEleccionRepository;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EleccionReferencia;
import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.Pagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** El padrón de la elección, con la mesa de cada ciudadano. */
@Service
@RequiredArgsConstructor
public class ListarPadronUseCase {

    private final IEleccionRepository elecciones;
    private final IPadronRepository padron;

    @Transactional(readOnly = true)
    public Pagina<ListarPadronResult> ejecutar(ListarPadronQuery query) {
        EleccionReferencia eleccion = elecciones.buscar(query.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        FiltroPadron filtro = new FiltroPadron(
                query.departamento(),
                query.municipio(),
                query.centro(),
                query.mesa());
        return padron.listar(eleccion.id(), filtro, query.pagina())
                .convertir(ListarPadronResult::desde);
    }
}
