package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.validators;

import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.ICiudadanoLookup;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.BusinessRuleException;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ValidadorCiudadanoTest {

    private static final Cui CUI = new Cui("2000000000101");
    /** Las 23:00 del 26 de junio en Guatemala; en UTC ya es 27. */
    private static final Instant JORNADA = Instant.parse("2027-06-27T05:00:00Z");

    private final ICiudadanoLookup ciudadanos = mock(ICiudadanoLookup.class);
    private final ValidadorCiudadano validador = new ValidadorCiudadano(ciudadanos);

    @Test
    void aceptaAQuienCumple18ElDiaDeLaJornada() {
        CiudadanoResumen ciudadano = existe(LocalDate.of(2009, 6, 26), true);

        assertThat(validador.validar(CUI, JORNADA)).isEqualTo(ciudadano);
    }

    @Test
    void rechazaAQuienLosCumpleAlDiaSiguienteEnGuatemala() {
        existe(LocalDate.of(2009, 6, 27), true);

        falla("ciudadano-menor-de-edad");
    }

    @Test
    void rechazaAUnInhabilitadoOInexistente() {
        existe(LocalDate.of(1980, 1, 1), false);
        falla("ciudadano-inhabilitado");

        when(ciudadanos.buscarPorCui(CUI)).thenReturn(Optional.empty());
        falla("ciudadano-no-encontrado");
    }

    private CiudadanoResumen existe(LocalDate nacimiento, boolean habilitado) {
        CiudadanoResumen ciudadano = new CiudadanoResumen(
                CUI, "Ana", "Pérez", nacimiento, "01", "0101", habilitado);
        when(ciudadanos.buscarPorCui(CUI)).thenReturn(Optional.of(ciudadano));
        return ciudadano;
    }

    private void falla(String codigo) {
        assertThatThrownBy(() -> validador.validar(CUI, JORNADA))
                .isInstanceOfSatisfying(BusinessRuleException.class, error ->
                        assertThat(error.getCode()).isEqualTo(codigo));
    }
}
