package com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.application;

import com.luisbaquiax.votingservice.modules.shared.Cui;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Cargo;

import java.util.List;

/** Voto sin validar: las reglas se aplican después de comprobar si el ciudadano ya votó. */
public record EmitirVotoCommand(String eleccion, Cui ciudadano, List<Opcion> opciones) {

    public record Opcion(Cargo cargo, Long candidaturaId, boolean votoEnBlanco) {

        @Override
        public String toString() {
            return "Opcion[oculta]";
        }
    }

    /** Este objeto reúne ciudadano y selecciones: nunca debe imprimirse. */
    @Override
    public String toString() {
        return "EmitirVotoCommand[oculto]";
    }
}
