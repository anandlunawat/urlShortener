package com.urlshortener.authserver.identity.security;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.urlshortener.authserver.identity.persistence.UserEntity;
import com.urlshortener.authserver.identity.persistence.UserRepository;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    DatabaseUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity userEntity = userRepository.findByUsernameIgnoreCase(username).orElseThrow(()-> new UsernameNotFoundException("Invalid username or password"));
        List<GrantedAuthority> authorities = new ArrayList<>(userEntity.getRoles().stream().map(role -> new SimpleGrantedAuthority("ROLE_"+role.getCode())).toList());
        return new AuthenticatedUser(
            userEntity.getId(),
            userEntity.getUsername(),
            userEntity.getPasswordHash(),
            userEntity.isEnabled(),
            userEntity.isAccountNonLocked(),
            authorities
        );
    }
    
}
