package com.luisbaquiax.votingservice.modules.voting.infrastructure.persistence.adapters;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.models.CandidaturaReferencia;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
class CandidaturaPersistenceAdapter implements ICandidaturaRepository {

    private static final int TAMANO_LOTE = 500;
    private static final String CONSULTA = """
            select candidacy_id as id, position as cargo, municipality_code as municipio,
                   candidate_name as nombre, party_name as partido, party_acronym as siglas,
                   photo_file_id as fotografia_id
            from voting.candidacy_ref
            where election_id = :eleccion
            """;

    private final JdbcClient jdbc;
    private final JdbcTemplate lotes;

    @Override
    public List<CandidaturaReferencia> listarPapeleta(long eleccionId, String municipio) {
        return jdbc.sql(CONSULTA + """
                  and (position = 'PRESIDENCIA' or municipality_code = :municipio)
                order by position desc, candidacy_id
                """)
                .param("eleccion", eleccionId)
                .param("municipio", municipio)
                .query(CandidaturaReferencia.class)
                .list();
    }

    @Override
    public List<CandidaturaReferencia> listarAprobadas(long eleccionId) {
        return jdbc.sql(CONSULTA + " order by candidacy_id")
                .param("eleccion", eleccionId)
                .query(CandidaturaReferencia.class)
                .list();
    }

    @Override
    public void registrar(long eleccionId, List<CandidaturaReferencia> candidaturas) {
        lotes.batchUpdate("""
                insert into voting.candidacy_ref
                    (candidacy_id, election_id, position, municipality_code, candidate_name,
                     party_name, party_acronym, photo_file_id)
                values (?, ?, ?, ?, ?, ?, ?, ?)
                on conflict (candidacy_id) do nothing
                """, candidaturas, TAMANO_LOTE, (sentencia, candidatura) -> {
                    sentencia.setLong(1, candidatura.id());
                    sentencia.setLong(2, eleccionId);
                    sentencia.setString(3, candidatura.cargo().name());
                    sentencia.setString(4, candidatura.municipio());
                    sentencia.setString(5, candidatura.nombre());
                    sentencia.setString(6, candidatura.partido());
                    sentencia.setString(7, candidatura.siglas());
                    sentencia.setLong(8, candidatura.fotografiaId());
                });
    }
}
