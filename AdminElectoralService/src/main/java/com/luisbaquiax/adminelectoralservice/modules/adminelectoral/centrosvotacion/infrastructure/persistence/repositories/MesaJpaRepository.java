package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.repositories;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.entities.MesaJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MesaJpaRepository extends JpaRepository<MesaJpaEntity, Long> {

    Optional<MesaJpaEntity> findByCenterIdAndCode(long centerId, String code);

    Page<MesaJpaEntity> findByCenterId(long centerId, Pageable pagina);

    @Query("""
            select m.id from MesaJpaEntity m
            join CentroJpaEntity c on c.id = m.centerId
            where c.electionId = :eleccion and c.municipalityCode = :municipio
              and m.occupied < m.capacity
            order by m.capacity - m.occupied desc, m.id
            limit 1
            """)
    Optional<Long> buscarConMasLugares(
            @Param("eleccion") long eleccion,
            @Param("municipio") String municipio);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from MesaJpaEntity m where m.id = :id")
    Optional<MesaJpaEntity> bloquear(@Param("id") long id);
}
