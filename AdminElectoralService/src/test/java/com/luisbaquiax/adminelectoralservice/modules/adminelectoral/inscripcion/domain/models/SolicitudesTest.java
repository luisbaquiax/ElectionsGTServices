package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.services.FlujoRevision;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.DatosElectorales;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ElectionsException;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SolicitudesTest {

    private static final Instant LIMITE_PARTIDOS = DatosElectorales.LIMITE_PARTIDOS;
    private static final Instant LIMITE_CANDIDATURAS = DatosElectorales.LIMITE_CANDIDATURAS;

    @ParameterizedTest
    @CsvSource({
            "PENDIENTE, APROBADO, true",
            "PENDIENTE, OBSERVADO, true",
            "PENDIENTE, RECHAZADO, true",
            "PENDIENTE, PENDIENTE, false",
            "OBSERVADO, APROBADO, false",
            "OBSERVADO, PENDIENTE, false",
            "APROBADO, RECHAZADO, false",
            "RECHAZADO, APROBADO, false"
    })
    void soloSeResuelveUnaSolicitudPendiente(
            EstadoSolicitud actual,
            EstadoSolicitud destino,
            boolean permitida) {

        if (permitida)
            FlujoRevision.exigirRevisable(actual, destino);
        else
            fallaCon("revision-no-permitida",
                    () -> FlujoRevision.exigirRevisable(actual, destino));
    }

    @ParameterizedTest
    @EnumSource(value = EstadoSolicitud.class, names = "OBSERVADO", mode = EnumSource.Mode.EXCLUDE)
    void soloSeCorrigeUnaSolicitudObservada(EstadoSolicitud actual) {
        fallaCon("solicitud-no-editable", () -> FlujoRevision.exigirEditable(actual));
    }

    @Test
    void observarYRechazarExigenMotivo() {
        for (EstadoSolicitud destino
                : List.of(EstadoSolicitud.OBSERVADO, EstadoSolicitud.RECHAZADO)) {
            fallaCon("motivo-obligatorio", () -> FlujoRevision.exigirMotivo(destino, null));
            fallaCon("motivo-obligatorio", () -> FlujoRevision.exigirMotivo(destino, "  "));
            FlujoRevision.exigirMotivo(destino, "Ilegible");
        }
        FlujoRevision.exigirMotivo(EstadoSolicitud.APROBADO, null);
    }

    @Test
    void elPlazoTerminaEnElInstanteDelLimite() {
        Eleccion eleccion = eleccion(EstadoEleccion.CONFIGURACION);

        eleccion.exigirInscripcionPartidos(LIMITE_PARTIDOS.minusNanos(1));
        eleccion.exigirInscripcionCandidaturas(LIMITE_CANDIDATURAS.minusNanos(1));
        fallaCon("plazo-vencido", () -> eleccion.exigirInscripcionPartidos(LIMITE_PARTIDOS));
        fallaCon("plazo-vencido",
                () -> eleccion.exigirInscripcionCandidaturas(LIMITE_CANDIDATURAS));
    }

    @Test
    void fueraDeConfiguracionNoSeInscribe() {
        Eleccion eleccion = eleccion(EstadoEleccion.PROGRAMADA);

        fallaCon("eleccion-estado-no-permitido",
                () -> eleccion.exigirInscripcionPartidos(Instant.EPOCH));
        fallaCon("eleccion-estado-no-permitido",
                () -> eleccion.exigirInscripcionCandidaturas(Instant.EPOCH));
    }

    private static Eleccion eleccion(EstadoEleccion estado) {
        return new Eleccion(
                1L,
                "E-1",
                "Elección",
                DatosElectorales.calendario(),
                estado,
                0,
                Instant.EPOCH,
                Instant.EPOCH);
    }

    private static void fallaCon(String codigo, ThrowingCallable operacion) {
        assertThatThrownBy(operacion).isInstanceOfSatisfying(
                ElectionsException.class,
                error -> assertThat(error.getCode()).isEqualTo(codigo));
    }
}
