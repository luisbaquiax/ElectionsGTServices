package com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.http;

import com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.config.PropiedadesRenap;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.converter.FormHttpMessageConverter;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.ClientCredentialsOAuth2AuthorizedClientProvider;
import org.springframework.security.oauth2.client.InMemoryOAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.endpoint.RestClientClientCredentialsTokenResponseClient;
import org.springframework.security.oauth2.client.http.OAuth2ErrorResponseErrorHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.http.converter.OAuth2AccessTokenResponseHttpMessageConverter;
import org.springframework.web.client.RestClient;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Token OAuth 2.0 hacia RENAP. Spring lo conserva en memoria y lo renueva un minuto
 * antes de vencer; el candado evita que varias peticiones lo renueven a la vez.
 */
public class RenapTokenProvider {

    private static final String REGISTRO = "renap";
    private static final String PRINCIPAL = "electionsgt";

    private final ReentrantLock candado = new ReentrantLock();
    private final InMemoryOAuth2AuthorizedClientService tokens;
    private final AuthorizedClientServiceOAuth2AuthorizedClientManager gestor;

    public RenapTokenProvider(
            PropiedadesRenap propiedades,
            ClientHttpRequestFactory fabrica) {

        ClientRegistration registro = ClientRegistration.withRegistrationId(REGISTRO)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .clientId(propiedades.clientId())
                .clientSecret(propiedades.clientSecret())
                .tokenUri(propiedades.url() + "/oauth2/token")
                .scope("citizens:read", "territories:read")
                .build();
        InMemoryClientRegistrationRepository registros =
                new InMemoryClientRegistrationRepository(registro);

        tokens = new InMemoryOAuth2AuthorizedClientService(registros);
        gestor = new AuthorizedClientServiceOAuth2AuthorizedClientManager(registros, tokens);
        gestor.setAuthorizedClientProvider(proveedor(fabrica));
    }

    String obtener() throws InterruptedException {
        OAuth2AuthorizeRequest solicitud = OAuth2AuthorizeRequest
                .withClientRegistrationId(REGISTRO)
                .principal(PRINCIPAL)
                .build();
        candado.lockInterruptibly();
        try {
            OAuth2AuthorizedClient autorizado = gestor.authorize(solicitud);
            if (autorizado == null)
                throw new IllegalStateException("No se obtuvo un token de RENAP");
            return autorizado.getAccessToken().getTokenValue();
        } finally {
            candado.unlock();
        }
    }

    /** Olvida un token que RENAP rechazó, para pedir otro en la siguiente consulta. */
    void descartar() {
        tokens.removeAuthorizedClient(REGISTRO, PRINCIPAL);
    }

    private static ClientCredentialsOAuth2AuthorizedClientProvider proveedor(
            ClientHttpRequestFactory fabrica) {

        RestClient clienteOAuth = RestClient.builder()
                .requestFactory(fabrica)
                .configureMessageConverters(conversores -> conversores
                        .addCustomConverter(new FormHttpMessageConverter())
                        .addCustomConverter(new OAuth2AccessTokenResponseHttpMessageConverter()))
                .defaultStatusHandler(new OAuth2ErrorResponseErrorHandler())
                .build();
        RestClientClientCredentialsTokenResponseClient clienteToken =
                new RestClientClientCredentialsTokenResponseClient();
        clienteToken.setRestClient(clienteOAuth);

        ClientCredentialsOAuth2AuthorizedClientProvider proveedor =
                new ClientCredentialsOAuth2AuthorizedClientProvider();
        proveedor.setAccessTokenResponseClient(clienteToken);
        return proveedor;
    }
}
