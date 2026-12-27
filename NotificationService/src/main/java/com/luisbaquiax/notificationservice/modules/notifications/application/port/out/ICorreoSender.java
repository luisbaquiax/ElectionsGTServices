package com.luisbaquiax.notificationservice.modules.notifications.application.port.out;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Mensaje;

public interface ICorreoSender {

    /** No lanza excepciones si el servidor falla: lo indica en el resultado. */
    ResultadoEnvio enviar(String destinatario, Mensaje mensaje);
}
