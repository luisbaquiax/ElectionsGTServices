package com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.entities;

import com.luisbaquiax.padronservice.modules.padron.domain.models.EstadoSaga;
import com.luisbaquiax.padronservice.modules.padron.domain.models.PasoSaga;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@Table(schema = "padron", name = "registration_saga")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class SagaJpaEntity {

    @Id
    private UUID id;

    @Column(name = "election_id")
    private long electionId;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "citizen_cui")
    private String citizenCui;

    @Enumerated(EnumType.STRING)
    private EstadoSaga status;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_step")
    private PasoSaga currentStep;

    @Column(name = "table_id")
    private Long tableId;

    @Column(name = "failure_code")
    private String failureCode;

    @Column(name = "failure_reason")
    private String failureReason;

    private int attempts;

    @Column(name = "next_attempt_at")
    private Instant nextAttemptAt;

    @Column(name = "trace_id")
    private String traceId;

    /** Nula en una ejecución nueva: así Spring Data la inserta aunque ya tenga id. */
    @Version
    private Long version;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;
}
