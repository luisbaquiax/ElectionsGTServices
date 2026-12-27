package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.adapters;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IRevisionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Revision;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.entities.RevisionJpaEntity;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.mappers.RevisionPersistenceMapper;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.repositories.RevisionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
class RevisionPersistenceAdapter implements IRevisionRepository {

    private final RevisionJpaRepository repositorio;

    @Override
    public void agregar(TipoTramite tramite, long solicitudId, Revision revision) {
        repositorio.saveAndFlush(
                RevisionPersistenceMapper.aEntidad(tramite, solicitudId, revision));
    }

    @Override
    public Map<Long, List<Revision>> buscar(TipoTramite tramite, Collection<Long> solicitudes) {
        return switch (tramite) {
            case PARTIDO -> agrupar(
                    repositorio.findByPartyIdInOrderByActedAtAscIdAsc(solicitudes),
                    RevisionJpaEntity::getPartyId);
            case CANDIDATURA -> agrupar(
                    repositorio.findByCandidacyIdInOrderByActedAtAscIdAsc(solicitudes),
                    RevisionJpaEntity::getCandidacyId);
        };
    }

    private static Map<Long, List<Revision>> agrupar(
            List<RevisionJpaEntity> entidades,
            Function<RevisionJpaEntity, Long> solicitud) {

        return entidades.stream().collect(Collectors.groupingBy(
                solicitud,
                Collectors.mapping(
                        RevisionPersistenceMapper::aDominio,
                        Collectors.toList())));
    }
}
