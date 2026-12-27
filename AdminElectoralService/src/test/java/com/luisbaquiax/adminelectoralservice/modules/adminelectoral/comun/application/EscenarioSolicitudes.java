package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application;

import com.luisbaquiax.electionsgt.eventos.mensajeria.publicacion.RegistroOutbox;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.DatosElectorales;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IRevisionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivosSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivoSubido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.RegistroRevision;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.files.application.api.IArchivoStorage;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ElectionsException;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Dobles y datos comunes de las pruebas de partidos y candidaturas. */
public class EscenarioSolicitudes {

    public static final Instant AHORA = Instant.parse("2027-01-15T06:00:00Z");
    public static final Cui REPRESENTANTE = new Cui("1000000000101");
    public static final Solicitante CIUDADANO = new Solicitante(7, REPRESENTANTE, false);
    public static final Solicitante OTRO =
            new Solicitante(8, new Cui("1000000000202"), false);
    public static final Solicitante REVISOR = new Solicitante(2, null, true);
    public static final ArchivoSubido IMAGEN = new ArchivoSubido("a.png", new byte[]{1});
    public static final ArchivoSubido DOCUMENTO = new ArchivoSubido("a.pdf", new byte[]{2});

    public final IEleccionRepository elecciones = mock(IEleccionRepository.class);
    public final IPartidoRepository partidos = mock(IPartidoRepository.class);
    public final IRevisionRepository revisiones = mock(IRevisionRepository.class);
    public final IArchivoStorage almacenamiento = mock(IArchivoStorage.class);
    public final RegistroOutbox outbox = mock(RegistroOutbox.class);
    public final ArchivosSolicitud archivos = new ArchivosSolicitud(almacenamiento);
    public final RegistroRevision registro = new RegistroRevision(revisiones, outbox);
    public final TransactionTemplate transaccion =
            new TransactionTemplate(mock(PlatformTransactionManager.class));
    public final Clock reloj = Clock.fixed(AHORA, ZoneOffset.UTC);

    public EscenarioSolicitudes() {
        eleccionEn(EstadoEleccion.CONFIGURACION);
        when(almacenamiento.guardar(any())).thenReturn(100L, 200L);
        when(partidos.guardar(any())).thenAnswer(llamada -> conId(llamada.getArgument(0)));
    }

    public void eleccionEn(EstadoEleccion estado) {
        Optional<Eleccion> eleccion = Optional.of(eleccion(estado));
        when(elecciones.buscar("E-1")).thenReturn(eleccion);
        when(elecciones.buscarPorId(1)).thenReturn(eleccion);
        bloqueadaEn(estado);
    }

    /** El estado que se lee dentro de la transacción. */
    public void bloqueadaEn(EstadoEleccion estado) {
        Optional<Eleccion> eleccion = Optional.of(eleccion(estado));
        when(elecciones.bloquearCompartida("E-1")).thenReturn(eleccion);
        when(elecciones.bloquearCompartidaPorId(1)).thenReturn(eleccion);
    }

    public static Partido partido(EstadoSolicitud estado) {
        return new Partido(
                5L,
                1,
                "Partido",
                "PAR",
                "55500001",
                REPRESENTANTE,
                10,
                20,
                estado,
                3,
                AHORA,
                AHORA);
    }

    public void existe(Partido partido) {
        when(partidos.buscar(partido.id())).thenReturn(Optional.of(partido));
        when(partidos.buscarTodos(List.of(partido.id()))).thenReturn(List.of(partido));
        when(partidos.buscarActivoDe(1, partido.representante()))
                .thenReturn(Optional.of(partido));
    }

    public static void fallaCon(String codigo, ThrowingCallable operacion) {
        assertThatThrownBy(operacion).isInstanceOfSatisfying(
                ElectionsException.class,
                error -> assertThat(error.getCode()).isEqualTo(codigo));
    }

    private static Partido conId(Partido partido) {
        return partido.id() != null ? partido : new Partido(
                5L,
                partido.eleccionId(),
                partido.nombre(),
                partido.siglas(),
                partido.telefono(),
                partido.representante(),
                partido.logotipoId(),
                partido.documentacionId(),
                partido.estado(),
                partido.version(),
                partido.creadoEn(),
                partido.actualizadoEn());
    }

    private static Eleccion eleccion(EstadoEleccion estado) {
        return new Eleccion(
                1L,
                "E-1",
                "Elección",
                DatosElectorales.calendario(),
                estado,
                0,
                AHORA,
                AHORA);
    }
}
