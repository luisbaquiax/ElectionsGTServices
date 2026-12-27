package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listarsolicitudes.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.FiltroCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.helpers.DetalleCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** El personal recibe todas las solicitudes; un ciudadano, solo las de su partido. */
@Service
@RequiredArgsConstructor
public class ListarSolicitudesCandidaturaUseCase {

    private final ICandidaturaRepository candidaturas;
    private final DetalleCandidaturas detalle;

    @Transactional(readOnly = true)
    public Pagina<ListarSolicitudesCandidaturaResult> ejecutar(
            ListarSolicitudesCandidaturaQuery query) {
        Solicitante solicitante = query.solicitante();
        Cui representante = solicitante.personal() ? null : solicitante.cui();
        FiltroCandidaturas filtro = new FiltroCandidaturas(
                null,
                query.estado(),
                representante,
                query.cargo(),
                query.municipio());
        return detalle.de(candidaturas.listar(filtro, query.pagina()))
                .convertir(ListarSolicitudesCandidaturaResult::desde);
    }
}
