package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.adapters;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.FiltroUbicacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IOcupacionConsulta;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.NivelOcupacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Ocupacion;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Repository
@RequiredArgsConstructor
class OcupacionConsultaAdapter implements IOcupacionConsulta {

    private static final List<String> COLUMNAS = List.of(
            "c.department_code", "c.municipality_code", "c.code", "c.name", "t.code");
    private static final List<String> NOMBRES = List.of(
            "departamento", "municipio", "centro", "nombre_centro", "mesa");

    private final JdbcClient jdbc;

    @Override
    public Pagina<Ocupacion> listar(
            long eleccionId,
            NivelOcupacion nivel,
            FiltroUbicacion filtro,
            SolicitudPagina solicitud) {

        String consulta = agrupar(nivel);
        long total = conFiltro("select count(*) from (" + consulta + ") g", eleccionId, filtro)
                .query(Long.class)
                .single();
        List<Ocupacion> filas = conFiltro(
                consulta + " order by 1, 2, 3, 5 limit :tamano offset :inicio",
                eleccionId,
                filtro)
                .param("tamano", solicitud.tamano())
                .param("inicio", (long) solicitud.pagina() * solicitud.tamano())
                .query(Ocupacion.class)
                .list();
        return new Pagina<>(filas, solicitud.pagina(), solicitud.tamano(), total);
    }

    /** Solo concatena columnas fijas; los datos de la petición van como parámetros. */
    private static String agrupar(NivelOcupacion nivel) {
        int agrupadas = switch (nivel) {
            case DEPARTAMENTO -> 1;
            case MUNICIPIO -> 2;
            case CENTRO -> 4;
            case MESA -> 5;
        };
        String columnas = IntStream.range(0, COLUMNAS.size())
                .mapToObj(i -> (i < agrupadas ? COLUMNAS.get(i) : "null::varchar")
                        + " as " + NOMBRES.get(i))
                .collect(Collectors.joining(", "));
        // Un centro puede no tener mesas todavía: cuenta en todos los niveles menos en MESA.
        String union = nivel == NivelOcupacion.MESA ? "join" : "left join";
        return "select " + columnas + """
                , coalesce(sum(t.capacity), 0) as capacidad,
                  coalesce(sum(t.occupied), 0) as ocupados
                from adminelectoral.polling_center c
                """ + union + """
                 adminelectoral.polling_table t on t.center_id = c.id
                where c.election_id = :eleccion
                  and (cast(:departamento as varchar) is null
                       or c.department_code = :departamento)
                  and (cast(:municipio as varchar) is null or c.municipality_code = :municipio)
                  and (cast(:centro as varchar) is null or c.code = :centro)
                  and (cast(:mesa as varchar) is null or t.code = :mesa)
                group by\s""" + String.join(", ", COLUMNAS.subList(0, agrupadas));
    }

    private JdbcClient.StatementSpec conFiltro(
            String sql,
            long eleccionId,
            FiltroUbicacion filtro) {

        return jdbc.sql(sql)
                .param("eleccion", eleccionId)
                .param("departamento", filtro.departamento())
                .param("municipio", filtro.municipio())
                .param("centro", filtro.centro())
                .param("mesa", filtro.mesa());
    }
}
