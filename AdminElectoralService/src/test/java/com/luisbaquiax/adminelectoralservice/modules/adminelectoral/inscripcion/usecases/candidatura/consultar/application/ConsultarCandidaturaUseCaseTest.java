package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.consultar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.EscenarioCandidaturas;
import org.junit.jupiter.api.Test;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;

class ConsultarCandidaturaUseCaseTest {

    private final EscenarioCandidaturas c = new EscenarioCandidaturas();
    private final ConsultarCandidaturaUseCase consultar = new ConsultarCandidaturaUseCase(
            c.e.partidos,
            c.candidaturas,
            c.detalle);

    @Test
    void elPersonalYElRepresentanteConsultanPeroOtroCiudadanoNo() {
        c.existe(EstadoSolicitud.PENDIENTE);

        ConsultarCandidaturaResult candidatura = consultar.ejecutar(
                new ConsultarCandidaturaQuery(9, EscenarioSolicitudes.REVISOR));

        assertThat(candidatura.id()).isEqualTo(9);
        assertThat(candidatura.nombre()).isEqualTo("Ana");
        assertThat(consultar.ejecutar(
                new ConsultarCandidaturaQuery(9, EscenarioSolicitudes.CIUDADANO)).id())
                .isEqualTo(9);
        fallaCon("solicitud-ajena", () -> consultar.ejecutar(
                new ConsultarCandidaturaQuery(9, EscenarioSolicitudes.OTRO)));
    }
}
