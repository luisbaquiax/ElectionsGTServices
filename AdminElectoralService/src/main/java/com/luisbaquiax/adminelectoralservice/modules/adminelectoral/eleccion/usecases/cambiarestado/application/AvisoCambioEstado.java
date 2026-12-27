package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.cambiarestado.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.EleccionAbierta;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.EleccionCerrada;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.EleccionProgramada;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Territorio;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Calendario;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaConsulta;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.readmodel.CandidaturaInscrita;
import com.luisbaquiax.electionsgt.eventos.mensajeria.publicacion.RegistroOutbox;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Deja en el outbox el evento de cada transición. Requiere la transacción que cambia el estado:
 * se confirman ambos o ninguno.
 */
@Component
@RequiredArgsConstructor
class AvisoCambioEstado {

    private final RegistroOutbox outbox;
    private final ICentroRepository centros;
    private final ICandidaturaConsulta candidaturas;

    void registrar(Eleccion eleccion, Instant ahora) {
        long id = eleccion.id();
        switch (eleccion.estado()) {
            case PROGRAMADA -> outbox.registrar(
                    EleccionProgramada.TIPO, id, ahora, programada(eleccion));
            case ABIERTA -> outbox.registrar(
                    EleccionAbierta.TIPO, id, ahora, new EleccionAbierta(id, ahora));
            case CERRADA -> outbox.registrar(
                    EleccionCerrada.TIPO, id, ahora, new EleccionCerrada(id, ahora));
            case CONFIGURACION, PUBLICADA -> {
                // Nadie espera un aviso de estos estados.
            }
        }
    }

    /** Solo lee datos propios: RENAP no se consulta dentro de la transacción. */
    private EleccionProgramada programada(Eleccion eleccion) {
        Calendario calendario = eleccion.calendario();
        return new EleccionProgramada(
                eleccion.id(),
                eleccion.codigo(),
                eleccion.nombre(),
                calendario.limiteEmpadronamiento(),
                calendario.inicioJornada(),
                calendario.cierreJornada(),
                candidaturas.listarAprobadas(eleccion.id()).stream()
                        .map(AvisoCambioEstado::candidatura)
                        .toList(),
                centros.territorios(eleccion.id()).stream()
                        .map(AvisoCambioEstado::municipio)
                        .toList());
    }

    private static EleccionProgramada.CandidaturaAprobada candidatura(CandidaturaInscrita datos) {
        return new EleccionProgramada.CandidaturaAprobada(
                datos.id(),
                datos.cargo(),
                datos.municipio(),
                datos.nombre(),
                datos.partido(),
                datos.siglas(),
                datos.fotografiaId());
    }

    private static EleccionProgramada.Municipio municipio(Territorio territorio) {
        return new EleccionProgramada.Municipio(
                territorio.municipio(),
                territorio.nombreMunicipio(),
                territorio.departamento(),
                territorio.nombreDepartamento());
    }
}
