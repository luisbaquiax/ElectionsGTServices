package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.repositories;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.entities.CandidaturaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface CandidaturaJpaRepository
        extends JpaRepository<CandidaturaJpaEntity, Long>,
        JpaSpecificationExecutor<CandidaturaJpaEntity> {

    Optional<CandidaturaJpaEntity> findByElectionIdAndCitizenCuiAndStatusNot(
            long electionId,
            String citizenCui,
            EstadoSolicitud status);

    Optional<CandidaturaJpaEntity> findByPartyIdAndPositionAndStatusNot(
            long partyId,
            Cargo position,
            EstadoSolicitud status);

    Optional<CandidaturaJpaEntity> findByPartyIdAndPositionAndMunicipalityCodeAndStatusNot(
            long partyId,
            Cargo position,
            String municipalityCode,
            EstadoSolicitud status);
}
