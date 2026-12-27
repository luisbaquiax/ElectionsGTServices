package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.ocupacion.consultar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.FiltroUbicacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IOcupacionConsulta;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Capacidad y ocupación agrupadas por el nivel pedido. */
@Service
@RequiredArgsConstructor
public class ConsultarOcupacionUseCase {

    private final IEleccionRepository elecciones;
    private final IOcupacionConsulta ocupacion;

    @Transactional(readOnly = true)
    public Pagina<ConsultarOcupacionResult> ejecutar(ConsultarOcupacionQuery query) {
        Eleccion eleccion = elecciones.buscar(query.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        FiltroUbicacion filtro = new FiltroUbicacion(
                query.departamento(),
                query.municipio(),
                query.centro(),
                null);
        return ocupacion.listar(eleccion.id(), query.nivel(), filtro, query.pagina())
                .convertir(ConsultarOcupacionResult::desde);
    }
}
