package com.luisbaquiax.padronservice.modules.padron.usecases.empadronar.application;

import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.CitizenDisabledException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.CitizenNotFoundException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.CitizenUnderageException;
import com.luisbaquiax.padronservice.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.padronservice.modules.renap.application.api.ICiudadanoLookup;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.CUI;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.JORNADA;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.ciudadano;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ValidadorCiudadanoTest {

    private final ICiudadanoLookup ciudadanos = mock();
    private final ValidadorCiudadano validador = new ValidadorCiudadano(ciudadanos);

    @Test
    void aceptaAQuienCumple18ElDiaDeLaJornada() {
        CiudadanoResumen justo = ciudadano(LocalDate.of(2009, 6, 27), true);
        when(ciudadanos.buscarPorCui(CUI)).thenReturn(Optional.of(justo));

        assertThat(validador.validar(CUI, JORNADA)).isEqualTo(justo);
    }

    @Test
    void rechazaAQuienCumpleUnDiaDespues() {
        when(ciudadanos.buscarPorCui(CUI))
                .thenReturn(Optional.of(ciudadano(LocalDate.of(2009, 6, 28), true)));

        assertThatThrownBy(() -> validador.validar(CUI, JORNADA))
                .isInstanceOf(CitizenUnderageException.class);
    }

    @Test
    void rechazaAlInhabilitadoYAlInexistente() {
        when(ciudadanos.buscarPorCui(CUI))
                .thenReturn(Optional.of(ciudadano(LocalDate.of(1990, 1, 1), false)))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> validador.validar(CUI, JORNADA))
                .isInstanceOf(CitizenDisabledException.class);
        assertThatThrownBy(() -> validador.validar(CUI, JORNADA))
                .isInstanceOf(CitizenNotFoundException.class);
    }
}
