package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models;

import org.junit.jupiter.api.Test;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MesaTest {

    @Test
    void reservaHastaLlenarse() {
        Mesa llena = mesa(1).reservarLugar();

        assertThat(llena.ocupados()).isEqualTo(2);
        assertThat(llena.tieneLugar()).isFalse();
        fallaCon("sin-cupo", llena::reservarLugar);
        assertThat(llena.liberarLugar().ocupados()).isEqualTo(1);
    }

    @Test
    void laOcupacionSiempreCabeEnLaCapacidad() {
        assertThatThrownBy(() -> mesa(0).liberarLugar())
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> mesa(2).conCapacidad(1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static Mesa mesa(int ocupados) {
        return new Mesa(8L, 5, "M-1", 2, ocupados);
    }
}
