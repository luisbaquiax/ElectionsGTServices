package com.luisbaquiax.adminelectoralservice.modules.renap.application.api;

import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;

import java.util.Optional;

/** Consulta de ciudadanos en el registro externo. Cada llamada obtiene datos vigentes. */
public interface ICiudadanoLookup {

    /**
     * Busca a un ciudadano; vacío significa que el registro confirmó que no existe.
     *
     * <p>Lanza {@code ExternalServiceException} si el registro falla y
     * {@code ExternalServiceTimeoutException} si no responde a tiempo.
     */
    Optional<CiudadanoResumen> buscarPorCui(Cui cui);
}
