package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.inscribir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaCandidatoNoRepresentante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaCandidatoUnico;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaCargoDisponible;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaMunicipioConCentros;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaPartidoPostulante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaPlazoCandidaturas;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Reglas que debe cumplir una candidatura nueva, en el orden en que se comprueban. */
@Component
@RequiredArgsConstructor
public class InscribirCandidaturaValidator {

    private final ReglaPlazoCandidaturas plazo;
    private final ReglaPartidoPostulante partidoPostulante;
    private final ReglaCandidatoNoRepresentante noRepresentante;
    private final ReglaMunicipioConCentros municipioConCentros;
    private final ReglaCandidatoUnico candidatoUnico;
    private final ReglaCargoDisponible cargoDisponible;

    /** @return el partido aprobado que postula la candidatura */
    public Partido validar(Eleccion eleccion, InscribirCandidaturaCommand command) {
        plazo.validar(eleccion);
        Partido partido = partidoPostulante.validar(eleccion.id(), command.solicitante().cui());
        noRepresentante.validar(partido, command.ciudadano());
        municipioConCentros.validar(partido.eleccionId(), command.municipio());
        candidatoUnico.validar(partido.eleccionId(), null, command.ciudadano());
        cargoDisponible.validar(partido.id(), null, command.cargo(), command.municipio());
        return partido;
    }
}
