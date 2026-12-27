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
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@Entity
@Table(schema = "adminelectoral", name = "party")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class PartidoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "election_id")
    private long electionId;

    private String name;

    private String acronym;

    private String phone;

    @Column(name = "representative_cui")
    private String representativeCui;

    @Column(name = "logo_file_id")
    private long logoFileId;

    @Column(name = "documentation_file_id")
    private long documentationFileId;

    @Enumerated(EnumType.STRING)
    private EstadoSolicitud status;

    @Version
    private long version;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
}
