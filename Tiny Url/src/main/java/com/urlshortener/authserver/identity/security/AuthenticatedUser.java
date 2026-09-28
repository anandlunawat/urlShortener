package com.urlshortener.authserver.identity.security;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public record AuthenticatedUser(
    UUID userId,
    String userName,
    String passwordHash,
    boolean enabled,
    boolean accountNonLocked,
    List<GrantedAuthority> authorities
) implements UserDetails {

    public AuthenticatedUser {
        authorities = new ArrayList<>(authorities);
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public String getUsername() {
        return userName;
    }

    @Override
    public Collection <? extends GrantedAuthority> getAuthorities() {
        return new ArrayList<>(authorities);
    }
    
}
