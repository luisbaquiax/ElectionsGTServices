package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.modificar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.EscenarioCentros;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ModificarCentroUseCaseTest {

    private final EscenarioCentros escenario = new EscenarioCentros();
    private final ModificarCentroValidator validator = new ModificarCentroValidator(
            escenario.municipioExistente,
            escenario.municipioConCandidaturas);
    private final ModificarCentroUseCase modificar = new ModificarCentroUseCase(
            validator,
            new ModificarCentroTransaccion(escenario.elecciones, escenario.centros, validator));

    @Test
    void noRetiraElUltimoCentroDeUnMunicipioConCandidaturasActivas() {
        when(escenario.candidaturas.hayAlcaldiaActiva(1, "0101")).thenReturn(true);

        EscenarioCentros.exigeCentro(() -> modificar.ejecutar(command("09", "0901")));
        verify(escenario.centros, never()).guardar(any());
    }

    @Test
    void permiteCambiarLosDatosSinCambiarElMunicipio() {
        when(escenario.candidaturas.hayAlcaldiaActiva(1, "0101")).thenReturn(true);

        modificar.ejecutar(command("01", "0101"));

        verify(escenario.centros).guardar(any());
    }

    @Test
    void cambiaElMunicipioSiQuedaOtroCentro() {
        when(escenario.candidaturas.hayAlcaldiaActiva(1, "0101")).thenReturn(true);
        when(escenario.centros.hayOtroEnMunicipio(EscenarioCentros.CENTRO)).thenReturn(true);

        modificar.ejecutar(command("09", "0901"));

        verify(escenario.centros).guardar(any());
    }

    private static ModificarCentroCommand command(String departamento, String municipio) {
        return new ModificarCentroCommand(
                "E-1", "C-1", "Centro", "Parque", departamento, municipio);
    }
}
