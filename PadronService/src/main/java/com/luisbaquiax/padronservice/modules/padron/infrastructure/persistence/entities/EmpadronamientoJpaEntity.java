package com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import java.util.UUID;

@Getter
@Entity
@Table(schema = "padron", name = "voter_registration")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class EmpadronamientoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "saga_id")
    private UUID sagaId;

    @Column(name = "election_id")
    private long electionId;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "citizen_cui")
    private String citizenCui;

    @Column(name = "table_id")
    private long tableId;

    @Column(name = "table_code")
    private String tableCode;

    @Column(name = "center_code")
    private String centerCode;

    @Column(name = "center_name")
    private String centerName;

    @Column(name = "center_address")
    private String centerAddress;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "department_code")
    private String departmentCode;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "municipality_code")
    private String municipalityCode;

    private boolean enabled;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "registered_at")
    private Instant registeredAt;
}
