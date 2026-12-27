package com.luisbaquiax.votingservice.modules.voting.domain.models;

import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.CandidacyNotOnBallotException;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.IncompleteBallotException;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Papeleta emitida. No lleva ciudadano, mesa ni fecha: nada la relaciona con quien votó. */
public record Papeleta(UUID id, long eleccionId, String municipio, List<Seleccion> selecciones) {

    public static Papeleta emitir(
            long eleccionId,
            String municipio,
            List<Seleccion> selecciones,
            Collection<CandidaturaReferencia> disponibles) {

        exigirCompleta(selecciones);
        for (Seleccion seleccion : selecciones)
            if (!seleccion.enBlanco() && !incluye(disponibles, seleccion))
                throw new CandidacyNotOnBallotException();
        // Aleatorio, no secuencial: un id ordenado en el tiempo delataría el orden de los votos.
        return new Papeleta(
                UUID.randomUUID(),
                eleccionId,
                municipio,
                List.copyOf(selecciones));
    }

    private static void exigirCompleta(List<Seleccion> selecciones) {
        Set<Cargo> pendientes = EnumSet.allOf(Cargo.class);
        boolean sinRepetir = selecciones.stream()
                .allMatch(seleccion -> pendientes.remove(seleccion.cargo()));
        if (!sinRepetir || !pendientes.isEmpty())
            throw new IncompleteBallotException();
    }

    private static boolean incluye(
            Collection<CandidaturaReferencia> disponibles,
            Seleccion seleccion) {

        return disponibles.stream().anyMatch(candidatura ->
                candidatura.id() == seleccion.candidaturaId()
                        && candidatura.cargo() == seleccion.cargo());
    }

    /** Oculta el contenido para que no llegue a los logs. */
    @Override
    public String toString() {
        return "Papeleta[oculta]";
    }
}
