package com.urlshortener.authserver.config;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(SigningKeyProperties.class)
public class LocalJwkConfig {
    
    @Bean
    JWKSource<SecurityContext> jwkSource(
        SigningKeyProperties signingKeyProperties,
        PemRsaKeyLoader pemRsaKeyLoader
    ) {
   RSAPrivateKey privateKey =
                pemRsaKeyLoader.loadPrivateKey(signingKeyProperties.privateKeyPath());

        RSAPublicKey publicKey =
                pemRsaKeyLoader.loadPublicKey(signingKeyProperties.publicKeyPath());

        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyUse(KeyUse.SIGNATURE)
                .algorithm(JWSAlgorithm.RS256)
                .keyID(signingKeyProperties.keyId())
                .build();

        return new ImmutableJWKSet<>(new JWKSet(rsaKey));
    }

}
