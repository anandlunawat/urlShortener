package com.urlshortener.authserver.oauthclient.bootstrap;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.security.bootstrap-clients")
public record LocalOAuthClientBootstrapProperties(
        boolean enabled,
        @Valid SpaClient spa,
        @Valid BffClient bff
) {

    public record SpaClient(
            @NotBlank String clientId,
            @NotBlank String clientName,
            @NotBlank String redirectUri,
            @NotBlank String postLogoutRedirectUri
    ) {
    }

    public record BffClient(
            @NotBlank String clientId,
            @NotBlank String clientName,
            @NotBlank String clientSecret,
            @NotBlank String redirectUri,
            @NotBlank String postLogoutRedirectUri
    ) {
    }
}
