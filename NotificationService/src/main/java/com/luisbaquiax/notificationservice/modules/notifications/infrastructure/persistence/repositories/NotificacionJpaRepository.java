package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.persistence.repositories;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.notificationservice.modules.notifications.infrastructure.persistence.entities.NotificacionJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface NotificacionJpaRepository extends JpaRepository<NotificacionJpaEntity, Long> {

    Page<NotificacionJpaEntity> findBySendStatus(EstadoEnvio sendStatus, Pageable pagina);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from NotificacionJpaEntity n where n.id = :id")
    Optional<NotificacionJpaEntity> bloquear(@Param("id") long id);

    @Query(nativeQuery = true, value = """
            select * from notifications.notification
            where send_status = 'PENDIENTE' and next_attempt_at <= :ahora
            order by next_attempt_at, id
            limit 1
            for update skip locked
            """)
    Optional<NotificacionJpaEntity> bloquearSiguiente(@Param("ahora") Instant ahora);
}
