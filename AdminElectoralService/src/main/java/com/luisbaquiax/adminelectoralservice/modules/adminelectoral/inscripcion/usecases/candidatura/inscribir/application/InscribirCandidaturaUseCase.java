package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.inscribir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.validators.ValidadorCiudadano;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaMunicipioSegunCargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivosSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.CiudadanoResumen;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Inscribe una candidatura del partido que representa el solicitante. Valida y consulta
 * RENAP antes de subir los archivos; la escritura ocurre en
 * {@link InscribirCandidaturaTransaccion}, que vuelve a validar.
 */
@Service
@RequiredArgsConstructor
public class InscribirCandidaturaUseCase {

    private final IEleccionRepository elecciones;
    private final ReglaMunicipioSegunCargo municipioSegunCargo;
    private final InscribirCandidaturaValidator validator;
    private final ValidadorCiudadano validadorCiudadano;
    private final ArchivosSolicitud archivos;
    private final InscribirCandidaturaTransaccion transaccion;

    /** Sin @Transactional a propósito: RENAP y MinIO retendrían una conexión (ADR 0004). */
    public InscribirCandidaturaResult ejecutar(InscribirCandidaturaCommand command) {
        municipioSegunCargo.validar(command.cargo(), command.municipio());
        Eleccion eleccion = elecciones.buscar(command.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        validator.validar(eleccion, command);
        CiudadanoResumen candidato = validadorCiudadano.validar(
                command.ciudadano(),
                eleccion.calendario().inicioJornada());
        return archivos.subirYEjecutar(
                command.fotografia(),
                command.documento(),
                command.solicitante().usuarioId(),
                (fotografiaId, documentoId) -> transaccion.registrar(
                        command, candidato, fotografiaId, documentoId));
    }
}
