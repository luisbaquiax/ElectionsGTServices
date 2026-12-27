package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.entities;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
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

/** Solo una de las dos referencias tiene valor. */
@Getter
@Entity
@Table(schema = "adminelectoral", name = "review_history")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class RevisionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "party_id")
    private Long partyId;

    @Column(name = "candidacy_id")
    private Long candidacyId;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status")
    private EstadoSolicitud previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status")
    private EstadoSolicitud newStatus;

    private String reason;

    @Column(name = "actor_user_id")
    private long actorUserId;

    @Column(name = "acted_at")
    private Instant actedAt;
}
