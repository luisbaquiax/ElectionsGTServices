package com.luisbaquiax.votingservice.modules.voting.infrastructure.persistence.adapters;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.IMunicipioRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Municipio;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
class MunicipioPersistenceAdapter implements IMunicipioRepository {

    private static final int TAMANO_LOTE = 500;

    private final JdbcClient jdbc;
    private final JdbcTemplate lotes;

    @Override
    public Map<String, String> nombrar(long eleccionId) {
        Map<String, String> nombres = new HashMap<>();
        jdbc.sql("""
                select municipality_code, municipality_name, department_code, department_name
                from voting.municipality_ref
                where election_id = :eleccion
                """)
                .param("eleccion", eleccionId)
                .query(fila -> {
                    nombres.put(
                            fila.getString("municipality_code"),
                            fila.getString("municipality_name"));
                    nombres.put(
                            fila.getString("department_code"),
                            fila.getString("department_name"));
                });
        return nombres;
    }

    @Override
    public void registrar(long eleccionId, List<Municipio> municipios) {
        lotes.batchUpdate("""
                insert into voting.municipality_ref
                    (election_id, municipality_code, municipality_name, department_code,
                     department_name)
                values (?, ?, ?, ?, ?)
                on conflict (election_id, municipality_code) do nothing
                """, municipios, TAMANO_LOTE, (sentencia, municipio) -> {
                    sentencia.setLong(1, eleccionId);
                    sentencia.setString(2, municipio.codigo());
                    sentencia.setString(3, municipio.nombre());
                    sentencia.setString(4, municipio.departamento());
                    sentencia.setString(5, municipio.nombreDepartamento());
                });
    }
}
