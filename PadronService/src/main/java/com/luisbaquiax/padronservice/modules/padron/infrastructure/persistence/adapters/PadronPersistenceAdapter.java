package com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.adapters;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.FiltroPadron;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.AlreadyRegisteredToVoteException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.Empadronamiento;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.Restricciones;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.entities.EmpadronamientoJpaEntity;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.mappers.EmpadronamientoPersistenceMapper;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.repositories.EmpadronamientoJpaRepository;
import com.luisbaquiax.padronservice.modules.shared.Cui;
import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
class PadronPersistenceAdapter implements IPadronRepository {

    private static final String CIUDADANO_UNICO = "uq_voter_registration";
    private static final Sort POR_REGISTRO = Sort.by("id");

    private final EmpadronamientoJpaRepository repositorio;

    @Override
    public boolean existe(long eleccionId, Cui ciudadano) {
        return repositorio.existsByElectionIdAndCitizenCui(eleccionId, ciudadano.valor());
    }

    @Override
    public Optional<Empadronamiento> buscar(long eleccionId, Cui ciudadano) {
        return repositorio.findByElectionIdAndCitizenCui(eleccionId, ciudadano.valor())
                .map(EmpadronamientoPersistenceMapper::aDominio);
    }

    @Override
    public Pagina<Empadronamiento> listar(
            long eleccionId,
            FiltroPadron filtro,
            SolicitudPagina solicitud) {

        Page<EmpadronamientoJpaEntity> resultado = repositorio.listar(
                eleccionId,
                filtro.departamento(),
                filtro.municipio(),
                filtro.centro(),
                filtro.mesa(),
                PageRequest.of(solicitud.pagina(), solicitud.tamano(), POR_REGISTRO));
        return new Pagina<>(
                resultado.map(EmpadronamientoPersistenceMapper::aDominio).getContent(),
                solicitud.pagina(),
                solicitud.tamano(),
                resultado.getTotalElements());
    }

    @Override
    public Empadronamiento guardar(Empadronamiento empadronamiento) {
        try {
            return EmpadronamientoPersistenceMapper.aDominio(repositorio.saveAndFlush(
                    EmpadronamientoPersistenceMapper.aEntidad(empadronamiento)));
        } catch (DataIntegrityViolationException ex) {
            if (CIUDADANO_UNICO.equals(Restricciones.incumplida(ex)))
                throw new AlreadyRegisteredToVoteException();
            throw ex;
        }
    }
}
