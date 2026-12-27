package com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.http;

import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.ICiudadanoLookup;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Optional;

/**
 * Consulta ciudadanos en RENAP.
 */
@RequiredArgsConstructor
public class RenapCiudadanoAdapter implements ICiudadanoLookup {

    private static final HttpMethod QUERY = HttpMethod.valueOf("QUERY");

    private final RenapCliente renap;

    /**
     * Usa QUERY para que el CUI viaje en el cuerpo y no quede en URL ni logs de acceso.
     */
    @Override
    public Optional<CiudadanoResumen> buscarPorCui(Cui cui) {
        CitizenPage pagina = renap.consultar(
                cliente -> cliente.method(QUERY)
                        .uri("/v1/citizens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(new CitizenSearchRequest(cui.valor(), 0, 1)),
                CitizenPage.class);
        return interpretar(cui, pagina);
    }

    private static Optional<CiudadanoResumen> interpretar(Cui cui, CitizenPage pagina) {
        if (pagina == null || pagina.content() == null)
            throw RenapCliente.respuestaInvalida();

        List<CitizenPage.Citizen> ciudadanos = pagina.content();
        if (ciudadanos.isEmpty())
            return Optional.empty();

        CitizenPage.Citizen ciudadano = ciudadanos.getFirst();
        if (ciudadano == null || !ciudadano.completo() || !ciudadano.cui().equals(cui.valor()))
            throw RenapCliente.respuestaInvalida();

        return Optional.of(new CiudadanoResumen(
                cui,
                ciudadano.firstNames(),
                ciudadano.lastNames(),
                ciudadano.birthDate(),
                ciudadano.departmentCode(),
                ciudadano.municipalityCode(),
                ciudadano.enabled()));
    }
}
