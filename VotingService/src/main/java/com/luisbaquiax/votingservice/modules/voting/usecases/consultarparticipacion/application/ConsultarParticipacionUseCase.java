package com.luisbaquiax.votingservice.modules.voting.usecases.consultarparticipacion.application;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IPadronRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IPapeletaRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.TurnoutNotAvailableException;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EmpadronadosMunicipio;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoEleccion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Nivel;
import com.luisbaquiax.votingservice.modules.voting.domain.models.ParticipacionAmbito;
import com.luisbaquiax.votingservice.modules.voting.usecases.helpers.BuscadorEleccion;
import com.luisbaquiax.votingservice.modules.voting.usecases.helpers.Paginacion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class ConsultarParticipacionUseCase {

    private final BuscadorEleccion elecciones;
    private final IPadronRepository padron;
    private final IPapeletaRepository papeletas;

    @Transactional(readOnly = true)
    public Pagina<ConsultarParticipacionResult> ejecutar(ConsultarParticipacionQuery query) {
        EleccionReferencia eleccion = elecciones.buscar(query.eleccion());
        if (eleccion.estado().compareTo(EstadoEleccion.ABIERTA) < 0)
            throw new TurnoutNotAvailableException();
        List<ParticipacionAmbito> ambitos = sumar(
                query.nivel(),
                padron.contarPorMunicipio(eleccion.id()),
                papeletas.contarPorMunicipio(eleccion.id()))
                .stream()
                .filter(ambito -> query.admite(ambito.departamento(), ambito.municipio()))
                .toList();
        return Paginacion.cortar(ambitos, query.pagina())
                .convertir(ConsultarParticipacionResult::desde);
    }

    /** Un elemento por ámbito, en orden de código. */
    private static Collection<ParticipacionAmbito> sumar(
            Nivel nivel,
            List<EmpadronadosMunicipio> municipios,
            Map<String, Long> votos) {

        Map<String, ParticipacionAmbito> ambitos = new TreeMap<>();
        for (EmpadronadosMunicipio fila : municipios) {
            ParticipacionAmbito vacio = switch (nivel) {
                case NACIONAL -> ambito(nivel, null, null);
                case DEPARTAMENTAL -> ambito(nivel, fila.departamento(), null);
                case MUNICIPAL -> ambito(nivel, fila.departamento(), fila.municipio());
            };
            String clave = vacio.departamento() + "-" + vacio.municipio();
            ambitos.put(clave, ambitos.getOrDefault(clave, vacio).sumar(
                    fila.empadronados(),
                    votos.getOrDefault(fila.municipio(), 0L)));
        }
        return ambitos.values();
    }

    private static ParticipacionAmbito ambito(
            Nivel nivel,
            String departamento,
            String municipio) {

        return new ParticipacionAmbito(nivel, departamento, municipio, 0, 0);
    }
}
