package com.luisbaquiax.padronservice.modules.padron.infrastructure.demo;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.IFalloProvocado;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.DemonstrationFailureException;
import com.luisbaquiax.padronservice.modules.shared.Cui;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Set;

/** Hace fallar el registro de los CUI configurados, con el lugar ya reservado. */
@Component
@Profile("demo")
class FalloProvocado implements IFalloProvocado {

    private final Set<String> ciudadanos;

    FalloProvocado(@Value("${app.demo.cui-con-fallo}") Set<String> ciudadanos) {
        this.ciudadanos = ciudadanos;
    }

    @Override
    public void comprobar(Cui ciudadano) {
        if (ciudadanos.contains(ciudadano.valor()))
            throw new DemonstrationFailureException();
    }
}
