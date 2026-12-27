package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listaraprobadas.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.FiltroCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.helpers.DetalleCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Consulta pública: solo candidaturas aprobadas. */
@Service
@RequiredArgsConstructor
public class ListarCandidaturasAprobadasUseCase {

    private final IEleccionRepository elecciones;
    private final ICandidaturaRepository candidaturas;
    private final DetalleCandidaturas detalle;

    @Transactional(readOnly = true)
    public Pagina<ListarCandidaturasAprobadasResult> ejecutar(
            ListarCandidaturasAprobadasQuery query) {
        Eleccion eleccion = elecciones.buscar(query.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        FiltroCandidaturas filtro = new FiltroCandidaturas(
                eleccion.id(),
                EstadoSolicitud.APROBADO,
                null,
                query.cargo(),
                query.municipio());
        return detalle.de(candidaturas.listar(filtro, query.pagina()))
                .convertir(ListarCandidaturasAprobadasResult::desde);
    }
}
