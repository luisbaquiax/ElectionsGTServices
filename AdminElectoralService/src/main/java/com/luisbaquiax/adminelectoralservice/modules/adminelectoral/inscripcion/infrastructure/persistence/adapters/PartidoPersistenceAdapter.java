package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.adapters;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.StaleRequestVersionException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.persistence.Paginacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.persistence.Restricciones;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.FiltroPartidos;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PartyAcronymTakenException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PartyNameTakenException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.RepresentativeAlreadyHasPartyException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.entities.PartidoJpaEntity;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.mappers.PartidoPersistenceMapper;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.repositories.PartidoJpaRepository;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
class PartidoPersistenceAdapter implements IPartidoRepository {

    private final PartidoJpaRepository repositorio;

    @Override
    public Optional<Partido> buscar(long id) {
        return repositorio.findById(id).map(PartidoPersistenceMapper::aDominio);
    }

    @Override
    public List<Partido> buscarTodos(Collection<Long> ids) {
        return repositorio.findAllById(ids).stream()
                .map(PartidoPersistenceMapper::aDominio)
                .toList();
    }

    @Override
    public Optional<Partido> buscarActivoDe(long eleccionId, Cui representante) {
        return repositorio.findByElectionIdAndRepresentativeCuiAndStatusNot(
                        eleccionId,
                        representante.valor(),
                        EstadoSolicitud.RECHAZADO)
                .map(PartidoPersistenceMapper::aDominio);
    }

    @Override
    public List<Partido> buscarActivosConNombreOSiglas(
            long eleccionId,
            String nombre,
            String siglas) {

        return repositorio.buscarConNombreOSiglas(
                        eleccionId,
                        nombre,
                        siglas,
                        EstadoSolicitud.RECHAZADO)
                .stream()
                .map(PartidoPersistenceMapper::aDominio)
                .toList();
    }

    @Override
    public Pagina<Partido> listar(FiltroPartidos filtro, SolicitudPagina solicitud) {
        return Paginacion.convertir(repositorio
                .findAll(especificar(filtro), Paginacion.pedir(solicitud, Sort.by("id")))
                .map(PartidoPersistenceMapper::aDominio));
    }

    @Override
    public Partido guardar(Partido partido) {
        try {
            return PartidoPersistenceMapper.aDominio(
                    repositorio.saveAndFlush(PartidoPersistenceMapper.aEntidad(partido)));
        } catch (OptimisticLockingFailureException ex) {
            throw new StaleRequestVersionException();
        } catch (DataIntegrityViolationException ex) {
            throw switch (Restricciones.incumplida(ex)) {
                case "ux_party_active_name" -> new PartyNameTakenException();
                case "ux_party_active_acronym" -> new PartyAcronymTakenException();
                case "ux_party_active_representative" ->
                        new RepresentativeAlreadyHasPartyException();
                default -> ex;
            };
        }
    }

    private static Specification<PartidoJpaEntity> especificar(FiltroPartidos filtro) {
        return (partido, consulta, criterios) -> {
            List<Predicate> condiciones = new ArrayList<>();
            if (filtro.eleccionId() != null)
                condiciones.add(criterios.equal(
                        partido.get("electionId"), filtro.eleccionId()));
            if (filtro.estado() != null)
                condiciones.add(criterios.equal(partido.get("status"), filtro.estado()));
            if (filtro.representante() != null)
                condiciones.add(criterios.equal(
                        partido.get("representativeCui"), filtro.representante().valor()));
            return criterios.and(condiciones.toArray(Predicate[]::new));
        };
    }
}
