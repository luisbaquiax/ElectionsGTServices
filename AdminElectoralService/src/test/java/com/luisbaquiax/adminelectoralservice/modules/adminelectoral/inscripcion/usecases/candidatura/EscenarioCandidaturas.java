package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.validators.ValidadorCiudadano;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.helpers.DetalleCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaCandidatoNoRepresentante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaCandidatoUnico;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaCargoDisponible;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaMunicipioConCentros;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaMunicipioSegunCargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaPartidoPostulante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.validators.ReglaPlazoCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.ICiudadanoLookup;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Partido 5 aprobado, municipio 0101 con centros y un candidato elegible en RENAP.
 * Las reglas son las reales; los repositorios, simulados.
 */
public class EscenarioCandidaturas {

    public static final Cui CANDIDATO = new Cui("2000000000101");

    public final EscenarioSolicitudes e = new EscenarioSolicitudes();
    public final ICandidaturaRepository candidaturas = mock(ICandidaturaRepository.class);
    public final ICentroRepository centros = mock(ICentroRepository.class);
    public final ICiudadanoLookup ciudadanos = mock(ICiudadanoLookup.class);
    public final ValidadorCiudadano validadorCiudadano = new ValidadorCiudadano(ciudadanos);
    public final DetalleCandidaturas detalle =
            new DetalleCandidaturas(e.elecciones, e.partidos, e.revisiones);
    public final ReglaMunicipioSegunCargo municipioSegunCargo = new ReglaMunicipioSegunCargo();
    public final ReglaPlazoCandidaturas plazo = new ReglaPlazoCandidaturas(e.reloj);
    public final ReglaPartidoPostulante partidoPostulante = new ReglaPartidoPostulante(e.partidos);
    public final ReglaCandidatoNoRepresentante noRepresentante =
            new ReglaCandidatoNoRepresentante();
    public final ReglaMunicipioConCentros municipioConCentros =
            new ReglaMunicipioConCentros(centros);
    public final ReglaCandidatoUnico candidatoUnico = new ReglaCandidatoUnico(candidaturas);
    public final ReglaCargoDisponible cargoDisponible = new ReglaCargoDisponible(candidaturas);

    public EscenarioCandidaturas() {
        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.APROBADO));
        when(centros.municipiosConCentros(1)).thenReturn(Set.of("0101"));
        when(ciudadanos.buscarPorCui(CANDIDATO)).thenReturn(Optional.of(new CiudadanoResumen(
                CANDIDATO, "Ana Lucía", "Pérez", LocalDate.of(1980, 1, 1), "09", "0901", true)));
        when(candidaturas.guardar(any())).thenAnswer(llamada -> conId(llamada.getArgument(0)));
    }

    /** La candidatura 9 del partido 5, con fotografía 30 y documento 40. */
    public Candidatura existe(EstadoSolicitud estado) {
        Candidatura candidatura = candidatura(9L, estado);
        when(candidaturas.buscar(9)).thenReturn(Optional.of(candidatura));
        return candidatura;
    }

    public static Candidatura candidatura(Long id, EstadoSolicitud estado) {
        return new Candidatura(
                id,
                1,
                5,
                CANDIDATO,
                "Ana",
                Cargo.ALCALDIA,
                "0101",
                30,
                40,
                estado,
                4,
                EscenarioSolicitudes.AHORA,
                EscenarioSolicitudes.AHORA);
    }

    private static Candidatura conId(Candidatura candidatura) {
        return candidatura.id() != null ? candidatura : new Candidatura(
                9L,
                candidatura.eleccionId(),
                candidatura.partidoId(),
                candidatura.ciudadano(),
                candidatura.nombre(),
                candidatura.cargo(),
                candidatura.municipio(),
                candidatura.fotografiaId(),
                candidatura.documentoId(),
                candidatura.estado(),
                candidatura.version(),
                candidatura.creadaEn(),
                candidatura.actualizadaEn());
    }
}
