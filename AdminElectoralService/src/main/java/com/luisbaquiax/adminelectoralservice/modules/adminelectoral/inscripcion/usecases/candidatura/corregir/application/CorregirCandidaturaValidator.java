package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.corregir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.services.FlujoRevision;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaCandidatoNoRepresentante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaCandidatoUnico;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaCargoDisponible;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaMunicipioConCentros;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaPlazoCandidaturas;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Reglas que debe cumplir una corrección de candidatura, en el orden en que se comprueban. */
@Component
@RequiredArgsConstructor
public class CorregirCandidaturaValidator {

    private final ReglaPlazoCandidaturas plazo;
    private final ReglaCandidatoNoRepresentante noRepresentante;
    private final ReglaMunicipioConCentros municipioConCentros;
    private final ReglaCandidatoUnico candidatoUnico;
    private final ReglaCargoDisponible cargoDisponible;

    public void validar(
            Eleccion eleccion,
            Partido partido,
            Candidatura candidatura,
            CorregirCandidaturaCommand command) {
        plazo.validar(eleccion);
        FlujoRevision.exigirEditable(candidatura.estado());
        FlujoRevision.exigirVersion(candidatura.version(), command.version());
        noRepresentante.validar(partido, command.ciudadano());
        municipioConCentros.validar(partido.eleccionId(), command.municipio());
        candidatoUnico.validar(partido.eleccionId(), candidatura.id(), command.ciudadano());
        cargoDisponible.validar(
                partido.id(),
                candidatura.id(),
                command.cargo(),
                command.municipio());
    }
}
