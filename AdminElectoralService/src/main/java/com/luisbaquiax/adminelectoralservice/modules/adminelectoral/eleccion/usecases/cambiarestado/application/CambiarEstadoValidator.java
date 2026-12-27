package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.cambiarestado.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionIncompleteException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.TransitionNotAllowedException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaConsulta;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Reglas propias de las transiciones del administrador. El orden del flujo y las fechas
 * los valida la elección.
 */
@Component
@RequiredArgsConstructor
public class CambiarEstadoValidator {

    private final ICentroRepository centros;
    private final ICandidaturaConsulta candidaturas;

    /** Publicar corresponde a {@code voting}, al publicar los resultados definitivos. */
    public void validarDestino(EstadoEleccion destino) {
        if (destino == EstadoEleccion.PUBLICADA)
            throw new TransitionNotAllowedException(
                    "La elección pasa a PUBLICADA al publicar los resultados definitivos.");
    }

    /** Para programar deben existir centros, mesas y candidaturas aprobadas. */
    public void validarCompleta(long eleccionId) {
        List<String> faltantes = new ArrayList<>();
        if (!candidaturas.hayPresidencialAprobada(eleccionId))
            faltantes.add("una candidatura presidencial aprobada");
        Set<String> sinAlcaldia = new TreeSet<>(centros.municipiosConCentros(eleccionId));
        if (sinAlcaldia.isEmpty())
            faltantes.add("al menos un centro");
        List<String> sinMesas = centros.codigosSinMesas(eleccionId);
        if (!sinMesas.isEmpty())
            faltantes.add("mesas en los centros " + String.join(", ", sinMesas));
        sinAlcaldia.removeAll(candidaturas.municipiosConAlcaldiaAprobada(eleccionId));
        if (!sinAlcaldia.isEmpty())
            faltantes.add("candidaturas a alcaldía aprobadas en los municipios "
                    + String.join(", ", sinAlcaldia));
        if (!faltantes.isEmpty())
            throw new ElectionIncompleteException(String.join("; ", faltantes));
    }
}
