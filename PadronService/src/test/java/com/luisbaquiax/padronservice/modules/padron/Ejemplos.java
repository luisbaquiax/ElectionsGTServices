package com.luisbaquiax.padronservice.modules.padron;

import com.luisbaquiax.padronservice.modules.padron.domain.models.EjecucionSaga;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EleccionReferencia;
import com.luisbaquiax.padronservice.modules.padron.domain.models.Empadronamiento;
import com.luisbaquiax.padronservice.modules.padron.domain.models.Fallo;
import com.luisbaquiax.padronservice.modules.padron.domain.models.MesaReservada;
import com.luisbaquiax.padronservice.modules.padron.domain.services.PoliticaRecuperacion;
import com.luisbaquiax.padronservice.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.padronservice.modules.shared.Cui;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Datos ficticios para las pruebas. */
public final class Ejemplos {

    public static final Cui CUI = new Cui("1000000000101");
    public static final Instant AHORA = Instant.parse("2027-03-02T14:00:00Z");
    public static final Instant JORNADA = Instant.parse("2027-06-27T13:00:00Z");
    public static final EleccionReferencia ELECCION = new EleccionReferencia(
            1L, "EG-2027", "Elecciones 2027", Instant.parse("2027-05-01T06:00:00Z"), JORNADA);
    public static final MesaReservada MESA =
            new MesaReservada(8L, "M-2", "C-1", "Escuela Central", "Zona 1");
    public static final PoliticaRecuperacion POLITICA = new PoliticaRecuperacion(
            3, Duration.ofSeconds(30), Duration.ofSeconds(5), Duration.ofMinutes(1));
    public static final Fallo FALLO = new Fallo("sin-cupo", "No hay lugar.");
    public static final UUID SAGA_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private Ejemplos() {
    }

    public static EjecucionSaga iniciada() {
        return EjecucionSaga.iniciar(SAGA_ID, 1L, CUI, "traza-1", POLITICA, AHORA);
    }

    public static EjecucionSaga reservando() {
        return iniciada().prepararReserva(POLITICA, AHORA);
    }

    public static EjecucionSaga compensando() {
        return reservando().compensarReservaIncierta(FALLO, POLITICA, AHORA);
    }

    public static CiudadanoResumen ciudadano(LocalDate nacimiento, boolean habilitado) {
        return new CiudadanoResumen(CUI, "Ana", "Pérez", nacimiento, "01", "0101", habilitado);
    }

    public static CiudadanoResumen ciudadano() {
        return ciudadano(LocalDate.of(1990, 1, 1), true);
    }

    public static Empadronamiento empadronamiento(Long id) {
        return new Empadronamiento(
                id, SAGA_ID, 1L, CUI, MESA, "01", "0101", true, AHORA, AHORA);
    }
}
