package com.luisbaquiax.notificationservice.modules.notifications.application.port.out;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Mensaje;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;

public interface IPlantillaCorreo {

    /** Llena la plantilla del trámite con los datos guardados. */
    Mensaje llenar(Notificacion notificacion);
}
