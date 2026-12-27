package com.luisbaquiax.padronservice.modules.padron.usecases.consultarsolicitudes.application;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.IEleccionRepository;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.ISagaRepository;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EleccionReferencia;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Las solicitudes del propio ciudadano, para saber en qué terminó cada una. */
@Service
@RequiredArgsConstructor
public class ConsultarSolicitudesUseCase {

    private final IEleccionRepository elecciones;
    private final ISagaRepository sagas;

    @Transactional(readOnly = true)
    public List<ConsultarSolicitudesResult> ejecutar(ConsultarSolicitudesQuery query) {
        EleccionReferencia eleccion = elecciones.buscar(query.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        return sagas.listarDelCiudadano(eleccion.id(), query.ciudadano()).stream()
                .map(ConsultarSolicitudesResult::desde)
                .toList();
    }
}
