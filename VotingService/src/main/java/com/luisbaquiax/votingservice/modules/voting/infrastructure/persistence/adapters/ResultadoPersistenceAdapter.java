package com.luisbaquiax.votingservice.modules.voting.infrastructure.persistence.adapters;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.FiltroResultados;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IResultadoRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Conteo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Publicacion;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
class ResultadoPersistenceAdapter implements IResultadoRepository {

    private static final String BUSCAR = """
            select election_id, status, tallied_at, preliminary_published_at,
                   definitive_published_at
            from voting.result_publication
            where election_id = :eleccion
            """;
    private static final int TAMANO_LOTE = 500;

    private final JdbcClient jdbc;
    private final JdbcTemplate lotes;

    @Override
    public Optional<Publicacion> buscar(long eleccionId) {
        return consultar(BUSCAR, eleccionId);
    }

    @Override
    public Optional<Publicacion> bloquear(long eleccionId) {
        return consultar(BUSCAR + " for update", eleccionId);
    }

    @Override
    public void guardarEscrutinio(Publicacion publicacion, List<Conteo> conteos) {
        jdbc.sql("""
                insert into voting.result_publication (election_id, status, tallied_at)
                values (:eleccion, :estado, :fecha)
                """)
                .param("eleccion", publicacion.eleccionId())
                .param("estado", publicacion.estado().name())
                .param("fecha", aFecha(publicacion.escrutadaEn()))
                .update();
        lotes.batchUpdate("""
                insert into voting.result_tally
                    (election_id, position, scope_level, department_code, municipality_code,
                     candidacy_id, votes)
                values (?, ?, ?, ?, ?, cast(? as bigint), ?)
                """, conteos, TAMANO_LOTE, (sentencia, conteo) -> {
                    sentencia.setLong(1, publicacion.eleccionId());
                    sentencia.setString(2, conteo.cargo().name());
                    sentencia.setString(3, conteo.nivel().name());
                    sentencia.setString(4, conteo.departamento());
                    sentencia.setString(5, conteo.municipio());
                    sentencia.setObject(6, conteo.candidaturaId());
                    sentencia.setLong(7, conteo.votos());
                });
    }

    @Override
    public void actualizar(Publicacion publicacion) {
        jdbc.sql("""
                update voting.result_publication
                set status = :estado, preliminary_published_at = :preliminar,
                    definitive_published_at = cast(:definitiva as timestamptz)
                where election_id = :eleccion
                """)
                .param("estado", publicacion.estado().name())
                .param("preliminar", aFecha(publicacion.preliminarEn()))
                .param("definitiva", aFecha(publicacion.definitivaEn()))
                .param("eleccion", publicacion.eleccionId())
                .update();
    }

    @Override
    public List<Conteo> listar(long eleccionId, FiltroResultados filtro) {
        return jdbc.sql("""
                select position as cargo, scope_level as nivel, department_code as departamento,
                       municipality_code as municipio, candidacy_id as candidatura_id,
                       votes as votos
                from voting.result_tally
                where election_id = :eleccion
                  and (cast(:cargo as varchar) is null or position = :cargo)
                  and (cast(:nivel as varchar) is null or scope_level = :nivel)
                  and (cast(:departamento as varchar) is null or department_code = :departamento)
                  and (cast(:municipio as varchar) is null or municipality_code = :municipio)
                order by position desc,
                         array_position(array['NACIONAL', 'DEPARTAMENTAL', 'MUNICIPAL'],
                                        scope_level::text),
                         department_code, municipality_code, votes desc, candidacy_id
                """)
                .param("eleccion", eleccionId)
                .param("cargo", nombre(filtro.cargo()))
                .param("nivel", nombre(filtro.nivel()))
                .param("departamento", filtro.departamento())
                .param("municipio", filtro.municipio())
                .query(Conteo.class)
                .list();
    }

    private Optional<Publicacion> consultar(String sql, long eleccionId) {
        return jdbc.sql(sql)
                .param("eleccion", eleccionId)
                .query((fila, numero) -> new Publicacion(
                        fila.getLong("election_id"),
                        EstadoPublicacion.valueOf(fila.getString("status")),
                        aInstante(fila, "tallied_at"),
                        aInstante(fila, "preliminary_published_at"),
                        aInstante(fila, "definitive_published_at")))
                .optional();
    }

    private static String nombre(Enum<?> valor) {
        return valor == null ? null : valor.name();
    }

    private static OffsetDateTime aFecha(Instant instante) {
        return instante == null ? null : instante.atOffset(ZoneOffset.UTC);
    }

    private static Instant aInstante(ResultSet fila, String columna) throws SQLException {
        OffsetDateTime fecha = fila.getObject(columna, OffsetDateTime.class);
        return fecha == null ? null : fecha.toInstant();
    }
}
