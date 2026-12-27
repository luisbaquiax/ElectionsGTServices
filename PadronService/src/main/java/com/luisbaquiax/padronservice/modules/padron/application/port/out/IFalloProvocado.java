package com.luisbaquiax.padronservice.modules.padron.application.port.out;

import com.luisbaquiax.padronservice.modules.shared.Cui;

/** Punto donde se provoca un fallo para mostrar la compensación. Solo actúa en el perfil demo. */
public interface IFalloProvocado {

    void comprobar(Cui ciudadano);
}
