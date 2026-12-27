package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.crear.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.EscenarioMesas;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

class CrearMesaUseCaseTest {

    private final EscenarioMesas escenario = new EscenarioMesas();

    @Test
    void creaUnaMesaVaciaEnElCentro() {
        CrearMesaResult mesa = new CrearMesaUseCase(escenario.ubicacion, escenario.mesas)
                .ejecutar(new CrearMesaCommand("E-1", "C-1", "M-2", 20));

        verify(escenario.mesas).guardar(new Mesa(null, 5, "M-2", 20, 0));
        assertThat(mesa.disponibles()).isEqualTo(20);
    }
}
