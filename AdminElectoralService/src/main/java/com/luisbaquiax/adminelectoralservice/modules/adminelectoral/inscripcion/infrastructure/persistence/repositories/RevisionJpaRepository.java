package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.repositories;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.entities.RevisionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface RevisionJpaRepository extends JpaRepository<RevisionJpaEntity, Long> {

    List<RevisionJpaEntity> findByPartyIdInOrderByActedAtAscIdAsc(Collection<Long> ids);

    List<RevisionJpaEntity> findByCandidacyIdInOrderByActedAtAscIdAsc(Collection<Long> ids);
}
