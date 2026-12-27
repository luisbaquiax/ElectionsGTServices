package com.luisbaquiax.padronservice.modules.padron.usecases;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.FiltroPadron;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.IEleccionRepository;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.ISagaRepository;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.RegistrationNotFoundException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EstadoSaga;
import com.luisbaquiax.padronservice.modules.padron.usecases.consultar.application.ConsultarEmpadronamientoQuery;
import com.luisbaquiax.padronservice.modules.padron.usecases.consultar.application.ConsultarEmpadronamientoUseCase;
import com.luisbaquiax.padronservice.modules.padron.usecases.consultarsolicitudes.application.ConsultarSolicitudesQuery;
import com.luisbaquiax.padronservice.modules.padron.usecases.consultarsolicitudes.application.ConsultarSolicitudesResult;
import com.luisbaquiax.padronservice.modules.padron.usecases.consultarsolicitudes.application.ConsultarSolicitudesUseCase;
import com.luisbaquiax.padronservice.modules.padron.usecases.listar.application.ListarPadronQuery;
import com.luisbaquiax.padronservice.modules.padron.usecases.listar.application.ListarPadronResult;
import com.luisbaquiax.padronservice.modules.padron.usecases.listar.application.ListarPadronUseCase;
import com.luisbaquiax.padronservice.modules.padron.usecases.listarejecuciones.application.ListarEjecucionesQuery;
import com.luisbaquiax.padronservice.modules.padron.usecases.listarejecuciones.application.ListarEjecucionesResult;
import com.luisbaquiax.padronservice.modules.padron.usecases.listarejecuciones.application.ListarEjecucionesUseCase;
import com.luisbaquiax.padronservice.modules.padron.usecases.registrareleccion.application.RegistrarEleccionCommand;
import com.luisbaquiax.padronservice.modules.padron.usecases.registrareleccion.application.RegistrarEleccionUseCase;
import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.SolicitudPagina;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.AHORA;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.CUI;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.ELECCION;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.SAGA_ID;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.compensando;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.empadronamiento;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.iniciada;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Las lecturas y el registro de la elección. */
class ConsultasUseCasesTest {

    private static final SolicitudPagina PAGINA = new SolicitudPagina(0, 20);

    private final IEleccionRepository elecciones = mock();
    private final IPadronRepository padron = mock();
    private final ISagaRepository sagas = mock();

    @BeforeEach
    void preparar() {
        when(elecciones.buscar("EG-2027")).thenReturn(Optional.of(ELECCION));
    }

    @Test
    void registraLaEleccionProgramada() {
        new RegistrarEleccionUseCase(elecciones).ejecutar(new RegistrarEleccionCommand(
                1L,
                "EG-2027",
                "Elecciones 2027",
                ELECCION.limiteEmpadronamiento(),
                ELECCION.inicioJornada()));

        verify(elecciones).guardar(ELECCION);
    }

    @Test
    void consultaElEmpadronamientoPropio() {
        ConsultarEmpadronamientoUseCase useCase =
                new ConsultarEmpadronamientoUseCase(elecciones, padron);
        ConsultarEmpadronamientoQuery query = new ConsultarEmpadronamientoQuery("EG-2027", CUI);
        when(padron.buscar(1L, CUI))
                .thenReturn(Optional.of(empadronamiento(3L)))
                .thenReturn(Optional.empty());

        assertThat(useCase.ejecutar(query).centro()).isEqualTo("C-1");
        assertThatThrownBy(() -> useCase.ejecutar(query))
                .isInstanceOf(RegistrationNotFoundException.class);
        assertThatThrownBy(() -> useCase.ejecutar(new ConsultarEmpadronamientoQuery("X", CUI)))
                .isInstanceOf(ElectionNotFoundException.class);
    }

    @Test
    void consultaLasSolicitudesPropias() {
        when(sagas.listarDelCiudadano(1L, CUI)).thenReturn(List.of(compensando(), iniciada()));

        List<ConsultarSolicitudesResult> result = new ConsultarSolicitudesUseCase(elecciones, sagas)
                .ejecutar(new ConsultarSolicitudesQuery("EG-2027", CUI));

        assertThat(result).extracting(ConsultarSolicitudesResult::estado)
                .containsExactly("COMPENSANDO", "INICIADA");
        assertThat(result).extracting(ConsultarSolicitudesResult::codigo)
                .containsExactly("sin-cupo", null);
    }

    @Test
    void listaLasEjecucionesSinExponerElCui() {
        ListarEjecucionesUseCase useCase = new ListarEjecucionesUseCase(elecciones, sagas);
        when(sagas.listar(1L, EstadoSaga.COMPENSANDO, PAGINA))
                .thenReturn(new Pagina<>(List.of(compensando()), 0, 20, 1));
        when(sagas.listar(1L, null, PAGINA))
                .thenReturn(new Pagina<>(List.of(iniciada()), 0, 20, 1));

        ListarEjecucionesResult compensando = useCase.ejecutar(
                new ListarEjecucionesQuery("EG-2027", "COMPENSANDO", PAGINA)).contenido().getFirst();
        assertThat(compensando.id()).isEqualTo(SAGA_ID);
        assertThat(compensando.ciudadano()).isEqualTo("*********0101");
        assertThat(compensando.codigo()).isEqualTo("sin-cupo");
        assertThat(compensando.pasos()).hasSize(3);

        ListarEjecucionesResult iniciada = useCase.ejecutar(
                new ListarEjecucionesQuery("EG-2027", null, PAGINA)).contenido().getFirst();
        assertThat(iniciada.codigo()).isNull();
        assertThat(iniciada.motivo()).isNull();
    }

    @Test
    void listaElPadronConSusFiltros() {
        when(padron.listar(1L, new FiltroPadron("01", "0101", "C-1", "M-2"), PAGINA))
                .thenReturn(new Pagina<>(List.of(empadronamiento(3L)), 0, 20, 1));

        ListarPadronResult result = new ListarPadronUseCase(elecciones, padron)
                .ejecutar(new ListarPadronQuery("EG-2027", "01", "0101", "C-1", "M-2", PAGINA))
                .contenido().getFirst();

        assertThat(result).isEqualTo(
                new ListarPadronResult(CUI.valor(), "01", "0101", "C-1", "M-2", AHORA));
    }
}
