package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.modificar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Territorio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Modifica un centro de una elección en CONFIGURACION. */
@Service
@RequiredArgsConstructor
public class ModificarCentroUseCase {

    private final ModificarCentroValidator validator;
    private final ModificarCentroTransaccion transaccion;

    /** Sin @Transactional a propósito: validar el municipio consulta RENAP (ADR 0004). */
    public ModificarCentroResult ejecutar(ModificarCentroCommand command) {
        Territorio territorio = validator.validarMunicipio(command);
        return transaccion.registrar(command, territorio);
    }
}
