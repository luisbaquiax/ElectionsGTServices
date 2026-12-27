package com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@Entity
@Table(schema = "padron", name = "election_ref")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class EleccionJpaEntity {

    @Id
    @Column(name = "election_id")
    private Long id;

    private String code;

    private String name;

    @Column(name = "voter_registration_deadline")
    private Instant voterRegistrationDeadline;

    @Column(name = "voting_start")
    private Instant votingStart;
}
