package com.luisbaquiax.votingservice.modules.voting.usecases.publicarresultados.application;

import com.luisbaquiax.electionsgt.eventos.mensajeria.publicacion.RegistroOutbox;
import com.luisbaquiax.votingservice.modules.voting.application.api.events.ResultadosDefinitivosPublicados;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IResultadoRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.ScrutinyNotAvailableException;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.votingservice.modules.voting.usecases.helpers.BuscadorEleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
@RequiredArgsConstructor
public class PublicarResultadosUseCase {

    private final BuscadorEleccion elecciones;
    private final IResultadoRepository resultados;
    private final RegistroOutbox outbox;
    private final Clock reloj;

    /**
     * Los definitivos y su evento se guardan juntos. AdminElectoralService lleva la elección a
     * PUBLICADA al recibirlo, instantes después.
     */
    @Transactional
    public PublicarResultadosResult ejecutar(PublicarResultadosCommand command) {
        EleccionReferencia eleccion = elecciones.buscar(command.eleccion());
        Publicacion nueva = resultados.bloquear(eleccion.id())
                .orElseThrow(ScrutinyNotAvailableException::new)
                .publicar(command.destino(), reloj.instant());
        resultados.actualizar(nueva);
        if (command.destino() == EstadoPublicacion.DEFINITIVO)
            outbox.registrar(
                    ResultadosDefinitivosPublicados.TIPO,
                    eleccion.id(),
                    nueva.definitivaEn(),
                    new ResultadosDefinitivosPublicados(eleccion.id(), nueva.definitivaEn()));
        return PublicarResultadosResult.desde(command.eleccion(), nueva);
    }
}
