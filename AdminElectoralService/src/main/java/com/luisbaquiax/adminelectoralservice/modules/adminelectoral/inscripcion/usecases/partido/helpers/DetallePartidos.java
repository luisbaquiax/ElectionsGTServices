package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.helpers;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IRevisionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.readmodel.PartidoDetalle;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Revision;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Agrega a cada partido el código de su elección y su historial. */
@Component
@RequiredArgsConstructor
public class DetallePartidos {

    private final IEleccionRepository elecciones;
    private final IRevisionRepository revisiones;

    public PartidoDetalle de(Partido partido) {
        return de(List.of(partido)).getFirst();
    }

    public List<PartidoDetalle> de(List<Partido> partidos) {
        Map<Long, List<Revision>> historiales = revisiones.buscar(
                TipoTramite.PARTIDO,
                partidos.stream().map(Partido::id).toList());
        Map<Long, String> codigos = partidos.stream()
                .map(Partido::eleccionId)
                .distinct()
                .collect(Collectors.toMap(Function.identity(), this::codigo));
        return partidos.stream()
                .map(partido -> new PartidoDetalle(
                        partido,
                        codigos.get(partido.eleccionId()),
                        historiales.getOrDefault(partido.id(), List.of())))
                .toList();
    }

    private String codigo(long eleccionId) {
        return elecciones.buscarPorId(eleccionId)
                .orElseThrow(ElectionNotFoundException::new)
                .codigo();
    }
}
