package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.repositories;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.entities.PartidoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PartidoJpaRepository
        extends JpaRepository<PartidoJpaEntity, Long>, JpaSpecificationExecutor<PartidoJpaEntity> {

    Optional<PartidoJpaEntity> findByElectionIdAndRepresentativeCuiAndStatusNot(
            long electionId,
            String representativeCui,
            EstadoSolicitud status);

    /** Usa las mismas expresiones que los índices únicos. */
    @Query("""
            select p from PartidoJpaEntity p
            where p.electionId = :eleccion and p.status <> :rechazado
              and (lower(trim(p.name)) = lower(trim(:nombre))
                or lower(trim(p.acronym)) = lower(trim(:siglas)))
            """)
    List<PartidoJpaEntity> buscarConNombreOSiglas(
            @Param("eleccion") long eleccion,
            @Param("nombre") String nombre,
            @Param("siglas") String siglas,
            @Param("rechazado") EstadoSolicitud rechazado);
}
