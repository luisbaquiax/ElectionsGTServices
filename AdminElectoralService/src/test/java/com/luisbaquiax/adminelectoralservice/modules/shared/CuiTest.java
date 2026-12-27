package com.luisbaquiax.adminelectoralservice.modules.shared;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ValidationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CuiTest {

    @Test
    void enmascaraElValorAlConvertirseEnTexto() {
        Cui cui = new Cui("1234567890123");

        assertThat(cui.valor()).isEqualTo("1234567890123");
        assertThat(cui).hasToString("*********0123");
    }

    @Test
    void rechazaUnCuiQueNoTieneTreceDigitos() {
        assertThatThrownBy(() -> new Cui("123"))
                .isInstanceOf(ValidationException.class)
                .hasMessage("El CUI debe tener exactamente 13 dígitos.");
    }
}
