package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.repositories;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Territorio;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.entities.CentroJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface CentroJpaRepository extends JpaRepository<CentroJpaEntity, Long> {

    String CON_OCUPACION = """
            select new com.luisbaquiax.adminelectoralservice.modules.adminelectoral
                .centrosvotacion.infrastructure.persistence.repositories.CentroOcupacionFila(
                c, count(m.id), coalesce(sum(m.capacity), 0L), coalesce(sum(m.occupied), 0L))
            from CentroJpaEntity c
            left join MesaJpaEntity m on m.centerId = c.id
            """;

    Optional<CentroJpaEntity> findByElectionIdAndCode(long electionId, String code);

    boolean existsByElectionIdAndMunicipalityCodeAndIdNot(
            long electionId,
            String municipalityCode,
            long id);

    @Query(CON_OCUPACION + " where c.electionId = :eleccion and c.code = :codigo group by c")
    Optional<CentroOcupacionFila> buscarConOcupacion(
            @Param("eleccion") long eleccion,
            @Param("codigo") String codigo);

    @Query(value = CON_OCUPACION + " where c.electionId = :eleccion group by c",
            countQuery = "select count(c) from CentroJpaEntity c where c.electionId = :eleccion")
    Page<CentroOcupacionFila> listarConOcupacion(
            @Param("eleccion") long eleccion,
            Pageable pagina);

    @Query("select distinct c.municipalityCode from CentroJpaEntity c where c.electionId = :id")
    Set<String> municipios(@Param("id") long eleccion);

    /** Agrupa por código: el nombre guardado puede variar si RENAP lo cambió entre centros. */
    @Query("""
            select new com.luisbaquiax.adminelectoralservice.modules.adminelectoral
                .centrosvotacion.domain.models.Territorio(
                c.departmentCode, max(c.departmentName),
                c.municipalityCode, max(c.municipalityName))
            from CentroJpaEntity c
            where c.electionId = :id
            group by c.departmentCode, c.municipalityCode
            order by c.municipalityCode
            """)
    List<Territorio> territorios(@Param("id") long eleccion);

    @Query("""
            select c.code from CentroJpaEntity c
            where c.electionId = :id
              and not exists (select 1 from MesaJpaEntity m where m.centerId = c.id)
            order by c.code
            """)
    List<String> codigosSinMesas(@Param("id") long eleccion);
}
