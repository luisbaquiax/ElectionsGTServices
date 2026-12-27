package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.http;

import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.IContactoLookup;
import com.luisbaquiax.notificationservice.modules.notifications.domain.exceptions.UsersTimeoutException;
import com.luisbaquiax.notificationservice.modules.notifications.domain.exceptions.UsersUnavailableException;
import com.luisbaquiax.notificationservice.modules.shared.application.api.errors.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.retry.RetryException;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.net.http.HttpTimeoutException;
import java.util.Optional;

/** Llama directamente a Users, por su nombre en Eureka y con la credencial de servicio. */
@Component
@RequiredArgsConstructor
class UsersContactoAdapter implements IContactoLookup {

    private static final String CONTACTO = "http://users-service/internal/cuentas/contacto";

    private final RestClient clienteInterno;
    private final RetryTemplate reintentosInternos;

    @Override
    public Optional<String> buscarCorreo(String cui) {
        try {
            return reintentosInternos.execute(() -> consultar(cui));
        } catch (RetryException ex) {
            throw traducir(ex.getCause());
        }
    }

    private Optional<String> consultar(String cui) {
        try {
            ContactoResponse contacto = clienteInterno.post()
                    .uri(CONTACTO)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new ContactoRequest(cui))
                    .retrieve()
                    .body(ContactoResponse.class);
            if (contacto == null || contacto.correo() == null)
                throw new UsersUnavailableException(null);
            return Optional.of(contacto.correo());
        } catch (HttpClientErrorException.NotFound _) {
            return Optional.empty();
        }
    }

    /** Incluye el caso de que Eureka no tenga ninguna instancia de Users. */
    private static ExternalServiceException traducir(Throwable causa) {
        if (causa instanceof ExternalServiceException conocida)
            return conocida;
        if (causa.getCause() instanceof HttpTimeoutException)
            return new UsersTimeoutException(causa);
        return new UsersUnavailableException(causa);
    }
}
