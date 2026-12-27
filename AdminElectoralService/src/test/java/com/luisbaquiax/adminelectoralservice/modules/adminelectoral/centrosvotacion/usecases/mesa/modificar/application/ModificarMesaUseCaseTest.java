package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.modificar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.EscenarioMesas;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

class ModificarMesaUseCaseTest {

    private final EscenarioMesas escenario = new EscenarioMesas();

    @Test
    void modificaLaCapacidad() {
        ModificarMesaResult mesa = new ModificarMesaUseCase(escenario.ubicacion, escenario.mesas)
                .ejecutar(new ModificarMesaCommand("E-1", "C-1", "M-1", 30));

        verify(escenario.mesas).guardar(new Mesa(8L, 5, "M-1", 30, 0));
        assertThat(mesa.capacidad()).isEqualTo(30);
    }
}
