package com.luisbaquiax.adminelectoralservice.modules.renap.usecases.listardepartamentos.application;

import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.ITerritorioLookup;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/** Catálogo de RENAP, guardado en caché por su adaptador. */
@Service
@RequiredArgsConstructor
public class ListarDepartamentosUseCase {

    private final ITerritorioLookup territorios;

    // Sin @Transactional a propósito: solo consulta RENAP y no toca la base (ADR 0004).
    public List<ListarDepartamentosResult> ejecutar() {
        return territorios.listarDepartamentos().stream()
                .map(ListarDepartamentosResult::desde)
                .toList();
    }
}
