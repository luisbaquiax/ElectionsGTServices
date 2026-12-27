package com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.repositories;

import com.luisbaquiax.padronservice.modules.padron.domain.models.EstadoSaga;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.entities.SagaJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SagaJpaRepository extends JpaRepository<SagaJpaEntity, UUID> {

    List<SagaJpaEntity> findByElectionIdAndCitizenCuiOrderByStartedAtDesc(
            long electionId,
            String citizenCui);

    Page<SagaJpaEntity> findByElectionId(long electionId, Pageable pagina);

    Page<SagaJpaEntity> findByElectionIdAndStatus(
            long electionId,
            EstadoSaga status,
            Pageable pagina);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SagaJpaEntity s where s.id = :id")
    Optional<SagaJpaEntity> bloquear(@Param("id") UUID id);

    @Query(nativeQuery = true, value = """
            select * from padron.registration_saga
            where status in ('INICIADA', 'COMPENSANDO') and next_attempt_at <= :ahora
            order by next_attempt_at, id
            limit 1
            for update skip locked
            """)
    Optional<SagaJpaEntity> bloquearSiguiente(@Param("ahora") Instant ahora);
}
