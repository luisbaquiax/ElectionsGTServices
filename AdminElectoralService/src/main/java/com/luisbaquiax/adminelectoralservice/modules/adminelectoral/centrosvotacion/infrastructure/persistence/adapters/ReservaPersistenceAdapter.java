package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.adapters;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IReservaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Reserva;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.mappers.ReservaPersistenceMapper;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.repositories.ReservaJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class ReservaPersistenceAdapter implements IReservaRepository {

    private final ReservaJpaRepository repositorio;
    private final JdbcClient jdbc;

    /** Bloqueo por valor: no hay una fila que bloquear antes de la primera operación. */
    @Override
    public void bloquear(UUID sagaId) {
        jdbc.sql("select pg_advisory_xact_lock(hashtextextended(:saga, 0))")
                .param("saga", sagaId.toString())
                .query()
                .listOfRows();
    }

    @Override
    public Optional<Reserva> buscar(UUID sagaId) {
        return repositorio.findById(sagaId).map(ReservaPersistenceMapper::aDominio);
    }

    @Override
    public Reserva guardar(Reserva reserva) {
        return ReservaPersistenceMapper.aDominio(
                repositorio.saveAndFlush(ReservaPersistenceMapper.aEntidad(reserva)));
    }
}
