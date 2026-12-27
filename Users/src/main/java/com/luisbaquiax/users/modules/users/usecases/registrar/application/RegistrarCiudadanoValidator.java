package com.luisbaquiax.users.modules.users.usecases.registrar.application;

import com.luisbaquiax.users.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.users.modules.renap.application.api.ICiudadanoLookup;
import com.luisbaquiax.users.modules.shared.Cui;
import com.luisbaquiax.users.modules.users.application.port.out.IUsuarioRepository;
import com.luisbaquiax.users.modules.users.domain.exceptions.AccountAlreadyRegisteredException;
import com.luisbaquiax.users.modules.users.domain.exceptions.CitizenDisabledException;
import com.luisbaquiax.users.modules.users.domain.exceptions.CitizenNotFoundException;
import com.luisbaquiax.users.modules.users.usecases.validators.ReglaContrasena;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Reglas del autorregistro, en el orden en que se comprueban. */
@Component
@RequiredArgsConstructor
public class RegistrarCiudadanoValidator {

    private final ReglaContrasena contrasena;
    private final IUsuarioRepository usuarios;
    private final ICiudadanoLookup ciudadanos;

    /** Reglas locales: evitan consultar RENAP en vano. */
    public void validarCuenta(Cui cui, String contrasenaNueva) {
        contrasena.validar(contrasenaNueva);
        // Ante concurrencia decide la restricción única de la base.
        if (usuarios.existePorUsername(cui.valor()))
            throw new AccountAlreadyRegisteredException();
    }

    /** Llama a RENAP: debe usarse fuera de transacción. */
    public void validarEnRenap(Cui cui) {
        CiudadanoResumen ciudadano = ciudadanos.buscarPorCui(cui)
                .orElseThrow(CitizenNotFoundException::new);
        if (!ciudadano.habilitado())
            throw new CitizenDisabledException();
    }
}
