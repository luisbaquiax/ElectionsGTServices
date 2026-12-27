package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.listar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions.CenterNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Las mesas de un centro con sus lugares disponibles. */
@Service
@RequiredArgsConstructor
public class ListarMesasUseCase {

    private final IEleccionRepository elecciones;
    private final ICentroRepository centros;
    private final IMesaRepository mesas;

    @Transactional(readOnly = true)
    public Pagina<ListarMesasResult> ejecutar(ListarMesasQuery query) {
        Eleccion eleccion = elecciones.buscar(query.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        Centro centro = centros.buscar(eleccion.id(), query.centro())
                .orElseThrow(CenterNotFoundException::new);
        return mesas.listar(centro.id(), query.pagina()).convertir(ListarMesasResult::desde);
    }
}
