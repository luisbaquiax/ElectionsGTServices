package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.SobreEvento;
import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.electionsgt.eventos.mensajeria.consumo.ManejadorEvento;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Origen;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarcandidatura.application.NotificarCandidaturaCommand;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarcandidatura.application.NotificarCandidaturaUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
class CandidaturaEnviadaManejador implements ManejadorEvento<CandidaturaEnviada> {

    private final NotificarCandidaturaUseCase notificarCandidatura;

    @Override
    public TipoEvento<CandidaturaEnviada> tipo() {
        return CandidaturaEnviada.TIPO;
    }

    @Override
    public void manejar(SobreEvento<CandidaturaEnviada> evento) {
        log.info("Evento {} recibido: {}", tipo().nombre(), evento.idEvento());
        CandidaturaEnviada datos = evento.datos();
        notificarCandidatura.ejecutar(new NotificarCandidaturaCommand(
                new Origen(evento.idEvento(), evento.traceId()),
                datos.candidaturaId(),
                datos.nombre(),
                datos.cargo(),
                datos.municipio(),
                datos.representante(),
                datos.anterior(),
                datos.enviadaEn()));
    }
}
