package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.repositories;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.entities.ReservaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ReservaJpaRepository extends JpaRepository<ReservaJpaEntity, UUID> {
}
