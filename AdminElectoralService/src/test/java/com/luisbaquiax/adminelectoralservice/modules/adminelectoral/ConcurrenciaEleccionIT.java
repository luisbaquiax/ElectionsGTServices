package com.luisbaquiax.adminelectoralservice.modules.adminelectoral;

import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import com.luisbaquiax.electionsgt.eventos.mensajeria.publicacion.RegistroOutbox;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.marcarpublicada.application.MarcarPublicadaUseCase;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.marcarpublicada.application.MarcarPublicadaCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.DepartamentoResumen;
import com.luisbaquiax.adminelectoralservice.TestcontainersConfiguration;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.crear.application.CrearCentroCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.crear.application.CrearCentroUseCase;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.eliminar.application.EliminarCentroCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.eliminar.application.EliminarCentroUseCase;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.cambiarestado.application.CambiarEstadoCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.cambiarestado.application.CambiarEstadoUseCase;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.crear.application.CrearEleccionUseCase;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.ITerritorioLookup;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.MunicipioResumen;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class ConcurrenciaEleccionIT {

    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private TransactionTemplate transaccion;
    @Autowired
    private CrearEleccionUseCase crearEleccion;
    @Autowired
    private CrearCentroUseCase crearCentro;
    @Autowired
    private EliminarCentroUseCase eliminarCentro;
    @Autowired
    private CambiarEstadoUseCase cambiarEstado;
    @Autowired
    private IEleccionRepository elecciones;
    @Autowired
    private MarcarPublicadaUseCase marcarPublicada;
    @MockitoSpyBean
    private RegistroOutbox outbox;
    @MockitoBean
    private ITerritorioLookup territorios;

    @BeforeEach
    void preparar() {
        DatosElectorales.limpiar(jdbc);
        when(territorios.listarDepartamentos()).thenReturn(List.of(
                new DepartamentoResumen("01", "Guatemala"),
                new DepartamentoResumen("09", "Quetzaltenango")));
        when(territorios.buscarMunicipio("0101"))
                .thenReturn(Optional.of(new MunicipioResumen("0101", "Guatemala", "01")));
    }

    @Test
    void dosCreacionesSimultaneasDejanUnaEleccion() throws Exception {
        List<String> errores = aLaVez(
                () -> crear("E-1"),
                () -> crear("E-2"));

        assertThat(errores).containsExactly("eleccion-en-curso");
        assertThat(contar("adminelectoral.election")).isEqualTo(1);
    }

    @Test
    void dosBajasSimultaneasConservanUnCentro() throws Exception {
        crear(DatosElectorales.CODIGO);
        for (String centro : List.of("C-1", "C-2"))
            crearCentro.ejecutar(new CrearCentroCommand(
                    DatosElectorales.CODIGO, centro, "Centro", "Parque", "01", "0101"));
        DatosElectorales.candidatura(jdbc, "0101", "PENDIENTE");

        List<String> errores = aLaVez(
                () -> eliminar("C-1"),
                () -> eliminar("C-2"));

        assertThat(errores).containsExactly("centro-requerido");
        assertThat(contar("adminelectoral.polling_center")).isEqualTo(1);
    }

    @Test
    void siNoSeGuardaElEventoLaEleccionSigueAbierta() {
        crear(DatosElectorales.CODIGO);
        jdbc.update("""
                update adminelectoral.election
                set status = 'ABIERTA',
                    party_registration_deadline = '2020-01-01',
                    candidacy_registration_deadline = '2020-01-02',
                    voter_registration_deadline = '2020-01-03',
                    voting_start = '2020-01-04',
                    voting_end = '2020-01-05'
                """);

        doThrow(new IllegalStateException("fallo del outbox"))
                .when(outbox).registrar(any(), any(), any(), any());

        assertThatThrownBy(() -> cambiarEstado.ejecutar(
                new CambiarEstadoCommand(DatosElectorales.CODIGO, EstadoEleccion.CERRADA)))
                .hasMessage("fallo del outbox");

        assertThat(elecciones.buscar(DatosElectorales.CODIGO).orElseThrow().estado())
                .isEqualTo(EstadoEleccion.ABIERTA);
    }

    @Test
    void elBloqueoCompartidoImpideCambiarElEstado() {
        crear(DatosElectorales.CODIGO);

        transaccion.executeWithoutResult(estado -> {
            elecciones.bloquearCompartida(DatosElectorales.CODIGO);

            assertThat(filasBloqueablesDesdeOtraConexion("for share")).isEqualTo(1);
            assertThat(filasBloqueablesDesdeOtraConexion("for no key update")).isZero();
        });
    }

    @Test
    void soloPublicaUnaEleccionCerrada() {
        crear(DatosElectorales.CODIGO);
        long id = elecciones.buscar(DatosElectorales.CODIGO).orElseThrow().id();

        assertThatThrownBy(() -> marcarPublicada.ejecutar(new MarcarPublicadaCommand(id)))
                .isInstanceOf(ConflictException.class);

        jdbc.update("update adminelectoral.election set status = 'CERRADA'");
        marcarPublicada.ejecutar(new MarcarPublicadaCommand(id));
        marcarPublicada.ejecutar(new MarcarPublicadaCommand(id));

        assertThat(elecciones.buscarPorId(id).orElseThrow().estado())
                .isEqualTo(EstadoEleccion.PUBLICADA);
    }

    private int filasBloqueablesDesdeOtraConexion(String bloqueo) {
        try (ExecutorService hilo = Executors.newSingleThreadExecutor()) {
            return hilo.submit(() -> jdbc.queryForList(
                    "select id from adminelectoral.election " + bloqueo + " skip locked",
                    Long.class).size()).get();
        } catch (InterruptedException | ExecutionException ex) {
            throw new IllegalStateException(ex);
        }
    }

    /** Ejecuta ambas operaciones a la vez y devuelve los códigos de las que fallaron. */
    private static List<String> aLaVez(Runnable una, Runnable otra) throws Exception {
        CyclicBarrier salida = new CyclicBarrier(2);
        List<String> errores = new ArrayList<>();
        try (ExecutorService hilos = Executors.newFixedThreadPool(2)) {
            List<Future<String>> resultados = new ArrayList<>();
            for (Runnable operacion : List.of(una, otra))
                resultados.add(hilos.submit(() -> {
                    salida.await();
                    try {
                        operacion.run();
                        return null;
                    } catch (ConflictException ex) {
                        return ex.getCode();
                    }
                }));
            for (Future<String> resultado : resultados)
                if (resultado.get() != null)
                    errores.add(resultado.get());
        }
        return errores;
    }

    private void crear(String codigo) {
        crearEleccion.ejecutar(DatosElectorales.crearEleccion(codigo));
    }

    private void eliminar(String centro) {
        eliminarCentro.ejecutar(new EliminarCentroCommand(DatosElectorales.CODIGO, centro));
    }

    private long contar(String tabla) {
        return jdbc.queryForObject("select count(*) from " + tabla, Long.class);
    }
}
