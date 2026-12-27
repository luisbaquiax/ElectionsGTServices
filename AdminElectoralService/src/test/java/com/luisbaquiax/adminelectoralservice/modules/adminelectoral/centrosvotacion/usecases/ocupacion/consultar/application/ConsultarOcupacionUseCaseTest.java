package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.ocupacion.consultar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.FiltroUbicacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IOcupacionConsulta;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.NivelOcupacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Ocupacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ConsultarOcupacionUseCaseTest {

    private static final FiltroUbicacion FILTRO = new FiltroUbicacion("01", null, null, null);
    private static final SolicitudPagina PAGINA = new SolicitudPagina(0, 20);

    private final EscenarioSolicitudes escenario = new EscenarioSolicitudes();
    private final IOcupacionConsulta ocupacion = mock(IOcupacionConsulta.class);
    private final ConsultarOcupacionUseCase consultar =
            new ConsultarOcupacionUseCase(escenario.elecciones, ocupacion);

    @Test
    void listaLaOcupacionConSusFiltros() {
        when(ocupacion.listar(1, NivelOcupacion.DEPARTAMENTO, FILTRO, PAGINA))
                .thenReturn(new Pagina<>(
                        List.of(new Ocupacion("01", null, null, null, null, 10, 4)), 0, 20, 1));

        Pagina<ConsultarOcupacionResult> pagina =
                consultar.ejecutar(query("E-1", NivelOcupacion.DEPARTAMENTO));

        ConsultarOcupacionResult fila = pagina.contenido().getFirst();
        assertThat(fila.departamento()).isEqualTo("01");
        assertThat(fila.capacidad()).isEqualTo(10);
        assertThat(fila.ocupados()).isEqualTo(4);
        assertThat(fila.disponibles()).isEqualTo(6);
    }

    @Test
    void rechazaUnaEleccionInexistente() {
        fallaCon("eleccion-no-encontrada",
                () -> consultar.ejecutar(query("OTRA", NivelOcupacion.MESA)));
    }

    private static ConsultarOcupacionQuery query(String eleccion, NivelOcupacion nivel) {
        return new ConsultarOcupacionQuery(eleccion, nivel, "01", null, null, PAGINA);
    }
}
