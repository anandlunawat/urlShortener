package com.urlshortener.authserver.config;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS)
@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthenticatedUserMixin {
    @JsonCreator
    AuthenticatedUserMixin(
        @JsonProperty("userId") UUID userId,
        @JsonProperty("username") String username,
        @JsonProperty("passwordHash") String passwordHash,
        @JsonProperty("enabled") boolean enabled,
        @JsonProperty("accountNonLocked") boolean accountNonLocked,
        @JsonProperty("authorities") List<GrantedAuthority> authorities
    ) {

    }
}
