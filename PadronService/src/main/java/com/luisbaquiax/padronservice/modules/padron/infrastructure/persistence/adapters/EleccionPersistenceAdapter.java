package com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.adapters;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.IEleccionRepository;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EleccionReferencia;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.mappers.EleccionPersistenceMapper;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.repositories.EleccionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
class EleccionPersistenceAdapter implements IEleccionRepository {

    private final EleccionJpaRepository repositorio;

    @Override
    public Optional<EleccionReferencia> buscar(String codigo) {
        return repositorio.findByCode(codigo).map(EleccionPersistenceMapper::aDominio);
    }

    @Override
    public void guardar(EleccionReferencia eleccion) {
        repositorio.save(EleccionPersistenceMapper.aEntidad(eleccion));
    }
}
