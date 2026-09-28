package com.urlshortener.authserver.oauthclient.bootstrap;

import java.time.Duration;
import java.util.UUID;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;

@Configuration(proxyBeanMethods = false)
@Profile("local")
@EnableConfigurationProperties(LocalOAuthClientBootstrapProperties.class)
public class LocalOAuthClientBootstrapConfiguration {

    @Bean
    CommandLineRunner registerLocalOAuthClients(
            RegisteredClientRepository registeredClientRepository,
            PasswordEncoder passwordEncoder,
            LocalOAuthClientBootstrapProperties properties
    ) {
        return arguments -> {
            if (!properties.enabled()) {
                return;
            }

            registerSpaClientIfMissing(
                    registeredClientRepository,
                    properties.spa()
            );

            registerBffClientIfMissing(
                    registeredClientRepository,
                    passwordEncoder,
                    properties.bff()
            );
        };
    }

    private void registerSpaClientIfMissing(
            RegisteredClientRepository repository,
            LocalOAuthClientBootstrapProperties.SpaClient client
    ) {
        if (repository.findByClientId(client.clientId()) != null) {
            return;
        }

        RegisteredClient spaClient = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId(client.clientId())
                .clientName(client.clientName())
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri(client.redirectUri())
                .postLogoutRedirectUri(client.postLogoutRedirectUri())
                .scope(OidcScopes.OPENID)
                .scope(OidcScopes.PROFILE)
                .scope("account:read")
                .clientSettings(ClientSettings.builder()
                        .requireProofKey(true)
                        .requireAuthorizationConsent(true)
                        .build())
                .tokenSettings(accessTokenSettings())
                .build();

        repository.save(spaClient);
    }

    private void registerBffClientIfMissing(
            RegisteredClientRepository repository,
            PasswordEncoder passwordEncoder,
            LocalOAuthClientBootstrapProperties.BffClient client
    ) {
        if (repository.findByClientId(client.clientId()) != null) {
            return;
        }

        RegisteredClient bffClient = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId(client.clientId())
                .clientSecret(passwordEncoder.encode(client.clientSecret()))
                .clientName(client.clientName())
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri(client.redirectUri())
                .postLogoutRedirectUri(client.postLogoutRedirectUri())
                .scope(OidcScopes.OPENID)
                .scope(OidcScopes.PROFILE)
                .scope("account:read")
                .scope("account:write")
                .scope("order:read")
                .clientSettings(ClientSettings.builder()
                        .requireProofKey(true)
                        .requireAuthorizationConsent(true)
                        .build())
                .build();

        repository.save(bffClient);
    }

    private TokenSettings accessTokenSettings() {
        return TokenSettings.builder()
                .accessTokenFormat(OAuth2TokenFormat.SELF_CONTAINED)
                .accessTokenTimeToLive(Duration.ofMinutes(5))
                .build();
    }       

}