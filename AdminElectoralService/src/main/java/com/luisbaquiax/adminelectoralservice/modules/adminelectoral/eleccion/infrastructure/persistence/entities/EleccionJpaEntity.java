package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.infrastructure.persistence.entities;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@Entity
@Table(schema = "adminelectoral", name = "election")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class EleccionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private String name;

    @Column(name = "party_registration_deadline")
    private Instant partyRegistrationDeadline;

    @Column(name = "candidacy_registration_deadline")
    private Instant candidacyRegistrationDeadline;

    @Column(name = "voter_registration_deadline")
    private Instant voterRegistrationDeadline;

    @Column(name = "voting_start")
    private Instant votingStart;

    @Column(name = "voting_end")
    private Instant votingEnd;

    @Enumerated(EnumType.STRING)
    private EstadoEleccion status;

    @Version
    private long version;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
}
