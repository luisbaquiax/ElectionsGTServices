package com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.entities;

import com.luisbaquiax.padronservice.modules.padron.domain.models.PasoSaga;
import com.luisbaquiax.padronservice.modules.padron.domain.models.ResultadoPaso;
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

import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@Table(schema = "padron", name = "registration_saga_step")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class SagaPasoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "saga_id")
    private UUID sagaId;

    @Enumerated(EnumType.STRING)
    private PasoSaga step;

    @Enumerated(EnumType.STRING)
    private ResultadoPaso outcome;

    private String detail;

    @Column(name = "occurred_at")
    private Instant occurredAt;
}
