package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.adapters;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.StaleRequestVersionException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.CandidateAlreadyRegisteredException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PositionAlreadyTakenException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.persistence.Paginacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.persistence.Restricciones;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.FiltroCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.entities.CandidaturaJpaEntity;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.entities.PartidoJpaEntity;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.mappers.CandidaturaPersistenceMapper;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.repositories.CandidaturaJpaRepository;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
class CandidaturaPersistenceAdapter implements ICandidaturaRepository {

    private final CandidaturaJpaRepository repositorio;

    @Override
    public Optional<Candidatura> buscar(long id) {
        return repositorio.findById(id).map(CandidaturaPersistenceMapper::aDominio);
    }

    @Override
    public Optional<Candidatura> buscarActivaDe(long eleccionId, Cui ciudadano) {
        return repositorio.findByElectionIdAndCitizenCuiAndStatusNot(
                        eleccionId,
                        ciudadano.valor(),
                        EstadoSolicitud.RECHAZADO)
                .map(CandidaturaPersistenceMapper::aDominio);
    }

    @Override
    public Optional<Candidatura> buscarActivaEnCargo(
            long partidoId,
            Cargo cargo,
            String municipio) {

        Optional<CandidaturaJpaEntity> encontrada = municipio == null
                ? repositorio.findByPartyIdAndPositionAndStatusNot(
                        partidoId,
                        cargo,
                        EstadoSolicitud.RECHAZADO)
                : repositorio.findByPartyIdAndPositionAndMunicipalityCodeAndStatusNot(
                        partidoId,
                        cargo,
                        municipio,
                        EstadoSolicitud.RECHAZADO);
        return encontrada.map(CandidaturaPersistenceMapper::aDominio);
    }

    @Override
    public Pagina<Candidatura> listar(FiltroCandidaturas filtro, SolicitudPagina solicitud) {
        return Paginacion.convertir(repositorio
                .findAll(especificar(filtro), Paginacion.pedir(solicitud, Sort.by("id")))
                .map(CandidaturaPersistenceMapper::aDominio));
    }

    @Override
    public Candidatura guardar(Candidatura candidatura) {
        try {
            return CandidaturaPersistenceMapper.aDominio(repositorio.saveAndFlush(
                    CandidaturaPersistenceMapper.aEntidad(candidatura)));
        } catch (OptimisticLockingFailureException ex) {
            throw new StaleRequestVersionException();
        } catch (DataIntegrityViolationException ex) {
            throw switch (Restricciones.incumplida(ex)) {
                case "ux_candidacy_active_citizen" -> new CandidateAlreadyRegisteredException();
                case "ux_candidacy_active_president", "ux_candidacy_active_mayor" ->
                        new PositionAlreadyTakenException();
                default -> ex;
            };
        }
    }

    private static Specification<CandidaturaJpaEntity> especificar(FiltroCandidaturas filtro) {
        return (candidatura, consulta, criterios) -> {
            List<Predicate> condiciones = new ArrayList<>();
            if (filtro.eleccionId() != null)
                condiciones.add(criterios.equal(
                        candidatura.get("electionId"), filtro.eleccionId()));
            if (filtro.estado() != null)
                condiciones.add(criterios.equal(candidatura.get("status"), filtro.estado()));
            if (filtro.cargo() != null)
                condiciones.add(criterios.equal(candidatura.get("position"), filtro.cargo()));
            if (filtro.municipio() != null)
                condiciones.add(criterios.equal(
                        candidatura.get("municipalityCode"), filtro.municipio()));
            if (filtro.representante() != null) {
                Subquery<Long> partidos = consulta.subquery(Long.class);
                Root<PartidoJpaEntity> partido = partidos.from(PartidoJpaEntity.class);
                partidos.select(partido.get("id")).where(criterios.equal(
                        partido.get("representativeCui"), filtro.representante().valor()));
                condiciones.add(candidatura.get("partyId").in(partidos));
            }
            return criterios.and(condiciones.toArray(Predicate[]::new));
        };
    }
}
