package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro;

import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.DepartamentoResumen;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Territorio;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.readmodel.CentroConOcupacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.validators.ReglaMunicipioConCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.validators.ReglaMunicipioExistente;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.DatosElectorales;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaConsulta;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.ITerritorioLookup;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.MunicipioResumen;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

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

/** Elección E-1 en configuración con el centro C-1 en el municipio 0101. */
public class EscenarioCentros {

    public static final Instant AHORA = Instant.parse("2027-01-01T06:00:00Z");
    public static final Centro CENTRO = new Centro(
            5L, 1, "C-1", "Centro", "Parque",
            new Territorio("01", "Guatemala", "0101", "Guatemala"),
            AHORA);

    public final ITerritorioLookup territorios = mock(ITerritorioLookup.class);
    public final IEleccionRepository elecciones = mock(IEleccionRepository.class);
    public final ICentroRepository centros = mock(ICentroRepository.class);
    public final ICandidaturaConsulta candidaturas = mock(ICandidaturaConsulta.class);
    public final Clock reloj = Clock.fixed(AHORA, ZoneOffset.UTC);
    public final ReglaMunicipioExistente municipioExistente =
            new ReglaMunicipioExistente(territorios);
    public final ReglaMunicipioConCandidaturas municipioConCandidaturas =
            new ReglaMunicipioConCandidaturas(centros, candidaturas);

    public EscenarioCentros() {
        when(elecciones.bloquear("E-1")).thenReturn(Optional.of(new Eleccion(
                1L,
                "E-1",
                "Elección",
                DatosElectorales.calendario(),
                EstadoEleccion.CONFIGURACION,
                0,
                AHORA,
                AHORA)));
        when(centros.buscar(1, "C-1")).thenReturn(Optional.of(CENTRO));
        when(centros.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));
        when(centros.buscarConOcupacion(1, "C-1"))
                .thenReturn(Optional.of(new CentroConOcupacion(CENTRO, 0, 0, 0)));
        when(territorios.listarDepartamentos()).thenReturn(List.of(
                new DepartamentoResumen("01", "Guatemala"),
                new DepartamentoResumen("09", "Quetzaltenango")));
        when(territorios.buscarMunicipio("0901"))
                .thenReturn(Optional.of(new MunicipioResumen("0901", "Quetzaltenango", "09")));
        when(territorios.buscarMunicipio("0101"))
                .thenReturn(Optional.of(new MunicipioResumen("0101", "Guatemala", "01")));
    }

    public static void exigeCentro(Runnable operacion) {
        assertThatThrownBy(operacion::run)
                .isInstanceOfSatisfying(ConflictException.class, error ->
                        assertThat(error.getCode()).isEqualTo("centro-requerido"));
    }
}
