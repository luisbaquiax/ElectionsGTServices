package com.luisbaquiax.votingservice.modules.voting.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.SobreEvento;
import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.electionsgt.eventos.mensajeria.consumo.ManejadorEvento;
import com.luisbaquiax.votingservice.modules.voting.domain.models.CandidaturaReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Municipio;
import com.luisbaquiax.votingservice.modules.voting.usecases.registrareleccion.application.RegistrarEleccionCommand;
import com.luisbaquiax.votingservice.modules.voting.usecases.registrareleccion.application.RegistrarEleccionUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class EleccionProgramadaManejador implements ManejadorEvento<EleccionProgramada> {

    private final RegistrarEleccionUseCase registrarEleccion;

    @Override
    public TipoEvento<EleccionProgramada> tipo() {
        return EleccionProgramada.TIPO;
    }

    @Override
    public void manejar(SobreEvento<EleccionProgramada> evento) {
        EleccionProgramada datos = evento.datos();
        registrarEleccion.ejecutar(new RegistrarEleccionCommand(
                datos.eleccionId(),
                datos.codigo(),
                datos.nombre(),
                datos.inicioJornada(),
                datos.cierreJornada(),
                datos.candidaturas().stream()
                        .map(EleccionProgramadaManejador::candidatura)
                        .toList(),
                datos.municipios().stream()
                        .map(EleccionProgramadaManejador::municipio)
                        .toList()));
    }

    private static CandidaturaReferencia candidatura(EleccionProgramada.Candidatura datos) {
        return new CandidaturaReferencia(
                datos.id(),
                datos.cargo(),
                datos.municipio(),
                datos.nombre(),
                datos.partido(),
                datos.siglas(),
                datos.fotografiaId());
    }

    private static Municipio municipio(EleccionProgramada.MunicipioConCentros datos) {
        return new Municipio(
                datos.codigo(),
                datos.nombre(),
                datos.departamento(),
                datos.nombreDepartamento());
    }
}
