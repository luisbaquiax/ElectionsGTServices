package com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.repositories;

import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.entities.EleccionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EleccionJpaRepository extends JpaRepository<EleccionJpaEntity, Long> {

    Optional<EleccionJpaEntity> findByCode(String code);
}
