package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.DatosElectorales;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.concurrent.Callable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EleccionTest {

    private static final Instant AHORA = Instant.parse("2027-01-01T06:00:00Z");

    @Test
    void iniciaEnConfiguracion() {
        Eleccion nueva = Eleccion.nueva("E-1", " Elección ", DatosElectorales.calendario(), AHORA);

        assertThat(nueva.estado()).isEqualTo(EstadoEleccion.CONFIGURACION);
        assertThat(nueva.nombre()).isEqualTo("Elección");
    }

    @Test
    void programarExigeQueVenzaElLimiteDeCandidaturas() {
        Instant limite = DatosElectorales.LIMITE_CANDIDATURAS;

        rechazaPorFecha(EstadoEleccion.CONFIGURACION, limite.minusSeconds(1));
        rechazaPorFecha(EstadoEleccion.CONFIGURACION, limite);
        avanza(EstadoEleccion.CONFIGURACION, limite.plusSeconds(1));
    }

    @Test
    void abrirAdmiteElInstanteDelInicio() {
        rechazaPorFecha(EstadoEleccion.PROGRAMADA, DatosElectorales.INICIO.minusSeconds(1));
        avanza(EstadoEleccion.PROGRAMADA, DatosElectorales.INICIO);
        avanza(EstadoEleccion.PROGRAMADA, DatosElectorales.INICIO.plusSeconds(1));
    }

    @Test
    void cerrarAdmiteElInstanteDelCierre() {
        rechazaPorFecha(EstadoEleccion.ABIERTA, DatosElectorales.CIERRE.minusSeconds(1));
        avanza(EstadoEleccion.ABIERTA, DatosElectorales.CIERRE);
        avanza(EstadoEleccion.ABIERTA, DatosElectorales.CIERRE.plusSeconds(1));
    }

    @Test
    void soloAvanzaAlEstadoSiguiente() {
        for (EstadoEleccion origen : EstadoEleccion.values())
            for (EstadoEleccion destino : EstadoEleccion.values())
                if (destino.ordinal() != origen.ordinal() + 1)
                    falla("transicion-no-permitida",
                            () -> en(origen).cambiarA(destino, DatosElectorales.CIERRE));
    }

    @Test
    void soloSeModificaEnConfiguracionYConLaVersionLeida() {
        Calendario calendario = DatosElectorales.calendario();

        Eleccion modificada = en(EstadoEleccion.CONFIGURACION)
                .modificar("Otro", calendario, 3, AHORA);
        assertThat(modificada.nombre()).isEqualTo("Otro");
        falla("modificacion-concurrente", () -> en(EstadoEleccion.CONFIGURACION)
                .modificar("Otro", calendario, 2, AHORA));
        falla("eleccion-estado-no-permitido", () -> en(EstadoEleccion.PROGRAMADA)
                .modificar("Otro", calendario, 3, AHORA));
    }

    @Test
    void elEmpadronamientoExigeProgramadaYEstarAntesDelLimite() {
        Instant limite = DatosElectorales.LIMITE_EMPADRONAMIENTO;

        en(EstadoEleccion.PROGRAMADA).exigirEmpadronamiento(limite.minusSeconds(1));
        falla("plazo-vencido", () -> empadronar(EstadoEleccion.PROGRAMADA, limite));
        falla("eleccion-estado-no-permitido", () -> empadronar(
                EstadoEleccion.ABIERTA, limite.minusSeconds(1)));
    }

    private static Void empadronar(EstadoEleccion estado, Instant ahora) {
        en(estado).exigirEmpadronamiento(ahora);
        return null;
    }

    private static void avanza(EstadoEleccion origen, Instant ahora) {
        EstadoEleccion destino = EstadoEleccion.values()[origen.ordinal() + 1];
        assertThat(en(origen).cambiarA(destino, ahora).estado()).isEqualTo(destino);
    }

    private static void rechazaPorFecha(EstadoEleccion origen, Instant ahora) {
        EstadoEleccion destino = EstadoEleccion.values()[origen.ordinal() + 1];
        falla("transicion-fuera-de-fecha", () -> en(origen).cambiarA(destino, ahora));
    }

    private static void falla(String codigo, Callable<?> operacion) {
        assertThatThrownBy(operacion::call)
                .isInstanceOfSatisfying(ConflictException.class, error ->
                        assertThat(error.getCode()).isEqualTo(codigo));
    }

    private static Eleccion en(EstadoEleccion estado) {
        return new Eleccion(
                1L, "E-1", "Elección", DatosElectorales.calendario(), estado, 3, AHORA, AHORA);
    }
}
