package com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.mappers;

import com.luisbaquiax.padronservice.modules.padron.domain.models.EjecucionSaga;
import com.luisbaquiax.padronservice.modules.padron.domain.models.Fallo;
import com.luisbaquiax.padronservice.modules.padron.domain.models.PasoEjecutado;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.entities.SagaJpaEntity;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.entities.SagaPasoJpaEntity;
import com.luisbaquiax.padronservice.modules.shared.Cui;

import java.util.List;
import java.util.UUID;

public final class SagaPersistenceMapper {

    private SagaPersistenceMapper() {
    }

    public static SagaJpaEntity aEntidad(EjecucionSaga saga) {
        Fallo fallo = saga.fallo();
        return new SagaJpaEntity(
                saga.id(),
                saga.eleccionId(),
                saga.ciudadano().valor(),
                saga.estado(),
                saga.paso(),
                saga.mesaId(),
                fallo == null ? null : fallo.codigo(),
                fallo == null ? null : fallo.motivo(),
                saga.intentos(),
                saga.proximoIntentoEn(),
                saga.trazaId(),
                saga.version(),
                saga.iniciadaEn(),
                saga.actualizadaEn(),
                saga.finalizadaEn());
    }

    public static SagaPasoJpaEntity aEntidad(UUID sagaId, PasoEjecutado paso) {
        return new SagaPasoJpaEntity(
                paso.id(),
                sagaId,
                paso.paso(),
                paso.resultado(),
                paso.detalle(),
                paso.ocurridoEn());
    }

    public static EjecucionSaga aDominio(SagaJpaEntity entidad, List<SagaPasoJpaEntity> pasos) {
        return new EjecucionSaga(
                entidad.getId(),
                entidad.getElectionId(),
                new Cui(entidad.getCitizenCui()),
                entidad.getStatus(),
                entidad.getCurrentStep(),
                entidad.getTableId(),
                entidad.getFailureCode() == null
                        ? null
                        : new Fallo(entidad.getFailureCode(), entidad.getFailureReason()),
                entidad.getAttempts(),
                entidad.getNextAttemptAt(),
                entidad.getTraceId(),
                entidad.getVersion(),
                entidad.getStartedAt(),
                entidad.getUpdatedAt(),
                entidad.getFinishedAt(),
                pasos.stream().map(SagaPersistenceMapper::paso).toList());
    }

    private static PasoEjecutado paso(SagaPasoJpaEntity entidad) {
        return new PasoEjecutado(
                entidad.getId(),
                entidad.getStep(),
                entidad.getOutcome(),
                entidad.getDetail(),
                entidad.getOccurredAt());
    }
}
