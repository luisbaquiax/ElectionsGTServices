package com.luisbaquiax.notificationservice.modules.notifications.usecases.listar.application;

import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.notificationservice.modules.shared.application.api.pagination.Pagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Registro de notificaciones con el estado de su envío. */
@Service
@RequiredArgsConstructor
public class ListarNotificacionesUseCase {

    private final INotificacionRepository notificaciones;

    @Transactional(readOnly = true)
    public Pagina<ListarNotificacionesResult> ejecutar(ListarNotificacionesQuery query) {
        return notificaciones.listar(query.estado(), query.pagina())
                .convertir(ListarNotificacionesResult::desde);
    }
}
