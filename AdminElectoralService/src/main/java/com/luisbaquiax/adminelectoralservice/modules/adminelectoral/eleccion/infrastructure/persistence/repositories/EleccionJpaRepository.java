package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.infrastructure.persistence.repositories;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.infrastructure.persistence.entities.EleccionJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EleccionJpaRepository extends JpaRepository<EleccionJpaEntity, Long> {

    Optional<EleccionJpaEntity> findByCode(String code);

    boolean existsByStatusNot(EstadoEleccion status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from EleccionJpaEntity e where e.code = :code")
    Optional<EleccionJpaEntity> bloquear(@Param("code") String code);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from EleccionJpaEntity e where e.id = :id")
    Optional<EleccionJpaEntity> bloquearPorId(@Param("id") long id);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select e from EleccionJpaEntity e where e.code = :code")
    Optional<EleccionJpaEntity> bloquearCompartida(@Param("code") String code);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select e from EleccionJpaEntity e where e.id = :id")
    Optional<EleccionJpaEntity> bloquearCompartidaPorId(@Param("id") long id);
}
