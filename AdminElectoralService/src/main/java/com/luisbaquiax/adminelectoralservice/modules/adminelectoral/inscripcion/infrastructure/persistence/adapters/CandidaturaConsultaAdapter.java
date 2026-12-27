package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.adapters;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.readmodel.CandidaturaInscrita;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaConsulta;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
@RequiredArgsConstructor
class CandidaturaConsultaAdapter implements ICandidaturaConsulta {

    private final JdbcClient jdbc;

    @Override
    public boolean hayPresidencialAprobada(long eleccionId) {
        return jdbc.sql("""
                        select exists (
                            select 1 from adminelectoral.candidacy
                            where election_id = :eleccion
                              and position = 'PRESIDENCIA' and status = 'APROBADO')
                        """)
                .param("eleccion", eleccionId)
                .query(Boolean.class)
                .single();
    }

    @Override
    public Set<String> municipiosConAlcaldiaAprobada(long eleccionId) {
        return jdbc.sql("""
                        select distinct municipality_code from adminelectoral.candidacy
                        where election_id = :eleccion
                          and position = 'ALCALDIA' and status = 'APROBADO'
                        """)
                .param("eleccion", eleccionId)
                .query(String.class)
                .set();
    }

    @Override
    public boolean hayAlcaldiaActiva(long eleccionId, String municipio) {
        return jdbc.sql("""
                        select exists (
                            select 1 from adminelectoral.candidacy
                            where election_id = :eleccion and municipality_code = :municipio
                              and position = 'ALCALDIA' and status <> 'RECHAZADO')
                        """)
                .param("eleccion", eleccionId)
                .param("municipio", municipio)
                .query(Boolean.class)
                .single();
    }

    @Override
    public List<CandidaturaInscrita> listarAprobadas(long eleccionId) {
        return jdbc.sql("""
                        select c.id, c.position as cargo, c.municipality_code as municipio,
                               c.candidate_name as nombre, p.name as partido,
                               p.acronym as siglas, c.photo_file_id as fotografia_id
                        from adminelectoral.candidacy c
                        join adminelectoral.party p on p.id = c.party_id
                        where c.election_id = :eleccion and c.status = 'APROBADO'
                        order by c.id
                        """)
                .param("eleccion", eleccionId)
                .query(CandidaturaInscrita.class)
                .list();
    }
}
