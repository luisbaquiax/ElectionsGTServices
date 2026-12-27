package com.luisbaquiax.votingservice.modules.voting.usecases.consultarparticipacion.application;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EmpadronadosMunicipio;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoEleccion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Nivel;
import com.luisbaquiax.votingservice.modules.voting.domain.models.ParticipacionAmbito;
import com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class ConsultarParticipacionUseCaseTest {

    private static final SolicitudPagina TODO = new SolicitudPagina(0, 100);

    private final EscenarioVotacion escenario = new EscenarioVotacion();
    private final ConsultarParticipacionUseCase consultar = new ConsultarParticipacionUseCase(
            escenario.buscador,
            escenario.padron,
            escenario.papeletas);

    @BeforeEach
    void sembrar() {
        when(escenario.padron.contarPorMunicipio(1)).thenReturn(List.of(
                new EmpadronadosMunicipio("09", "0901", 0),
                new EmpadronadosMunicipio("01", "0101", 2),
                new EmpadronadosMunicipio("01", "0102", 1)));
        when(escenario.papeletas.contarPorMunicipio(1)).thenReturn(Map.of("0101", 1L, "0102", 1L));
    }

    @Test
    void sumaLosMunicipiosEnCadaNivel() {
        assertThat(listar(Nivel.NACIONAL, null, null).contenido()).containsExactly(
                ambito(Nivel.NACIONAL, null, null, 3, 2));
        assertThat(listar(Nivel.DEPARTAMENTAL, null, null).contenido()).containsExactly(
                ambito(Nivel.DEPARTAMENTAL, "01", null, 3, 2),
                ambito(Nivel.DEPARTAMENTAL, "09", null, 0, 0));
        assertThat(listar(Nivel.MUNICIPAL, null, null).contenido())
                .extracting(ConsultarParticipacionResult::municipio)
                .containsExactly("0101", "0102", "0901");
    }

    @Test
    void calculaPorcentajesQueSuman100YCeroSinEmpadronados() {
        ConsultarParticipacionResult nacional =
                listar(Nivel.NACIONAL, null, null).contenido().getFirst();
        assertThat(nacional.porcentajeParticipacion()).isEqualTo("66.67");
        assertThat(nacional.porcentajeAbstencion()).isEqualTo("33.33");
        assertThat(nacional.abstencion()).isEqualTo(1);

        ConsultarParticipacionResult vacio =
                listar(Nivel.MUNICIPAL, null, "0901").contenido().getFirst();
        assertThat(vacio.porcentajeParticipacion()).isEqualTo("0.00");
        assertThat(vacio.porcentajeAbstencion()).isEqualTo("0.00");
    }

    @Test
    void filtraYPagina() {
        assertThat(listar(Nivel.MUNICIPAL, "01", null).total()).isEqualTo(2);
        assertThat(listar(Nivel.MUNICIPAL, "09", "0101").total()).isZero();

        Pagina<ConsultarParticipacionResult> segunda = consultar.ejecutar(
                new ConsultarParticipacionQuery(
                        "E-1",
                        Nivel.MUNICIPAL,
                        null,
                        null,
                        new SolicitudPagina(1, 2)));
        assertThat(segunda.total()).isEqualTo(3);
        assertThat(segunda.contenido())
                .extracting(ConsultarParticipacionResult::municipio)
                .containsExactly("0901");
    }

    @Test
    void seConsultaDesdeLaApertura() {
        escenario.eleccionEn(EstadoEleccion.PROGRAMADA);
        fallaCon("participacion-no-disponible", () -> listar(Nivel.NACIONAL, null, null));

        escenario.eleccionEn(EstadoEleccion.CERRADA);
        assertThat(listar(Nivel.NACIONAL, null, null).total()).isEqualTo(1);
        fallaCon("eleccion-no-encontrada", () -> consultar.ejecutar(
                new ConsultarParticipacionQuery("OTRA", Nivel.NACIONAL, null, null, TODO)));
    }

    private Pagina<ConsultarParticipacionResult> listar(
            Nivel nivel,
            String departamento,
            String municipio) {

        return consultar.ejecutar(new ConsultarParticipacionQuery(
                "E-1",
                nivel,
                departamento,
                municipio,
                TODO));
    }

    private static ConsultarParticipacionResult ambito(
            Nivel nivel,
            String departamento,
            String municipio,
            long empadronados,
            long papeletas) {

        return ConsultarParticipacionResult.desde(new ParticipacionAmbito(
                nivel,
                departamento,
                municipio,
                empadronados,
                papeletas));
    }
}
