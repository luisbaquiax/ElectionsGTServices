package com.luisbaquiax.padronservice.modules.padron.domain.models;

import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.SagaTransitionNotAllowedException;
import com.luisbaquiax.padronservice.modules.padron.domain.services.PoliticaRecuperacion;
import com.luisbaquiax.padronservice.modules.shared.Cui;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Una ejecución de la SAGA de empadronamiento. Cada transición devuelve la ejecución en su nuevo
 * estado, con los pasos agregados al historial; una transición inválida lanza una excepción.
 *
 * @param id               también identifica la reserva en AdminElectoralService
 * @param paso             el que se está ejecutando o el último ejecutado
 * @param mesaId           nulo mientras no se conozca la mesa reservada
 * @param intentos         cuántas veces falló la liberación del lugar
 * @param proximoIntentoEn cuándo la retoma el proceso programado; nulo si terminó
 * @param version          bloqueo optimista; nulo hasta guardarla
 */
public record EjecucionSaga(
        UUID id,
        long eleccionId,
        Cui ciudadano,
        EstadoSaga estado,
        PasoSaga paso,
        Long mesaId,
        Fallo fallo,
        int intentos,
        Instant proximoIntentoEn,
        String trazaId,
        Long version,
        Instant iniciadaEn,
        Instant actualizadaEn,
        Instant finalizadaEn,
        List<PasoEjecutado> pasos) {

    public EjecucionSaga {
        pasos = List.copyOf(pasos);
    }

    /** La solicitud ya se validó; sigue la consulta a RENAP. */
    public static EjecucionSaga iniciar(
            UUID id,
            long eleccionId,
            Cui ciudadano,
            String trazaId,
            PoliticaRecuperacion politica,
            Instant ahora) {

        return new EjecucionSaga(
                id,
                eleccionId,
                ciudadano,
                EstadoSaga.INICIADA,
                PasoSaga.VALIDAR_RENAP,
                null,
                null,
                0,
                politica.trasMargen(ahora),
                trazaId,
                null,
                ahora,
                ahora,
                null,
                List.of(exitoso(PasoSaga.VALIDAR_SOLICITUD, ahora)));
    }

    /**
     * Debe guardarse antes de pedir la reserva: si el proceso se detiene a la mitad, queda
     * constancia de que puede haber un lugar que liberar.
     */
    public EjecucionSaga prepararReserva(PoliticaRecuperacion politica, Instant ahora) {
        exigir(EstadoSaga.INICIADA, PasoSaga.VALIDAR_RENAP);
        return pasar(
                EstadoSaga.INICIADA,
                PasoSaga.RESERVAR_LUGAR,
                null,
                null,
                politica.trasMargen(ahora),
                ahora,
                exitoso(PasoSaga.VALIDAR_RENAP, ahora));
    }

    /** El lugar está reservado y el padrón se guarda en esta misma transacción. */
    public EjecucionSaga completar(long mesaReservada, Instant ahora) {
        exigir(EstadoSaga.INICIADA, PasoSaga.RESERVAR_LUGAR);
        return pasar(
                EstadoSaga.COMPLETADA,
                PasoSaga.CONFIRMAR,
                mesaReservada,
                null,
                null,
                ahora,
                exitoso(PasoSaga.RESERVAR_LUGAR, ahora),
                exitoso(PasoSaga.REGISTRAR_PADRON, ahora),
                exitoso(PasoSaga.CONFIRMAR, ahora));
    }

    /** Falla sin ningún lugar reservado: RENAP la rechazó o la reserva fue denegada. */
    public EjecucionSaga fallar(Fallo motivo, Instant ahora) {
        exigir(EstadoSaga.INICIADA, paso);
        return pasar(
                EstadoSaga.FALLIDA,
                paso,
                null,
                motivo,
                null,
                ahora,
                new PasoEjecutado(null, paso, ResultadoPaso.FALLIDO, motivo.codigo(), ahora));
    }

    /** No se sabe si el lugar quedó reservado: hay que liberarlo. */
    public EjecucionSaga compensarReservaIncierta(
            Fallo motivo,
            PoliticaRecuperacion politica,
            Instant ahora) {

        exigir(EstadoSaga.INICIADA, PasoSaga.RESERVAR_LUGAR);
        return pasar(
                EstadoSaga.COMPENSANDO,
                PasoSaga.LIBERAR_LUGAR,
                null,
                motivo,
                politica.trasMargen(ahora),
                ahora,
                new PasoEjecutado(
                        null,
                        PasoSaga.RESERVAR_LUGAR,
                        ResultadoPaso.INCIERTO,
                        motivo.codigo(),
                        ahora));
    }

    /** El lugar se reservó, pero no se pudo guardar el padrón: hay que liberarlo. */
    public EjecucionSaga compensarRegistroFallido(
            long mesaReservada,
            Fallo motivo,
            PoliticaRecuperacion politica,
            Instant ahora) {

        exigir(EstadoSaga.INICIADA, PasoSaga.RESERVAR_LUGAR);
        return pasar(
                EstadoSaga.COMPENSANDO,
                PasoSaga.LIBERAR_LUGAR,
                mesaReservada,
                motivo,
                politica.trasMargen(ahora),
                ahora,
                exitoso(PasoSaga.RESERVAR_LUGAR, ahora),
                new PasoEjecutado(
                        null,
                        PasoSaga.REGISTRAR_PADRON,
                        ResultadoPaso.FALLIDO,
                        motivo.codigo(),
                        ahora));
    }

    /** AdminElectoralService confirmó la liberación. */
    public EjecucionSaga confirmarLiberacion(Instant ahora) {
        exigir(EstadoSaga.COMPENSANDO, PasoSaga.LIBERAR_LUGAR);
        return pasar(
                EstadoSaga.COMPENSADA,
                PasoSaga.LIBERAR_LUGAR,
                mesaId,
                fallo,
                null,
                ahora,
                exitoso(PasoSaga.LIBERAR_LUGAR, ahora));
    }

    /** Sigue COMPENSANDO: la liberación se repite hasta confirmarse. */
    public EjecucionSaga aplazarLiberacion(
            Fallo motivo,
            PoliticaRecuperacion politica,
            Instant ahora) {

        exigir(EstadoSaga.COMPENSANDO, PasoSaga.LIBERAR_LUGAR);
        int fallidos = intentos + 1;
        List<PasoEjecutado> historial = agregar(new PasoEjecutado(
                null,
                PasoSaga.LIBERAR_LUGAR,
                ResultadoPaso.FALLIDO,
                motivo.codigo(),
                ahora));
        return new EjecucionSaga(
                id,
                eleccionId,
                ciudadano,
                estado,
                paso,
                mesaId,
                fallo,
                fallidos,
                politica.siguienteIntento(fallidos, ahora),
                trazaId,
                version,
                iniciadaEn,
                ahora,
                null,
                historial);
    }

    /** La toma el proceso programado: decide según hasta dónde llegó. */
    public EjecucionSaga retomar(PoliticaRecuperacion politica, Instant ahora) {
        if (estaCompensando())
            return pasar(estado, paso, mesaId, fallo, politica.trasMargen(ahora), ahora);
        return paso == PasoSaga.RESERVAR_LUGAR
                ? compensarReservaIncierta(Fallo.interrumpida(), politica, ahora)
                : fallar(Fallo.interrumpida(), ahora);
    }

    public boolean estaIniciada() {
        return estado == EstadoSaga.INICIADA;
    }

    public boolean estaCompensando() {
        return estado == EstadoSaga.COMPENSANDO;
    }

    private void exigir(EstadoSaga estadoRequerido, PasoSaga pasoRequerido) {
        if (estado != estadoRequerido || paso != pasoRequerido)
            throw new SagaTransitionNotAllowedException(estado, paso);
    }

    private EjecucionSaga pasar(
            EstadoSaga nuevoEstado,
            PasoSaga nuevoPaso,
            Long mesa,
            Fallo motivo,
            Instant proximoIntento,
            Instant ahora,
            PasoEjecutado... ejecutados) {

        return new EjecucionSaga(
                id,
                eleccionId,
                ciudadano,
                nuevoEstado,
                nuevoPaso,
                mesa,
                motivo,
                intentos,
                proximoIntento,
                trazaId,
                version,
                iniciadaEn,
                ahora,
                nuevoEstado.esFinal() ? ahora : null,
                agregar(ejecutados));
    }

    private List<PasoEjecutado> agregar(PasoEjecutado... ejecutados) {
        return Stream.concat(pasos.stream(), Arrays.stream(ejecutados)).toList();
    }

    private static PasoEjecutado exitoso(PasoSaga paso, Instant ahora) {
        return new PasoEjecutado(null, paso, ResultadoPaso.EXITOSO, null, ahora);
    }
}
