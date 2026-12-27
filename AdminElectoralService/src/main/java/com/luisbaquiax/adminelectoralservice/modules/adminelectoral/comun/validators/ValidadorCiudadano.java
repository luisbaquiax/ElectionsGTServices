package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.validators;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.domain.exceptions.CitizenDisabledException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.domain.exceptions.CitizenNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.domain.exceptions.CitizenUnderageException;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.ICiudadanoLookup;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import com.luisbaquiax.adminelectoralservice.modules.shared.HoraGuatemala;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;

/** Puede llamar a RENAP: no debe usarse dentro de una transacción. */
@Component
@RequiredArgsConstructor
public class ValidadorCiudadano {

    private static final int MAYORIA_DE_EDAD = 18;

    private final ICiudadanoLookup ciudadanos;

    /** Comprueba que exista, esté habilitado y sea mayor de edad el día de la jornada. */
    public CiudadanoResumen validar(Cui cui, Instant inicioJornada) {
        CiudadanoResumen ciudadano = ciudadanos.buscarPorCui(cui)
                .orElseThrow(CitizenNotFoundException::new);
        if (!ciudadano.habilitado())
            throw new CitizenDisabledException();
        LocalDate jornada = HoraGuatemala.desde(inicioJornada).toLocalDate();
        if (ciudadano.fechaNacimiento().plusYears(MAYORIA_DE_EDAD).isAfter(jornada))
            throw new CitizenUnderageException();
        return ciudadano;
    }
}
