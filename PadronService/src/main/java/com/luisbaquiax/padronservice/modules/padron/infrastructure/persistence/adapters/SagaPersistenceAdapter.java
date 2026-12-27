package com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.adapters;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.ISagaRepository;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.RegistrationInProgressException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EjecucionSaga;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EstadoSaga;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.Restricciones;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.entities.SagaJpaEntity;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.entities.SagaPasoJpaEntity;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.mappers.SagaPersistenceMapper;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.repositories.SagaJpaRepository;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.repositories.SagaPasoJpaRepository;
import com.luisbaquiax.padronservice.modules.shared.Cui;
import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
class SagaPersistenceAdapter implements ISagaRepository {

    private static final String EN_CURSO_UNICA = "ux_registration_saga_active";
    private static final Sort RECIENTES_PRIMERO = Sort.by("startedAt", "id").descending();

    private final SagaJpaRepository repositorio;
    private final SagaPasoJpaRepository pasos;

    @Override
    public Optional<EjecucionSaga> bloquear(UUID id) {
        return repositorio.bloquear(id).map(this::conPasos);
    }

    @Override
    public Optional<EjecucionSaga> bloquearSiguiente(Instant ahora) {
        return repositorio.bloquearSiguiente(ahora).map(this::conPasos);
    }

    @Override
    public List<EjecucionSaga> listarDelCiudadano(long eleccionId, Cui ciudadano) {
        return conPasos(repositorio.findByElectionIdAndCitizenCuiOrderByStartedAtDesc(
                eleccionId,
                ciudadano.valor()));
    }

    @Override
    public Pagina<EjecucionSaga> listar(
            long eleccionId,
            EstadoSaga estado,
            SolicitudPagina solicitud) {

        PageRequest pagina = PageRequest.of(
                solicitud.pagina(),
                solicitud.tamano(),
                RECIENTES_PRIMERO);
        Page<SagaJpaEntity> resultado = estado == null
                ? repositorio.findByElectionId(eleccionId, pagina)
                : repositorio.findByElectionIdAndStatus(eleccionId, estado, pagina);
        return new Pagina<>(
                conPasos(resultado.getContent()),
                solicitud.pagina(),
                solicitud.tamano(),
                resultado.getTotalElements());
    }

    @Override
    public EjecucionSaga guardar(EjecucionSaga saga) {
        SagaJpaEntity guardada = guardarEjecucion(saga);
        pasos.saveAll(saga.pasos().stream()
                .filter(paso -> paso.id() == null)
                .map(paso -> SagaPersistenceMapper.aEntidad(saga.id(), paso))
                .toList());
        return conPasos(guardada);
    }

    private SagaJpaEntity guardarEjecucion(EjecucionSaga saga) {
        try {
            return repositorio.saveAndFlush(SagaPersistenceMapper.aEntidad(saga));
        } catch (DataIntegrityViolationException ex) {
            if (EN_CURSO_UNICA.equals(Restricciones.incumplida(ex)))
                throw new RegistrationInProgressException();
            throw ex;
        }
    }

    private EjecucionSaga conPasos(SagaJpaEntity entidad) {
        return conPasos(List.of(entidad)).getFirst();
    }

    /** Lee los pasos de todas en una sola consulta. */
    private List<EjecucionSaga> conPasos(List<SagaJpaEntity> entidades) {
        List<UUID> ids = entidades.stream().map(SagaJpaEntity::getId).toList();
        Map<UUID, List<SagaPasoJpaEntity>> porSaga = pasos.findBySagaIdInOrderById(ids).stream()
                .collect(Collectors.groupingBy(SagaPasoJpaEntity::getSagaId));
        return entidades.stream()
                .map(entidad -> SagaPersistenceMapper.aDominio(
                        entidad,
                        porSaga.getOrDefault(entidad.getId(), List.of())))
                .toList();
    }
}
