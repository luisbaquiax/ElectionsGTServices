package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.infrastructure.persistence.adapters;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionCodeTakenException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionInProgressException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.persistence.Paginacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.persistence.Restricciones;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.infrastructure.persistence.mappers.EleccionPersistenceMapper;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.infrastructure.persistence.repositories.EleccionJpaRepository;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
class EleccionPersistenceAdapter implements IEleccionRepository {

    private static final Sort RECIENTES_PRIMERO = Sort.by("id").descending();

    private final EleccionJpaRepository repositorio;

    @Override
    public Optional<Eleccion> buscar(String codigo) {
        return repositorio.findByCode(codigo).map(EleccionPersistenceMapper::aDominio);
    }

    @Override
    public Optional<Eleccion> buscarPorId(long id) {
        return repositorio.findById(id).map(EleccionPersistenceMapper::aDominio);
    }

    @Override
    public Optional<Eleccion> bloquear(String codigo) {
        return repositorio.bloquear(codigo).map(EleccionPersistenceMapper::aDominio);
    }

    @Override
    public Optional<Eleccion> bloquearPorId(long id) {
        return repositorio.bloquearPorId(id).map(EleccionPersistenceMapper::aDominio);
    }

    @Override
    public Optional<Eleccion> bloquearCompartida(String codigo) {
        return repositorio.bloquearCompartida(codigo).map(EleccionPersistenceMapper::aDominio);
    }

    @Override
    public Optional<Eleccion> bloquearCompartidaPorId(long id) {
        return repositorio.bloquearCompartidaPorId(id).map(EleccionPersistenceMapper::aDominio);
    }

    @Override
    public boolean existeSinPublicar() {
        return repositorio.existsByStatusNot(EstadoEleccion.PUBLICADA);
    }

    @Override
    public Pagina<Eleccion> listar(SolicitudPagina solicitud) {
        return Paginacion.convertir(repositorio
                .findAll(Paginacion.pedir(solicitud, RECIENTES_PRIMERO))
                .map(EleccionPersistenceMapper::aDominio));
    }

    @Override
    public Eleccion guardar(Eleccion eleccion) {
        try {
            return EleccionPersistenceMapper.aDominio(
                    repositorio.saveAndFlush(EleccionPersistenceMapper.aEntidad(eleccion)));
        } catch (DataIntegrityViolationException ex) {
            throw switch (Restricciones.incumplida(ex)) {
                case "uq_election_code" -> new ElectionCodeTakenException();
                case "ux_election_single_open" -> new ElectionInProgressException();
                default -> ex;
            };
        }
    }
}
