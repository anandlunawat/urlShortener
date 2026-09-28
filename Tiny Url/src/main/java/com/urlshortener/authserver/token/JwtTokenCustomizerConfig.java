package com.urlshortener.authserver.token;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.urlshortener.authserver.identity.security.AuthenticatedUser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

@Configuration(proxyBeanMethods = false)
public class JwtTokenCustomizerConfig {

    @Bean
    OAuth2TokenCustomizer<JwtEncodingContext> jwtTokenCustomizer(
            AccessTokenAudienceResolver audienceResolver
    ) {
        return context -> {
            if (!OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {
                return;
            }

            Instant issuedAt = Instant.now();

            Set<String> authorizedScopes = context.getAuthorizedScopes();
            Set<String> audiences = audienceResolver.resolve(authorizedScopes);

            context.getJwsHeader().type("JWT");

            context.getClaims()
                    .issuer(context.getAuthorizationServerContext().getIssuer())
                    .subject(resolveSubject(context.getPrincipal()))
                    .issuedAt(issuedAt)
                    .expiresAt(
                            issuedAt.plus(
                                    context.getRegisteredClient()
                                            .getTokenSettings()
                                            .getAccessTokenTimeToLive()
                            )
                    )
                    .id(UUID.randomUUID().toString())
                    .claim("scope", authorizedScopes.stream()
                            .sorted()
                            .reduce((left, right) -> left + " " + right)
                            .orElse(""))
                    .claim("roles", resolveRoles(context.getPrincipal()));

            if (!audiences.isEmpty()) {
                context.getClaims().audience(
                        audiences.stream().sorted().toList()
                );
            }
        };
    }

    private String resolveSubject(Authentication authentication) {
        Object principal = authentication.getPrincipal();

        if (principal instanceof AuthenticatedUser authenticatedUser) {
            return authenticatedUser.userId().toString();
        }

        return authentication.getName();
    }

    private List<String> resolveRoles(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring("ROLE_".length()))
                .distinct()
                .sorted(Comparator.naturalOrder())
                .toList();
    }
}
