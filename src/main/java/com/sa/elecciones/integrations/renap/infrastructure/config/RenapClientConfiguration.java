package com.sa.elecciones.integrations.renap.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import org.springframework.http.client.JdkClientHttpRequestFactory;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;

import org.springframework.security.oauth2.client.web.client.OAuth2ClientHttpRequestInterceptor;

import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;

import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import com.sa.elecciones.integrations.renap.infrastructure.client.RenapCitizenHttpClient;
import com.sa.elecciones.integrations.renap.infrastructure.client.RenapTerritoriesHttpClient;
import org.springframework.beans.factory.annotation.Qualifier;
import java.net.http.HttpClient;
import java.util.List;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(RenapProperties.class)
public class RenapClientConfiguration {

        /*
         * Identidad técnica de la aplicación.
         *
         * No se utilizará el usuario que inició sesión en nuestra aplicación.
         */
        private static final Authentication RENAP_PRINCIPAL = UsernamePasswordAuthenticationToken.authenticated(
                        "renap-service",
                        "N/A",
                        List.of());

        /*
         * Administrador OAuth2.
         *
         * Obtiene y administra tokens utilizando client_credentials.
         */
        @Bean
        public OAuth2AuthorizedClientManager renapAuthorizedClientManager(
                        ClientRegistrationRepository clientRegistrationRepository,
                        OAuth2AuthorizedClientService authorizedClientService) {

                var authorizedClientProvider = OAuth2AuthorizedClientProviderBuilder.builder()
                                .clientCredentials()
                                .build();

                var authorizedClientManager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(
                                clientRegistrationRepository,
                                authorizedClientService);

                authorizedClientManager.setAuthorizedClientProvider(
                                authorizedClientProvider);

                return authorizedClientManager;
        }

        /*
         * RestClient configurado para consumir RENAP.
         *
         * Agrega automáticamente:
         * Authorization: Bearer ACCESS_TOKEN
         */
        @Bean("renapRestClient")
        public RestClient renapRestClient(
                        RenapProperties properties,
                        OAuth2AuthorizedClientManager renapAuthorizedClientManager,
                        OAuth2AuthorizedClientService authorizedClientService) {

                var oauthInterceptor = new OAuth2ClientHttpRequestInterceptor(
                                renapAuthorizedClientManager);

                // Siempre utilizar el registro OAuth2 llamado "renap".
                oauthInterceptor.setClientRegistrationIdResolver(
                                request -> "renap");

                // Utilizar una identidad técnica compartida.
                oauthInterceptor.setPrincipalResolver(
                                request -> RENAP_PRINCIPAL);

                // Eliminar el token almacenado cuando RENAP responde 401 o 403.
                oauthInterceptor.setAuthorizationFailureHandler(
                                OAuth2ClientHttpRequestInterceptor
                                                .authorizationFailureHandler(
                                                                authorizedClientService));

                // Configuración de HTTP Client y timeouts.
                HttpClient httpClient = HttpClient.newBuilder()
                                .connectTimeout(properties.connectTimeout())
                                .build();

                JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);

                requestFactory.setReadTimeout(
                                properties.readTimeout());

                return RestClient.builder()
                                .baseUrl(properties.baseUrl())
                                .requestFactory(requestFactory)
                                .requestInterceptor(oauthInterceptor)
                                .build();
        }

        /*
         * Fábrica para generar los clientes HTTP declarativos.
         */
        @Bean
        public HttpServiceProxyFactory renapProxyFactory(
                        @Qualifier("renapRestClient") RestClient renapRestClient) {
                return HttpServiceProxyFactory
                                .builderFor(RestClientAdapter.create(renapRestClient))
                                .build();
        }

        /*
         * Cliente HTTP para ciudadanos.
         */
        @Bean
        public RenapCitizenHttpClient renapCitizenHttpClient(
                        @Qualifier("renapProxyFactory") HttpServiceProxyFactory renapProxyFactory) {
                return renapProxyFactory.createClient(
                                RenapCitizenHttpClient.class);
        }

        /*
         * Cliente HTTP para territorios.
         */
        @Bean
        public RenapTerritoriesHttpClient renapTerritoriesHttpClient(
                        @Qualifier("renapProxyFactory") HttpServiceProxyFactory renapProxyFactory) {
                return renapProxyFactory.createClient(
                                RenapTerritoriesHttpClient.class);
        }

}