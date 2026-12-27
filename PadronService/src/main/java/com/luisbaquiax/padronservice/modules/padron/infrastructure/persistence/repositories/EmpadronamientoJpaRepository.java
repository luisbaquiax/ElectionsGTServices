package com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.repositories;

import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.entities.EmpadronamientoJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EmpadronamientoJpaRepository
        extends JpaRepository<EmpadronamientoJpaEntity, Long> {

    boolean existsByElectionIdAndCitizenCui(long electionId, String citizenCui);

    Optional<EmpadronamientoJpaEntity> findByElectionIdAndCitizenCui(
            long electionId,
            String citizenCui);

    /** Los filtros nulos no se aplican. */
    @Query("""
            select e from EmpadronamientoJpaEntity e
            where e.electionId = :eleccionId
                and (:departamento is null or e.departmentCode = :departamento)
                and (:municipio is null or e.municipalityCode = :municipio)
                and (:centro is null or e.centerCode = :centro)
                and (:mesa is null or e.tableCode = :mesa)
            """)
    Page<EmpadronamientoJpaEntity> listar(
            @Param("eleccionId") long eleccionId,
            @Param("departamento") String departamento,
            @Param("municipio") String municipio,
            @Param("centro") String centro,
            @Param("mesa") String mesa,
            Pageable pagina);
}
