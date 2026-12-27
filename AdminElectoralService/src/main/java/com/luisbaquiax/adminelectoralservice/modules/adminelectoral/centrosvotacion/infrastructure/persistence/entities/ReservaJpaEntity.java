package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.entities;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.EstadoReserva;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(schema = "adminelectoral", name = "table_reservation")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class ReservaJpaEntity {

    @Id
    @Column(name = "saga_id")
    private UUID sagaId;

    @Column(name = "election_id")
    private Long electionId;

    @Column(name = "table_id")
    private Long tableId;

    @Enumerated(EnumType.STRING)
    private EstadoReserva status;

    @Column(name = "reserved_at")
    private Instant reservedAt;

    @Column(name = "released_at")
    private Instant releasedAt;
}
