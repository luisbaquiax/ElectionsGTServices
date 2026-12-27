package com.luisbaquiax.votingservice.modules.voting.infrastructure.persistence.adapters;

import com.luisbaquiax.votingservice.modules.shared.Cui;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IPadronRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EmpadronadosMunicipio;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Votante;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
class PadronPersistenceAdapter implements IPadronRepository {

    private final JdbcClient jdbc;

    @Override
    public Optional<Votante> buscar(long eleccionId, Cui ciudadano) {
        return jdbc.sql("""
                select municipality_code, table_id
                from voting.voter_ref
                where election_id = :eleccion and citizen_cui = :cui
                """)
                .param("eleccion", eleccionId)
                .param("cui", ciudadano.valor())
                .query((fila, numero) -> new Votante(
                        ciudadano,
                        fila.getString("municipality_code"),
                        fila.getLong("table_id")))
                .optional();
    }

    @Override
    public List<EmpadronadosMunicipio> contarPorMunicipio(long eleccionId) {
        return jdbc.sql("""
                select m.department_code as departamento, m.municipality_code as municipio,
                       count(v.citizen_cui) as empadronados
                from voting.municipality_ref m
                left join voting.voter_ref v
                    on v.election_id = m.election_id
                    and v.municipality_code = m.municipality_code
                where m.election_id = :eleccion
                group by m.department_code, m.municipality_code
                order by m.municipality_code
                """)
                .param("eleccion", eleccionId)
                .query(EmpadronadosMunicipio.class)
                .list();
    }

    @Override
    public void registrar(long eleccionId, Votante votante) {
        jdbc.sql("""
                insert into voting.voter_ref
                    (election_id, citizen_cui, table_id, municipality_code)
                values (:eleccion, :cui, :mesa, :municipio)
                on conflict (election_id, citizen_cui) do nothing
                """)
                .param("eleccion", eleccionId)
                .param("cui", votante.ciudadano().valor())
                .param("mesa", votante.mesaId())
                .param("municipio", votante.municipio())
                .update();
    }
}
