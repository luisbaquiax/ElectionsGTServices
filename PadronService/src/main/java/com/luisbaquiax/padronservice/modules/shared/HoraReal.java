package com.luisbaquiax.padronservice.modules.shared;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;

/**
 * Hora del sistema, aunque el reloj de la aplicación esté simulado. Es para lo que depende del
 * tiempo transcurrido, como los reintentos; las reglas de la elección usan {@code Clock}.
 */
@Component
public class HoraReal {

    public Instant ahora() {
        return Instant.now();
    }
}
