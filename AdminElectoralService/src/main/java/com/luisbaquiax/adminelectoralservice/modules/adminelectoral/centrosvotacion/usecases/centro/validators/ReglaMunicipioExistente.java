package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.validators;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Territorio;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.DepartamentoResumen;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.MunicipioResumen;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions.InvalidMunicipalityException;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.ITerritorioLookup;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * El municipio existe en RENAP y pertenece al departamento.
 * Llama a RENAP: se usa fuera de transacción.
 */
@Component
@RequiredArgsConstructor
public class ReglaMunicipioExistente {

    private final ITerritorioLookup territorios;

    /** @return el municipio y su departamento, con los nombres del catálogo */
    public Territorio validar(String departamento, String municipio) {
        MunicipioResumen encontrado = territorios.buscarMunicipio(municipio)
                .filter(candidato -> candidato.codigoDepartamento().equals(departamento))
                .orElseThrow(InvalidMunicipalityException::new);
        DepartamentoResumen suDepartamento = territorios.listarDepartamentos().stream()
                .filter(candidato -> candidato.codigo().equals(departamento))
                .findFirst()
                .orElseThrow(InvalidMunicipalityException::new);
        return new Territorio(
                departamento,
                suDepartamento.nombre(),
                municipio,
                encontrado.nombre());
    }
}
