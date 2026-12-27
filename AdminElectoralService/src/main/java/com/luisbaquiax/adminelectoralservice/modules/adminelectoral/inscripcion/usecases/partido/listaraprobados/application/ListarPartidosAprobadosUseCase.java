package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listaraprobados.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.FiltroPartidos;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Consulta pública: solo partidos aprobados. */
@Service
@RequiredArgsConstructor
public class ListarPartidosAprobadosUseCase {

    private final IEleccionRepository elecciones;
    private final IPartidoRepository partidos;

    @Transactional(readOnly = true)
    public Pagina<ListarPartidosAprobadosResult> ejecutar(ListarPartidosAprobadosQuery query) {
        Eleccion eleccion = elecciones.buscar(query.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        return partidos.listar(
                        new FiltroPartidos(eleccion.id(), EstadoSolicitud.APROBADO, null),
                        query.pagina())
                .convertir(ListarPartidosAprobadosResult::desde);
    }
}
