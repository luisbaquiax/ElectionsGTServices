package com.luisbaquiax.votingservice.modules.voting.infrastructure.persistence.adapters;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.IPapeletaRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Papeleta;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Seleccion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.VotosMunicipio;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
class PapeletaPersistenceAdapter implements IPapeletaRepository {

    private final JdbcClient jdbc;

    @Override
    public void guardar(Papeleta papeleta) {
        jdbc.sql("""
                insert into voting.ballot (id, election_id, municipality_code)
                values (:id, :eleccion, :municipio)
                """)
                .param("id", papeleta.id())
                .param("eleccion", papeleta.eleccionId())
                .param("municipio", papeleta.municipio())
                .update();
        for (Seleccion seleccion : papeleta.selecciones())
            jdbc.sql("""
                    insert into voting.ballot_selection
                        (ballot_id, position, candidacy_id, is_blank)
                    values (:papeleta, :cargo, cast(:candidatura as bigint), :blanco)
                    """)
                    .param("papeleta", papeleta.id())
                    .param("cargo", seleccion.cargo().name())
                    .param("candidatura", seleccion.candidaturaId())
                    .param("blanco", seleccion.enBlanco())
                    .update();
    }

    @Override
    public Map<String, Long> contarPorMunicipio(long eleccionId) {
        Map<String, Long> votos = new HashMap<>();
        jdbc.sql("""
                select municipality_code, count(*) as papeletas
                from voting.ballot
                where election_id = :eleccion
                group by municipality_code
                """)
                .param("eleccion", eleccionId)
                .query(fila -> {
                    votos.put(fila.getString("municipality_code"), fila.getLong("papeletas"));
                });
        return votos;
    }

    @Override
    public List<VotosMunicipio> contarSelecciones(long eleccionId) {
        return jdbc.sql("""
                select s.position as cargo, b.municipality_code as municipio,
                       s.candidacy_id as candidatura_id, count(*) as votos
                from voting.ballot b
                join voting.ballot_selection s on s.ballot_id = b.id
                where b.election_id = :eleccion
                group by s.position, b.municipality_code, s.candidacy_id
                """)
                .param("eleccion", eleccionId)
                .query(VotosMunicipio.class)
                .list();
    }
}
