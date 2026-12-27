package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.crear.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Territorio;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.EscenarioCentros;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class CrearCentroUseCaseTest {

    private final EscenarioCentros escenario = new EscenarioCentros();
    private final CrearCentroUseCase crear = new CrearCentroUseCase(
            new CrearCentroValidator(escenario.municipioExistente),
            new CrearCentroTransaccion(escenario.elecciones, escenario.centros, escenario.reloj));

    @Test
    void rechazaUnMunicipioInexistenteODeOtroDepartamentoSinAbrirTransaccion() {
        for (String municipio : List.of("9999", "0901"))
            assertThatThrownBy(() -> crear.ejecutar(command("01", municipio)))
                    .isInstanceOfSatisfying(BusinessRuleException.class, error ->
                            assertThat(error.getCode()).isEqualTo("municipio-invalido"));
        verify(escenario.elecciones, never()).bloquear(anyString());
    }

    @Test
    void creaElCentroEnLaEleccionBloqueada() {
        crear.ejecutar(command("09", "0901"));

        ArgumentCaptor<Centro> creado = ArgumentCaptor.forClass(Centro.class);
        verify(escenario.centros).guardar(creado.capture());
        assertThat(creado.getValue()).isEqualTo(new Centro(
                null,
                1,
                "C-1",
                "Centro",
                "Parque",
                new Territorio("09", "Quetzaltenango", "0901", "Quetzaltenango"),
                EscenarioCentros.AHORA));
        verify(escenario.elecciones).bloquear("E-1");
    }

    private static CrearCentroCommand command(String departamento, String municipio) {
        return new CrearCentroCommand(
                "E-1", "C-1", "Centro", "Parque", departamento, municipio);
    }
}
