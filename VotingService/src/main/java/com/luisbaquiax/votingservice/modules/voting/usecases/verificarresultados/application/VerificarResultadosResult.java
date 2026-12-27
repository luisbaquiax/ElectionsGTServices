package com.luisbaquiax.votingservice.modules.voting.usecases.verificarresultados.application;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.TotalAmbito;

/**
 * Totales para el administrador, sin votos por candidatura.
 *
 * @param coincide participaciones, papeletas y votos contados cuadran en todos los ámbitos
 */
public record VerificarResultadosResult(
        EstadoPublicacion estado,
        long participaciones,
        long papeletas,
        boolean coincide,
        Pagina<TotalAmbito> ambitos) {
}
