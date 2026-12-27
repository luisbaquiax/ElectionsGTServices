package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.entities;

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

import java.time.Instant;

@Getter
@Entity
@Table(schema = "adminelectoral", name = "polling_center")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class CentroJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "election_id")
    private long electionId;

    private String code;

    private String name;

    private String address;

    @Column(name = "department_code")
    private String departmentCode;
    @Column(name = "department_name")
    private String departmentName;

    @Column(name = "municipality_code")
    private String municipalityCode;
    @Column(name = "municipality_name")
    private String municipalityName;

    @Column(name = "created_at")
    private Instant createdAt;
}
