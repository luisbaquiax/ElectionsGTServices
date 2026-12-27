package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.listar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Los centros de una elección con su capacidad y ocupación. */
@Service
@RequiredArgsConstructor
public class ListarCentrosUseCase {

    private final IEleccionRepository elecciones;
    private final ICentroRepository centros;

    @Transactional(readOnly = true)
    public Pagina<ListarCentrosResult> ejecutar(ListarCentrosQuery query) {
        Eleccion eleccion = elecciones.buscar(query.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        return centros.listar(eleccion.id(), query.pagina()).convertir(ListarCentrosResult::desde);
    }
}
