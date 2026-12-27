package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.eliminar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.EscenarioMesas;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.NotFoundException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class EliminarMesaUseCaseTest {

    private final EscenarioMesas escenario = new EscenarioMesas();
    private final EliminarMesaUseCase eliminar =
            new EliminarMesaUseCase(escenario.ubicacion, escenario.mesas);

    @Test
    void eliminaLaMesa() {
        eliminar.ejecutar(new EliminarMesaCommand("E-1", "C-1", "M-1"));

        verify(escenario.mesas).eliminar(8);
    }

    @Test
    void noCambiaLasMesasFueraDeConfiguracion() {
        escenario.eleccionEn(EstadoEleccion.PROGRAMADA);

        assertThatThrownBy(() -> eliminar.ejecutar(new EliminarMesaCommand("E-1", "C-1", "M-1")))
                .isInstanceOfSatisfying(ConflictException.class, error ->
                        assertThat(error.getCode()).isEqualTo("eleccion-estado-no-permitido"));
        verify(escenario.mesas, never()).eliminar(anyLong());
    }

    @Test
    void distingueQueRecursoNoExiste() {
        noExiste("eleccion-no-encontrada", new EliminarMesaCommand("X", "C-1", "M-1"));
        noExiste("centro-no-encontrado", new EliminarMesaCommand("E-1", "X", "M-1"));
        noExiste("mesa-no-encontrada", new EliminarMesaCommand("E-1", "C-1", "X"));
    }

    private void noExiste(String codigo, EliminarMesaCommand command) {
        assertThatThrownBy(() -> eliminar.ejecutar(command))
                .isInstanceOfSatisfying(NotFoundException.class, error ->
                        assertThat(error.getCode()).isEqualTo(codigo));
    }
}
