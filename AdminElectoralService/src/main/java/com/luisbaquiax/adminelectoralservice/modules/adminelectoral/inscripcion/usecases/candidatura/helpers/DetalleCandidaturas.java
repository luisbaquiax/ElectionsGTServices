package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.helpers;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IRevisionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.readmodel.CandidaturaDetalle;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Revision;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Agrega a cada candidatura su partido, el código de su elección y su historial. */
@Component
@RequiredArgsConstructor
public class DetalleCandidaturas {

    private final IEleccionRepository elecciones;
    private final IPartidoRepository partidos;
    private final IRevisionRepository revisiones;

    public CandidaturaDetalle de(Candidatura candidatura) {
        return de(List.of(candidatura)).getFirst();
    }

    public Pagina<CandidaturaDetalle> de(Pagina<Candidatura> pagina) {
        return new Pagina<>(
                de(pagina.contenido()),
                pagina.pagina(),
                pagina.tamano(),
                pagina.total());
    }

    private List<CandidaturaDetalle> de(List<Candidatura> candidaturas) {
        Map<Long, List<Revision>> historiales = revisiones.buscar(
                TipoTramite.CANDIDATURA,
                candidaturas.stream().map(Candidatura::id).toList());
        Map<Long, Partido> postulantes = partidos.buscarTodos(candidaturas.stream()
                        .map(Candidatura::partidoId)
                        .distinct()
                        .toList())
                .stream()
                .collect(Collectors.toMap(Partido::id, Function.identity()));
        Map<Long, String> codigos = candidaturas.stream()
                .map(Candidatura::eleccionId)
                .distinct()
                .collect(Collectors.toMap(Function.identity(), this::codigo));
        return candidaturas.stream()
                .map(candidatura -> new CandidaturaDetalle(
                        candidatura,
                        postulantes.get(candidatura.partidoId()),
                        codigos.get(candidatura.eleccionId()),
                        historiales.getOrDefault(candidatura.id(), List.of())))
                .toList();
    }

    private String codigo(long eleccionId) {
        return elecciones.buscarPorId(eleccionId)
                .orElseThrow(ElectionNotFoundException::new)
                .codigo();
    }
}
