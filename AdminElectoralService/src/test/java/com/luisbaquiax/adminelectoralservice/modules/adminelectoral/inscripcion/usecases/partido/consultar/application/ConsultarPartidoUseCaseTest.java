package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.consultar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.helpers.DetallePartidos;
import org.junit.jupiter.api.Test;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;

class ConsultarPartidoUseCaseTest {

    private final EscenarioSolicitudes e = new EscenarioSolicitudes();
    private final ConsultarPartidoUseCase consultar = new ConsultarPartidoUseCase(
            e.partidos,
            new DetallePartidos(e.elecciones, e.revisiones));

    @Test
    void elRepresentanteYElPersonalConsultanPeroOtroCiudadanoNo() {
        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.PENDIENTE));

        assertThat(consultar.ejecutar(
                new ConsultarPartidoQuery(5, EscenarioSolicitudes.CIUDADANO)).id())
                .isEqualTo(5);
        assertThat(consultar.ejecutar(
                new ConsultarPartidoQuery(5, EscenarioSolicitudes.REVISOR)).nombre())
                .isEqualTo("Partido");
        fallaCon("solicitud-ajena", () -> consultar.ejecutar(
                new ConsultarPartidoQuery(5, EscenarioSolicitudes.OTRO)));
    }
}
