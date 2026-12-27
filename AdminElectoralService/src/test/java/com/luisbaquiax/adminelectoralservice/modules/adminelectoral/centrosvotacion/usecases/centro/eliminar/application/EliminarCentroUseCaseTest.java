package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.eliminar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.EscenarioCentros;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EliminarCentroUseCaseTest {

    private static final EliminarCentroCommand COMMAND = new EliminarCentroCommand("E-1", "C-1");

    private final EscenarioCentros escenario = new EscenarioCentros();
    private final EliminarCentroUseCase eliminar = new EliminarCentroUseCase(
            escenario.elecciones,
            escenario.centros,
            new EliminarCentroValidator(escenario.municipioConCandidaturas));

    @Test
    void noRetiraElUltimoCentroDeUnMunicipioConCandidaturasActivas() {
        when(escenario.candidaturas.hayAlcaldiaActiva(1, "0101")).thenReturn(true);

        EscenarioCentros.exigeCentro(() -> eliminar.ejecutar(COMMAND));
        verify(escenario.centros, never()).eliminar(anyLong());
    }

    @Test
    void retiraElCentroSiNoHayCandidaturas() {
        eliminar.ejecutar(COMMAND);

        verify(escenario.centros).eliminar(5);
    }
}
