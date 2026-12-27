package com.luisbaquiax.adminelectoralservice.modules.files.infrastructure.persistence.adapters;

import com.luisbaquiax.adminelectoralservice.modules.files.application.port.out.IArchivoRepository;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.models.Archivo;
import com.luisbaquiax.adminelectoralservice.modules.files.infrastructure.persistence.entities.ArchivoJpaEntity;
import com.luisbaquiax.adminelectoralservice.modules.files.infrastructure.persistence.mappers.ArchivoPersistenceMapper;
import com.luisbaquiax.adminelectoralservice.modules.files.infrastructure.persistence.repositories.ArchivoJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
class ArchivoPersistenceAdapter implements IArchivoRepository {

    private final ArchivoJpaRepository repositorio;

    @Override
    public Archivo guardar(Archivo archivo) {
        ArchivoJpaEntity guardado =
                repositorio.saveAndFlush(ArchivoPersistenceMapper.aEntidad(archivo));
        return ArchivoPersistenceMapper.aDominio(guardado);
    }

    @Override
    public Optional<Archivo> buscarPorId(long id) {
        return repositorio.findById(id).map(ArchivoPersistenceMapper::aDominio);
    }

    @Override
    public void eliminar(long id) {
        repositorio.deleteById(id);
    }
}
