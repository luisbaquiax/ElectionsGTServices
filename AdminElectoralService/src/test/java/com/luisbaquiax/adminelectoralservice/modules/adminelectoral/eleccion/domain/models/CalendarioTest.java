package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CalendarioTest {

    @Test
    void admiteElEmpadronamientoHastaElInicioDeLaJornada() {
        assertThatCode(() -> calendario(1, 2, 3, 3, 4)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({"2,2,3,4,5", "1,3,3,4,5", "1,2,4,3,5", "1,2,3,4,4", "5,4,3,2,1"})
    void rechazaPlazosDesordenados(long a, long b, long c, long d, long e) {
        assertThatThrownBy(() -> calendario(a, b, c, d, e))
                .isInstanceOfSatisfying(ValidationException.class, error ->
                        assertThat(error.getCode()).isEqualTo("calendario-invalido"));
    }

    private static Calendario calendario(long a, long b, long c, long d, long e) {
        return new Calendario(
                Instant.ofEpochSecond(a),
                Instant.ofEpochSecond(b),
                Instant.ofEpochSecond(c),
                Instant.ofEpochSecond(d),
                Instant.ofEpochSecond(e));
    }
}
