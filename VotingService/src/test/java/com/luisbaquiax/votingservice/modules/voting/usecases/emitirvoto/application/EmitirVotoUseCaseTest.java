package com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.application;

import com.luisbaquiax.votingservice.modules.voting.domain.models.Cargo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoEleccion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Papeleta;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Participacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Seleccion;
import com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion;
import com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.application.EmitirVotoCommand.Opcion;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.ALCALDE;
import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.CIERRE;
import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.CUI;
import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.PRESIDENCIAL;
import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmitirVotoUseCaseTest {

    private static final Instant AHORA = CIERRE.minusNanos(1);
    private static final Opcion PRESIDENTE = new Opcion(Cargo.PRESIDENCIA, PRESIDENCIAL, false);
    private static final Opcion ALCALDIA = new Opcion(Cargo.ALCALDIA, ALCALDE, false);
    private static final Opcion ALCALDIA_EN_BLANCO = new Opcion(Cargo.ALCALDIA, null, true);

    private final EscenarioVotacion escenario = new EscenarioVotacion();

    @Test
    void registraLaParticipacionYLaPapeletaPorSeparado() {
        Instant aceptado = votar(AHORA, PRESIDENTE, ALCALDIA_EN_BLANCO);

        assertThat(aceptado).isEqualTo(AHORA);
        verify(escenario.participaciones).registrar(new Participacion(1, CUI, 8, AHORA));
        ArgumentCaptor<Papeleta> guardada = ArgumentCaptor.forClass(Papeleta.class);
        verify(escenario.papeletas).guardar(guardada.capture());
        Papeleta papeleta = guardada.getValue();
        assertThat(papeleta.id().version()).isEqualTo(4);
        assertThat(papeleta.municipio()).isEqualTo("0101");
        assertThat(papeleta.selecciones()).containsExactly(
                new Seleccion(Cargo.PRESIDENCIA, PRESIDENCIAL),
                new Seleccion(Cargo.ALCALDIA, null));
    }

    @Test
    void exigeUnaSolaOpcionPorCargo() {
        rechaza("papeleta-incompleta", AHORA);
        rechaza("papeleta-incompleta", AHORA, PRESIDENTE);
        rechaza("papeleta-incompleta", AHORA, PRESIDENTE, PRESIDENTE);
        rechaza("papeleta-incompleta", AHORA, PRESIDENTE, ALCALDIA, ALCALDIA_EN_BLANCO);
        rechaza("papeleta-incompleta", AHORA, PRESIDENTE, new Opcion(null, null, true));
    }

    @Test
    void exigeCandidaturaOVotoEnBlancoPeroNoAmbos() {
        rechaza("seleccion-invalida", AHORA,
                PRESIDENTE, new Opcion(Cargo.ALCALDIA, ALCALDE, true));
        rechaza("seleccion-invalida", AHORA,
                PRESIDENTE, new Opcion(Cargo.ALCALDIA, null, false));
    }

    @Test
    void rechazaCandidaturasAjenasALaPapeletaODeOtroCargo() {
        rechaza("candidatura-fuera-de-papeleta", AHORA,
                PRESIDENTE, new Opcion(Cargo.ALCALDIA, 99L, false));
        rechaza("candidatura-fuera-de-papeleta", AHORA,
                PRESIDENTE, new Opcion(Cargo.ALCALDIA, PRESIDENCIAL, false));
    }

    @Test
    void enElInstanteDelCierreYaNoSeVota() {
        rechaza("jornada-finalizada", CIERRE, PRESIDENTE, ALCALDIA);
    }

    @Test
    void exigeUnaEleccionAbierta() {
        for (EstadoEleccion estado : EstadoEleccion.values())
            if (estado != EstadoEleccion.ABIERTA) {
                escenario.eleccionEn(estado);
                rechaza("eleccion-estado-no-permitido", AHORA, PRESIDENTE, ALCALDIA);
            }
    }

    @Test
    void rechazaAQuienNoEstaEmpadronado() {
        when(escenario.padron.buscar(1, CUI)).thenReturn(Optional.empty());

        rechaza("no-empadronado", AHORA, PRESIDENTE, ALCALDIA);
    }

    @Test
    void unReintentoSiempreRespondeQueYaVoto() {
        when(escenario.participaciones.existe(1, CUI)).thenReturn(true);

        rechaza("ya-voto", AHORA, PRESIDENTE, ALCALDIA);
        rechaza("ya-voto", AHORA);
        rechaza("ya-voto", CIERRE, PRESIDENTE, ALCALDIA);
        escenario.eleccionEn(EstadoEleccion.CERRADA);
        rechaza("ya-voto", CIERRE, PRESIDENTE, ALCALDIA);
    }

    @Test
    void siOtroVotoSeAdelantaNoGuardaLaPapeleta() {
        when(escenario.participaciones.registrar(any())).thenReturn(false);

        fallaCon("ya-voto", () -> votar(AHORA, PRESIDENTE, ALCALDIA));
        verify(escenario.papeletas, never()).guardar(any());
    }

    @Test
    void ningunObjetoDelVotoMuestraSuContenido() {
        EmitirVotoCommand voto = new EmitirVotoCommand("E-1", CUI, List.of(PRESIDENTE));
        Papeleta papeleta = new Papeleta(
                null, 1, "0101", List.of(new Seleccion(Cargo.PRESIDENCIA, PRESIDENCIAL)));

        assertThat(voto + " " + PRESIDENTE + papeleta + papeleta.selecciones()
                + new Participacion(1, CUI, 8, AHORA))
                .doesNotContain("0101", "PRESIDENCIA", String.valueOf(PRESIDENCIAL));
    }

    private void rechaza(String codigo, Instant ahora, Opcion... opciones) {
        fallaCon(codigo, () -> votar(ahora, opciones));
        verify(escenario.participaciones, never()).registrar(any());
        verify(escenario.papeletas, never()).guardar(any());
    }

    private Instant votar(Instant ahora, Opcion... opciones) {
        return new EmitirVotoUseCase(
                escenario.elecciones,
                escenario.candidaturas,
                escenario.participaciones,
                escenario.papeletas,
                new EmitirVotoValidator(escenario.padron, escenario.participaciones),
                Clock.fixed(ahora, ZoneOffset.UTC))
                .ejecutar(new EmitirVotoCommand("E-1", CUI, List.of(opciones)))
                .aceptadoEn();
    }
}
