package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.adapters;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions.TableCodeTakenException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.mappers.MesaPersistenceMapper;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.repositories.MesaJpaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.persistence.Paginacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.persistence.Restricciones;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
class MesaPersistenceAdapter implements IMesaRepository {

    private final MesaJpaRepository repositorio;

    @Override
    public Optional<Mesa> buscar(long centroId, String codigo) {
        return repositorio.findByCenterIdAndCode(centroId, codigo)
                .map(MesaPersistenceMapper::aDominio);
    }

    @Override
    public Pagina<Mesa> listar(long centroId, SolicitudPagina solicitud) {
        return Paginacion.convertir(repositorio
                .findByCenterId(centroId, Paginacion.pedir(solicitud, Sort.by("code")))
                .map(MesaPersistenceMapper::aDominio));
    }

    @Override
    public Optional<Long> buscarConMasLugares(long eleccionId, String municipio) {
        return repositorio.buscarConMasLugares(eleccionId, municipio);
    }

    @Override
    public Optional<Mesa> buscarPorId(long id) {
        return repositorio.findById(id).map(MesaPersistenceMapper::aDominio);
    }

    @Override
    public Optional<Mesa> bloquear(long id) {
        return repositorio.bloquear(id).map(MesaPersistenceMapper::aDominio);
    }

    @Override
    public Mesa guardar(Mesa mesa) {
        try {
            return MesaPersistenceMapper.aDominio(
                    repositorio.saveAndFlush(MesaPersistenceMapper.aEntidad(mesa)));
        } catch (DataIntegrityViolationException ex) {
            if (Restricciones.incumplida(ex).equals("uq_polling_table_code"))
                throw new TableCodeTakenException();
            throw ex;
        }
    }

    @Override
    public void eliminar(long id) {
        repositorio.deleteById(id);
    }
}
