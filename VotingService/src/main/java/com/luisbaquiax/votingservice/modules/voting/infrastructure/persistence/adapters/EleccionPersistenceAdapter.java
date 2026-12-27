package com.luisbaquiax.votingservice.modules.voting.infrastructure.persistence.adapters;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.IEleccionRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoEleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
class EleccionPersistenceAdapter implements IEleccionRepository {

    private static final String POR_CODIGO = """
            select election_id, code, name, status, voting_start, voting_end
            from voting.election_ref
            where code = :clave
            """;
    private static final String POR_ID = """
            select election_id, code, name, status, voting_start, voting_end
            from voting.election_ref
            where election_id = :clave
            """;

    private final JdbcClient jdbc;

    @Override
    public Optional<EleccionReferencia> buscar(String codigo) {
        return consultar(POR_CODIGO, codigo);
    }

    @Override
    public Optional<EleccionReferencia> bloquearCompartida(String codigo) {
        return consultar(POR_CODIGO + " for share", codigo);
    }

    @Override
    public Optional<EleccionReferencia> bloquear(long id) {
        return consultar(POR_ID + " for update", id);
    }

    @Override
    public void registrar(EleccionReferencia eleccion) {
        jdbc.sql("""
                insert into voting.election_ref
                    (election_id, code, name, status, voting_start, voting_end)
                values (:id, :codigo, :nombre, :estado, :inicio, :cierre)
                on conflict (election_id) do nothing
                """)
                .param("id", eleccion.id())
                .param("codigo", eleccion.codigo())
                .param("nombre", eleccion.nombre())
                .param("estado", eleccion.estado().name())
                .param("inicio", eleccion.inicioJornada().atOffset(ZoneOffset.UTC))
                .param("cierre", eleccion.cierreJornada().atOffset(ZoneOffset.UTC))
                .update();
    }

    @Override
    public void actualizarEstado(EleccionReferencia eleccion) {
        jdbc.sql("""
                update voting.election_ref set status = :estado, updated_at = now()
                where election_id = :id
                """)
                .param("estado", eleccion.estado().name())
                .param("id", eleccion.id())
                .update();
    }

    private Optional<EleccionReferencia> consultar(String sql, Object clave) {
        return jdbc.sql(sql)
                .param("clave", clave)
                .query((fila, numero) -> new EleccionReferencia(
                        fila.getLong("election_id"),
                        fila.getString("code"),
                        fila.getString("name"),
                        EstadoEleccion.valueOf(fila.getString("status")),
                        aInstante(fila, "voting_start"),
                        aInstante(fila, "voting_end")))
                .optional();
    }

    private static Instant aInstante(ResultSet fila, String columna) throws SQLException {
        return fila.getObject(columna, OffsetDateTime.class).toInstant();
    }
}
