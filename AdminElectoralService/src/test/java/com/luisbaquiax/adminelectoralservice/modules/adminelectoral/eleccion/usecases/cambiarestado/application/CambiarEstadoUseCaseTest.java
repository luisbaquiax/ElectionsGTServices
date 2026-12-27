package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.cambiarestado.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.readmodel.CandidaturaInscrita;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.EleccionProgramada;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.EleccionAbierta;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Territorio;
import com.luisbaquiax.electionsgt.eventos.mensajeria.publicacion.RegistroOutbox;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.EleccionCerrada;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.DatosElectorales;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaConsulta;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.BusinessRuleException;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CambiarEstadoUseCaseTest {

    private static final Instant PROGRAMACION =
            DatosElectorales.LIMITE_CANDIDATURAS.plusSeconds(1);

    private final IEleccionRepository elecciones = mock(IEleccionRepository.class);
    private final ICentroRepository centros = mock(ICentroRepository.class);
    private final ICandidaturaConsulta candidaturas = mock(ICandidaturaConsulta.class);
    private final RegistroOutbox outbox = mock(RegistroOutbox.class);

    @BeforeEach
    void eleccionCompleta() {
        when(elecciones.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));
        when(candidaturas.hayPresidencialAprobada(1)).thenReturn(true);
        when(candidaturas.municipiosConAlcaldiaAprobada(1)).thenReturn(Set.of("0101", "0901"));
        when(centros.municipiosConCentros(1)).thenReturn(Set.of("0101", "0901"));
        when(centros.codigosSinMesas(1)).thenReturn(List.of());
    }

    @Test
    void programaUnaEleccionCompletaYAvisaConSusDatos() {
        when(candidaturas.listarAprobadas(1)).thenReturn(List.of(new CandidaturaInscrita(
                9, Cargo.ALCALDIA, "0101", "Ana", "Partido", "PAR", 30)));
        when(centros.territorios(1)).thenReturn(List.of(
                new Territorio("01", "Departamento", "0101", "Municipio")));

        assertThat(programar().estado()).isEqualTo(EstadoEleccion.PROGRAMADA);

        verify(outbox).registrar(
                EleccionProgramada.TIPO,
                1L,
                PROGRAMACION,
                new EleccionProgramada(
                        1,
                        "E-1",
                        "Elección",
                        DatosElectorales.LIMITE_EMPADRONAMIENTO,
                        DatosElectorales.INICIO,
                        DatosElectorales.CIERRE,
                        List.of(new EleccionProgramada.CandidaturaAprobada(
                                9, Cargo.ALCALDIA, "0101", "Ana", "Partido", "PAR", 30)),
                        List.of(new EleccionProgramada.Municipio(
                                "0101", "Municipio", "01", "Departamento"))));
    }

    @Test
    void avisaLaApertura() {
        ejecutar(EstadoEleccion.PROGRAMADA, EstadoEleccion.ABIERTA, DatosElectorales.INICIO);

        verify(outbox).registrar(
                EleccionAbierta.TIPO,
                1L,
                DatosElectorales.INICIO,
                new EleccionAbierta(1, DatosElectorales.INICIO));
    }

    @Test
    void exigeUnaCandidaturaPresidencial() {
        when(candidaturas.hayPresidencialAprobada(1)).thenReturn(false);
        faltaParaProgramar("presidencial");
    }

    @Test
    void exigeCentros() {
        when(centros.municipiosConCentros(1)).thenReturn(Set.of());
        faltaParaProgramar("al menos un centro");
    }

    @Test
    void exigeMesasEnCadaCentro() {
        when(centros.codigosSinMesas(1)).thenReturn(List.of("C-7"));
        faltaParaProgramar("C-7");
    }

    @Test
    void exigeAlcaldiaEnCadaMunicipioConCentros() {
        when(candidaturas.municipiosConAlcaldiaAprobada(1)).thenReturn(Set.of("0101"));
        faltaParaProgramar("0901");
    }

    @Test
    void publicaElCierreParaElEscrutinio() {
        ejecutar(EstadoEleccion.ABIERTA, EstadoEleccion.CERRADA, DatosElectorales.CIERRE);

        verify(outbox).registrar(
                EleccionCerrada.TIPO,
                1L,
                DatosElectorales.CIERRE,
                new EleccionCerrada(1, DatosElectorales.CIERRE));
    }

    @Test
    void noOfrecePublicar() {
        assertThatThrownBy(() -> ejecutar(
                EstadoEleccion.CERRADA,
                EstadoEleccion.PUBLICADA,
                DatosElectorales.CIERRE))
                .isInstanceOfSatisfying(ConflictException.class, error ->
                        assertThat(error.getCode()).isEqualTo("transicion-no-permitida"));
        verify(elecciones, never()).guardar(any());
        verifyNoInteractions(outbox);
    }

    private void faltaParaProgramar(String texto) {
        assertThatThrownBy(this::programar)
                .hasMessageContaining(texto)
                .isInstanceOfSatisfying(BusinessRuleException.class, error ->
                        assertThat(error.getCode()).isEqualTo("eleccion-incompleta"));
        verify(elecciones, never()).guardar(any());
        verifyNoInteractions(outbox);
    }

    private CambiarEstadoResult programar() {
        return ejecutar(
                EstadoEleccion.CONFIGURACION,
                EstadoEleccion.PROGRAMADA,
                PROGRAMACION);
    }

    private CambiarEstadoResult ejecutar(
            EstadoEleccion origen,
            EstadoEleccion destino,
            Instant ahora) {

        when(elecciones.bloquear("E-1")).thenReturn(Optional.of(new Eleccion(
                1L, "E-1", "Elección", DatosElectorales.calendario(), origen, 0, ahora, ahora)));
        return new CambiarEstadoUseCase(
                elecciones,
                new CambiarEstadoValidator(centros, candidaturas),
                new AvisoCambioEstado(outbox, centros, candidaturas),
                Clock.fixed(ahora, ZoneOffset.UTC))
                .ejecutar(new CambiarEstadoCommand("E-1", destino));
    }
}
