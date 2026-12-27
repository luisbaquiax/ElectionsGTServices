package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.validators;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions.CenterRequiredException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaConsulta;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Un municipio con candidaturas a alcaldía activas no puede quedarse sin centros. */
@Component
@RequiredArgsConstructor
public class ReglaMunicipioConCandidaturas {

    private final ICentroRepository centros;
    private final ICandidaturaConsulta candidaturas;

    /** Requiere la elección bloqueada en exclusiva. */
    public void validarRetiro(Centro centro) {
        if (!centros.hayOtroEnMunicipio(centro)
                && candidaturas.hayAlcaldiaActiva(centro.eleccionId(), centro.municipio()))
            throw new CenterRequiredException();
    }
}
