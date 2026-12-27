package com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.repositories;

import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.entities.SagaPasoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface SagaPasoJpaRepository extends JpaRepository<SagaPasoJpaEntity, Long> {

    List<SagaPasoJpaEntity> findBySagaIdInOrderById(Collection<UUID> sagaIds);
}
