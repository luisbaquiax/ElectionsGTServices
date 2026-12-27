package com.luisbaquiax.adminelectoralservice.modules.renap.application.api;

import java.util.List;
import java.util.Optional;

/**
 * Catálogos territoriales del registro externo, conservados en memoria por un tiempo.
 *
 * <p>Las operaciones lanzan {@code ExternalServiceException} si el registro falla,
 * {@code ExternalServiceTimeoutException} si no responde a tiempo y
 * {@code ValidationException} si el código no tiene el formato esperado.
 */
public interface ITerritorioLookup {

    List<DepartamentoResumen> listarDepartamentos();

    /** Lanza {@code NotFoundException} si el departamento no existe. */
    List<MunicipioResumen> listarMunicipios(String codigoDepartamento);

    /** Vacío significa que el municipio no existe en el catálogo. */
    Optional<MunicipioResumen> buscarMunicipio(String codigoMunicipio);
}
