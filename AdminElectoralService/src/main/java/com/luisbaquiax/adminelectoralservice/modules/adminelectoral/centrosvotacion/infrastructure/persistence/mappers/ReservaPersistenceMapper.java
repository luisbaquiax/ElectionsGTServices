package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.mappers;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Reserva;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.entities.ReservaJpaEntity;

public final class ReservaPersistenceMapper {

    private ReservaPersistenceMapper() {
    }

    public static ReservaJpaEntity aEntidad(Reserva reserva) {
        return new ReservaJpaEntity(
                reserva.sagaId(),
                reserva.eleccionId(),
                reserva.mesaId(),
                reserva.estado(),
                reserva.reservadaEn(),
                reserva.liberadaEn());
    }

    public static Reserva aDominio(ReservaJpaEntity entidad) {
        return new Reserva(
                entidad.getSagaId(),
                entidad.getElectionId(),
                entidad.getTableId(),
                entidad.getStatus(),
                entidad.getReservedAt(),
                entidad.getReleasedAt());
    }
}
