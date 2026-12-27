package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.inscribir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.CandidaturaEnviada;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Revision;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.EscenarioCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceException;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.EscenarioCandidaturas.CANDIDATO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class InscribirCandidaturaUseCaseTest {

    private final EscenarioCandidaturas c = new EscenarioCandidaturas();
    private final EscenarioSolicitudes e = c.e;
    private final InscribirCandidaturaValidator validator = new InscribirCandidaturaValidator(
            c.plazo,
            c.partidoPostulante,
            c.noRepresentante,
            c.municipioConCentros,
            c.candidatoUnico,
            c.cargoDisponible);
    private final InscribirCandidaturaUseCase inscribir = new InscribirCandidaturaUseCase(
            e.elecciones,
            c.municipioSegunCargo,
            validator,
            c.validadorCiudadano,
            e.archivos,
            new InscribirCandidaturaTransaccion(
                    e.elecciones,
                    c.candidaturas,
                    validator,
                    e.registro,
                    c.detalle,
                    e.reloj));

    @Test
    void inscribeEnElPartidoDelRepresentanteConElNombreDeRenap() {
        InscribirCandidaturaResult inscrita = inscribir(alcaldia());

        assertThat(inscrita.partido().id()).isEqualTo(5);
        assertThat(inscrita.nombre()).isEqualTo("Ana Lucía Pérez");
        assertThat(inscrita.municipio()).isEqualTo("0101");
        assertThat(inscrita.estado()).isEqualTo(EstadoSolicitud.PENDIENTE);
        ArgumentCaptor<Candidatura> guardada = ArgumentCaptor.forClass(Candidatura.class);
        verify(c.candidaturas).guardar(guardada.capture());
        assertThat(guardada.getValue().fotografiaId()).isEqualTo(100);
        assertThat(guardada.getValue().documentoId()).isEqualTo(200);
        verify(e.revisiones).agregar(TipoTramite.CANDIDATURA, 9, new Revision(
                null, EstadoSolicitud.PENDIENTE, null, 7, EscenarioSolicitudes.AHORA));
        verify(e.outbox).registrar(
                CandidaturaEnviada.TIPO,
                9L,
                EscenarioSolicitudes.AHORA,
                new CandidaturaEnviada(
                        9,
                        "Ana Lucía Pérez",
                        Cargo.ALCALDIA,
                        "0101",
                        EscenarioSolicitudes.REPRESENTANTE.valor(),
                        null,
                        EscenarioSolicitudes.AHORA));
    }

    @Test
    void elMunicipioDependeDelCargo() {
        fallaCon("municipio-no-corresponde",
                () -> inscribir(command(CANDIDATO, Cargo.ALCALDIA, null)));
        fallaCon("municipio-no-corresponde",
                () -> inscribir(command(CANDIDATO, Cargo.PRESIDENCIA, "0101")));
        fallaCon("municipio-sin-centros",
                () -> inscribir(command(CANDIDATO, Cargo.ALCALDIA, "0901")));
        assertThat(inscribir(command(CANDIDATO, Cargo.PRESIDENCIA, null)).municipio()).isNull();
    }

    @Test
    void noConsultaRenapSiLaSolicitudNoProcede() {
        fallaCon("candidato-es-representante", () -> inscribir(command(
                EscenarioSolicitudes.REPRESENTANTE, Cargo.PRESIDENCIA, null)));

        Candidatura otra = EscenarioCandidaturas.candidatura(8L, EstadoSolicitud.PENDIENTE);
        when(c.candidaturas.buscarActivaEnCargo(5, Cargo.ALCALDIA, "0101"))
                .thenReturn(Optional.of(otra));
        fallaCon("cargo-ya-ocupado", () -> inscribir(alcaldia()));
        when(c.candidaturas.buscarActivaDe(1, CANDIDATO)).thenReturn(Optional.of(otra));
        fallaCon("candidato-repetido", () -> inscribir(alcaldia()));

        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.PENDIENTE));
        fallaCon("partido-no-aprobado", () -> inscribir(alcaldia()));
        when(e.partidos.buscarActivoDe(1, EscenarioSolicitudes.REPRESENTANTE))
                .thenReturn(Optional.empty());
        fallaCon("partido-no-aprobado", () -> inscribir(alcaldia()));

        verifyNoInteractions(c.ciudadanos, e.almacenamiento);
    }

    @Test
    void siFallaRenapNoSubeArchivosNiGuarda() {
        when(c.ciudadanos.buscarPorCui(CANDIDATO)).thenThrow(
                new ExternalServiceException("renap-no-disponible", "x", null, null));

        fallaCon("renap-no-disponible", () -> inscribir(alcaldia()));

        verifyNoInteractions(e.almacenamiento);
        verify(c.candidaturas, never()).guardar(any());
    }

    @Test
    void siLaEleccionCambiaDuranteLaSubidaEliminaLosArchivos() {
        e.bloqueadaEn(EstadoEleccion.PROGRAMADA);

        fallaCon("eleccion-estado-no-permitido", () -> inscribir(alcaldia()));

        verify(e.almacenamiento).eliminar(100);
        verify(e.almacenamiento).eliminar(200);
    }

    private InscribirCandidaturaResult inscribir(InscribirCandidaturaCommand command) {
        return inscribir.ejecutar(command);
    }

    private static InscribirCandidaturaCommand alcaldia() {
        return command(CANDIDATO, Cargo.ALCALDIA, "0101");
    }

    private static InscribirCandidaturaCommand command(Cui cui, Cargo cargo, String municipio) {
        return new InscribirCandidaturaCommand(
                "E-1",
                cui,
                cargo,
                municipio,
                EscenarioSolicitudes.IMAGEN,
                EscenarioSolicitudes.DOCUMENTO,
                EscenarioSolicitudes.CIUDADANO);
    }
}
