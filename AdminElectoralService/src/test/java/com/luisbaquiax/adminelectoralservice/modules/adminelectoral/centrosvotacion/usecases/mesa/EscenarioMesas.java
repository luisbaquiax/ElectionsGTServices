package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Territorio;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.helpers.UbicacionMesas;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.DatosElectorales;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;

import java.time.Instant;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Elección E-1 con el centro C-1 y su mesa M-1 de 10 lugares. */
public class EscenarioMesas {

    private static final Instant AHORA = Instant.parse("2027-01-01T06:00:00Z");

    public final IEleccionRepository elecciones = mock(IEleccionRepository.class);
    public final ICentroRepository centros = mock(ICentroRepository.class);
    public final IMesaRepository mesas = mock(IMesaRepository.class);
    public final UbicacionMesas ubicacion = new UbicacionMesas(elecciones, centros);

    public EscenarioMesas() {
        eleccionEn(EstadoEleccion.CONFIGURACION);
        when(centros.buscar(1, "C-1")).thenReturn(Optional.of(new Centro(
                5L,
                1,
                "C-1",
                "Centro",
                "Parque",
                new Territorio("01", "Guatemala", "0101", "Guatemala"),
                AHORA)));
        when(mesas.buscar(5, "M-1")).thenReturn(Optional.of(new Mesa(8L, 5, "M-1", 10, 0)));
        when(mesas.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));
    }

    public void eleccionEn(EstadoEleccion estado) {
        when(elecciones.bloquear("E-1")).thenReturn(Optional.of(new Eleccion(
                1L, "E-1", "Elección", DatosElectorales.calendario(), estado, 0, AHORA, AHORA)));
    }
}
