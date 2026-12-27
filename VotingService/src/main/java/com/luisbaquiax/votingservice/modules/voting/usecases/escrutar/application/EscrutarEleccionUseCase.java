package com.luisbaquiax.votingservice.modules.voting.usecases.escrutar.application;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IEleccionRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IPadronRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IPapeletaRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IResultadoRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.votingservice.modules.voting.domain.models.CandidaturaReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Cargo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Conteo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EmpadronadosMunicipio;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Nivel;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.VotosMunicipio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Cierra la copia local y consolida los votos por cargo, candidatura y ámbito. */
@Service
@RequiredArgsConstructor
public class EscrutarEleccionUseCase {

    private final IEleccionRepository elecciones;
    private final IPadronRepository padron;
    private final ICandidaturaRepository candidaturas;
    private final IPapeletaRepository papeletas;
    private final IResultadoRepository resultados;
    private final Clock reloj;

    /**
     * MANDATORY: corre en la transacción del consumidor, junto con {@code processed_event}. El
     * bloqueo espera a los votos en curso, así que todos se cuentan. Si algo falla no se guarda
     * nada y el evento se reintenta; el cierre en AdminElectoralService no se revierte.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void ejecutar(EscrutarEleccionCommand command) {
        long eleccionId = command.eleccionId();
        EleccionReferencia eleccion = elecciones.bloquear(eleccionId)
                .orElseThrow(ElectionNotFoundException::new);
        if (eleccion.estaCerrada())
            return;
        elecciones.actualizarEstado(eleccion.cerrar());

        Map<String, String> departamentos = padron.contarPorMunicipio(eleccionId).stream()
                .collect(Collectors.toMap(
                        EmpadronadosMunicipio::municipio,
                        EmpadronadosMunicipio::departamento));

        // La clave es el conteo con cero votos.
        Map<Conteo, Long> votos = new LinkedHashMap<>();
        incluirEnCero(votos, departamentos, candidaturas.listarAprobadas(eleccionId));
        for (VotosMunicipio fila : papeletas.contarSelecciones(eleccionId))
            sumar(votos, departamentos.get(fila.municipio()), fila);

        resultados.guardarEscrutinio(
                Publicacion.escrutada(eleccionId, reloj.instant()),
                votos.entrySet().stream()
                        .map(entrada -> conVotos(entrada.getKey(), entrada.getValue()))
                        .toList());
    }

    /** Las candidaturas y los blancos sin votos también aparecen en los resultados. */
    private static void incluirEnCero(
            Map<Conteo, Long> votos,
            Map<String, String> departamentos,
            List<CandidaturaReferencia> aprobadas) {

        departamentos.forEach((municipio, departamento) -> {
            for (Cargo cargo : Cargo.values())
                sumar(votos, departamento, new VotosMunicipio(cargo, municipio, null, 0));
            for (CandidaturaReferencia candidatura : aprobadas)
                if (candidatura.cargo() == Cargo.PRESIDENCIA
                        || municipio.equals(candidatura.municipio()))
                    sumar(votos, departamento, new VotosMunicipio(
                            candidatura.cargo(), municipio, candidatura.id(), 0));
        });
    }

    /** La alcaldía solo se cuenta en su municipio; la presidencia, en los tres niveles. */
    private static void sumar(
            Map<Conteo, Long> votos,
            String departamento,
            VotosMunicipio fila) {

        votos.merge(
                enCero(fila, Nivel.MUNICIPAL, departamento, fila.municipio()),
                fila.votos(),
                Long::sum);
        if (fila.cargo() == Cargo.ALCALDIA)
            return;
        votos.merge(
                enCero(fila, Nivel.DEPARTAMENTAL, departamento, null),
                fila.votos(),
                Long::sum);
        votos.merge(enCero(fila, Nivel.NACIONAL, null, null), fila.votos(), Long::sum);
    }

    private static Conteo enCero(
            VotosMunicipio fila,
            Nivel nivel,
            String departamento,
            String municipio) {

        return new Conteo(
                fila.cargo(),
                nivel,
                departamento,
                municipio,
                fila.candidaturaId(),
                0);
    }

    private static Conteo conVotos(Conteo conteo, long votos) {
        return new Conteo(
                conteo.cargo(),
                conteo.nivel(),
                conteo.departamento(),
                conteo.municipio(),
                conteo.candidaturaId(),
                votos);
    }
}
