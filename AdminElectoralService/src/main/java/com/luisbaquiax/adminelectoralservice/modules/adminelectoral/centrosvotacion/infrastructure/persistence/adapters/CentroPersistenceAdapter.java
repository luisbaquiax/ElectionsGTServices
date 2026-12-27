package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.adapters;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Territorio;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions.CenterCodeTakenException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.readmodel.CentroConOcupacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.mappers.CentroPersistenceMapper;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.repositories.CentroJpaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.persistence.Paginacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.persistence.Restricciones;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
@RequiredArgsConstructor
class CentroPersistenceAdapter implements ICentroRepository {

    private final CentroJpaRepository repositorio;

    @Override
    public Optional<Centro> buscar(long eleccionId, String codigo) {
        return repositorio.findByElectionIdAndCode(eleccionId, codigo)
                .map(CentroPersistenceMapper::aDominio);
    }

    @Override
    public Optional<CentroConOcupacion> buscarConOcupacion(long eleccionId, String codigo) {
        return repositorio.buscarConOcupacion(eleccionId, codigo)
                .map(CentroPersistenceMapper::aDominio);
    }

    @Override
    public Pagina<CentroConOcupacion> listar(long eleccionId, SolicitudPagina solicitud) {
        return Paginacion.convertir(repositorio
                .listarConOcupacion(eleccionId, Paginacion.pedir(solicitud, Sort.by("code")))
                .map(CentroPersistenceMapper::aDominio));
    }

    @Override
    public Optional<Centro> buscarPorId(long id) {
        return repositorio.findById(id).map(CentroPersistenceMapper::aDominio);
    }

    @Override
    public boolean hayOtroEnMunicipio(Centro centro) {
        return repositorio.existsByElectionIdAndMunicipalityCodeAndIdNot(
                centro.eleccionId(),
                centro.municipio(),
                centro.id());
    }

    @Override
    public Set<String> municipiosConCentros(long eleccionId) {
        return repositorio.municipios(eleccionId);
    }

    @Override
    public List<Territorio> territorios(long eleccionId) {
        return repositorio.territorios(eleccionId);
    }

    @Override
    public List<String> codigosSinMesas(long eleccionId) {
        return repositorio.codigosSinMesas(eleccionId);
    }

    @Override
    public Centro guardar(Centro centro) {
        try {
            return CentroPersistenceMapper.aDominio(
                    repositorio.saveAndFlush(CentroPersistenceMapper.aEntidad(centro)));
        } catch (DataIntegrityViolationException ex) {
            if (Restricciones.incumplida(ex).equals("uq_polling_center_code"))
                throw new CenterCodeTakenException();
            throw ex;
        }
    }

    @Override
    public void eliminar(long id) {
        repositorio.deleteById(id);
    }
}
