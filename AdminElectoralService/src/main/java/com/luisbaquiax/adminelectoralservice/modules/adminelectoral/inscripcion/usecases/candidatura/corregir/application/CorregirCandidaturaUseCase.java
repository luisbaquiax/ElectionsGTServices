package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.corregir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.validators.ValidadorCiudadano;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.CandidacyNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PartyNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaMunicipioSegunCargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivosSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.CiudadanoResumen;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Corrige y reenvía una candidatura observada. Valida y consulta RENAP antes de subir
 * los archivos; la escritura ocurre en {@link CorregirCandidaturaTransaccion}, que vuelve
 * a validar.
 */
@Service
@RequiredArgsConstructor
public class CorregirCandidaturaUseCase {

    private final IEleccionRepository elecciones;
    private final IPartidoRepository partidos;
    private final ICandidaturaRepository candidaturas;
    private final ReglaMunicipioSegunCargo municipioSegunCargo;
    private final CorregirCandidaturaValidator validator;
    private final ValidadorCiudadano validadorCiudadano;
    private final ArchivosSolicitud archivos;
    private final CorregirCandidaturaTransaccion transaccion;

    /**
     * Sin @Transactional a propósito: RENAP y MinIO retendrían una conexión (ADR 0004).
     * Los archivos sustituidos se eliminan solo después de confirmar.
     */
    public CorregirCandidaturaResult ejecutar(CorregirCandidaturaCommand command) {
        municipioSegunCargo.validar(command.cargo(), command.municipio());

        Candidatura anterior = candidaturas.buscar(command.candidaturaId())
                .orElseThrow(CandidacyNotFoundException::new);
        // El partido ya está aprobado, que es un estado final: no cambia entre comprobaciones.
        Partido partido = partidos.buscar(anterior.partidoId())
                .orElseThrow(PartyNotFoundException::new);

        command.solicitante().exigirPropia(partido.representante());
        Eleccion eleccion = elecciones.buscarPorId(anterior.eleccionId())
                .orElseThrow(ElectionNotFoundException::new);

        validator.validar(eleccion, partido, anterior, command);

        CiudadanoResumen candidato = validadorCiudadano.validar(
                command.ciudadano(),
                eleccion.calendario().inicioJornada());

        CorregirCandidaturaTransaccion.Correccion correccion = archivos.subirYEjecutar(
                command.fotografia(),
                command.documento(),
                command.solicitante().usuarioId(),
                (fotografiaId, documentoId) -> transaccion.registrar(
                        command, partido, candidato, fotografiaId, documentoId));

        Candidatura corregida = correccion.candidatura();
        archivos.eliminarSiCambio(anterior.fotografiaId(), corregida.fotografiaId());
        archivos.eliminarSiCambio(anterior.documentoId(), corregida.documentoId());

        return correccion.result();
    }
}
