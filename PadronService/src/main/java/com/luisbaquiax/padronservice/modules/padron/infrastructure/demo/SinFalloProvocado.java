package com.luisbaquiax.padronservice.modules.padron.infrastructure.demo;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.IFalloProvocado;
import com.luisbaquiax.padronservice.modules.shared.Cui;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!demo")
class SinFalloProvocado implements IFalloProvocado {

    @Override
    public void comprobar(Cui ciudadano) {
        // Fuera del perfil demo no se provoca ningún fallo.
    }
}
