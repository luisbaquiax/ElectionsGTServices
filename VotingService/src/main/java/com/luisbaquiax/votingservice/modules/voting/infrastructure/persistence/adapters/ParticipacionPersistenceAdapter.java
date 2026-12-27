package com.luisbaquiax.votingservice.modules.voting.infrastructure.persistence.adapters;

import com.luisbaquiax.votingservice.modules.shared.Cui;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IParticipacionRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Participacion;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.ZoneOffset;

@Repository
@RequiredArgsConstructor
class ParticipacionPersistenceAdapter implements IParticipacionRepository {

    private final JdbcClient jdbc;

    @Override
    public boolean existe(long eleccionId, Cui ciudadano) {
        return jdbc.sql("""
                select exists (
                    select 1 from voting.participation
                    where election_id = :eleccion and citizen_cui = :cui)
                """)
                .param("eleccion", eleccionId)
                .param("cui", ciudadano.valor())
                .query(Boolean.class)
                .single();
    }

    @Override
    public long contar(long eleccionId) {
        return jdbc.sql("select count(*) from voting.participation where election_id = :eleccion")
                .param("eleccion", eleccionId)
                .query(Long.class)
                .single();
    }

    /** Sin error por duplicado, PostgreSQL no escribe el CUI en su log. */
    @Override
    public boolean registrar(Participacion participacion) {
        return jdbc.sql("""
                insert into voting.participation (election_id, citizen_cui, table_id, voted_at)
                values (:eleccion, :cui, :mesa, :fecha)
                on conflict on constraint uq_participation do nothing
                """)
                .param("eleccion", participacion.eleccionId())
                .param("cui", participacion.ciudadano().valor())
                .param("mesa", participacion.mesaId())
                .param("fecha", participacion.votadoEn().atOffset(ZoneOffset.UTC))
                .update() == 1;
    }
}
