package com.urlshortener.authserver.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@Validated
@ConfigurationProperties(prefix = "app.security.signing-key")
public record SigningKeyProperties(
    @NotBlank String keyId,
    @NotBlank String privateKeyPath,
    @NotBlank String publicKeyPath,
    List<@Valid RetiredPublicKeyProperties> retiredPublicKeys
)  {
    public SigningKeyProperties {
        retiredPublicKeys = retiredPublicKeys == null
                ? List.of()
                : List.copyOf(retiredPublicKeys);
    }

    public record RetiredPublicKeyProperties(
            @NotBlank String keyId,
            @NotBlank String publicKeyPath
    ) {
    }
}
