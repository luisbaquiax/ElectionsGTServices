package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.persistence.adapters;

import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.notificationservice.modules.notifications.infrastructure.persistence.entities.NotificacionJpaEntity;
import com.luisbaquiax.notificationservice.modules.notifications.infrastructure.persistence.mappers.NotificacionPersistenceMapper;
import com.luisbaquiax.notificationservice.modules.notifications.infrastructure.persistence.repositories.NotificacionJpaRepository;
import com.luisbaquiax.notificationservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.notificationservice.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
class NotificacionPersistenceAdapter implements INotificacionRepository {

    private static final Sort RECIENTES_PRIMERO = Sort.by("id").descending();

    private final NotificacionJpaRepository repositorio;

    @Override
    public Optional<Notificacion> bloquear(long id) {
        return repositorio.bloquear(id).map(NotificacionPersistenceMapper::aDominio);
    }

    @Override
    public Optional<Notificacion> bloquearSiguiente(Instant ahora) {
        return repositorio.bloquearSiguiente(ahora).map(NotificacionPersistenceMapper::aDominio);
    }

    @Override
    public Pagina<Notificacion> listar(EstadoEnvio estado, SolicitudPagina solicitud) {
        PageRequest pagina = PageRequest.of(
                solicitud.pagina(),
                solicitud.tamano(),
                RECIENTES_PRIMERO);
        Page<NotificacionJpaEntity> resultado = estado == null
                ? repositorio.findAll(pagina)
                : repositorio.findBySendStatus(estado, pagina);
        return new Pagina<>(
                resultado.map(NotificacionPersistenceMapper::aDominio).getContent(),
                solicitud.pagina(),
                solicitud.tamano(),
                resultado.getTotalElements());
    }

    @Override
    public Notificacion guardar(Notificacion notificacion) {
        return NotificacionPersistenceMapper.aDominio(
                repositorio.save(NotificacionPersistenceMapper.aEntidad(notificacion)));
    }
}
