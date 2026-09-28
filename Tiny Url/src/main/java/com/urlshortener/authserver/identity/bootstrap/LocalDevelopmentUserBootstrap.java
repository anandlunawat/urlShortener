package com.urlshortener.authserver.identity.bootstrap;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.urlshortener.authserver.identity.persistence.RoleEntity;
import com.urlshortener.authserver.identity.persistence.RoleRepository;
import com.urlshortener.authserver.identity.persistence.UserEntity;
import com.urlshortener.authserver.identity.persistence.UserRepository;

@Configuration(proxyBeanMethods = false)
@Profile("local")
public class LocalDevelopmentUserBootstrap {

    @Bean
    CommandLineRunner createLocalBootstrapUser(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.bootstrap-user.enabled}") boolean enabled,
            @Value("${app.security.bootstrap-user.username}") String username,
            @Value("${app.security.bootstrap-user.email}") String email,
            @Value("${app.security.bootstrap-user.password}") String password,
            @Value("${app.security.bootstrap-user.roles}") String roles
    ) {
        return arguments -> createUserIfMissing(
                userRepository,
                roleRepository,
                passwordEncoder,
                enabled,
                username,
                email,
                password,
                roles
        );
    }

    @Transactional
    void createUserIfMissing(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            boolean bootstrapEnabled,
            String username,
            String email,
            String password,
            String roleCodes
    ) {
        if (!bootstrapEnabled || userRepository.existsByUsernameIgnoreCase(username)) {
            return;
        }

        Set<String> requestedRoles = Arrays.stream(roleCodes.split(","))
                .map(String::trim)
                .filter(role -> !role.isBlank())
                .collect(Collectors.toUnmodifiableSet());

        Set<RoleEntity> roles = Set.copyOf(roleRepository.findByCodeIn(requestedRoles));

        if (roles.size() != requestedRoles.size()) {
            throw new IllegalStateException(
                    "Bootstrap user references an unknown role"
            );
        }

        UserEntity user = UserEntity.create(
                username,
                email,
                passwordEncoder.encode(password),
                roles
        );

        userRepository.save(user);
    }
}