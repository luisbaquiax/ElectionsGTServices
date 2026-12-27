package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.persistence.entities;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.TipoNotificacion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Getter
@Entity
@Table(schema = "notifications", name = "notification")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class NotificacionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "trace_id")
    private String traceId;

    @Column(name = "recipient_cui")
    private String recipientCui;

    @Column(name = "recipient_email")
    private String recipientEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "procedure_type")
    private TipoNotificacion procedureType;

    @Column(name = "reference_id")
    private long referenceId;

    @Column(name = "procedure_status")
    private String procedureStatus;

    private String reason;

    private String subject;

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, String> data;

    @Enumerated(EnumType.STRING)
    @Column(name = "send_status")
    private EstadoEnvio sendStatus;

    private int attempts;

    @Column(name = "last_attempt_at")
    private Instant lastAttemptAt;

    @Column(name = "next_attempt_at")
    private Instant nextAttemptAt;

    @Column(name = "last_error")
    private String lastError;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "created_at")
    private Instant createdAt;
}
