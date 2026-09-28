package com.urlshortener.authserver.config;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.urlshortener.authserver.identity.security.AuthenticatedUser;
import com.urlshortener.authserver.identity.security.DatabaseUserDetailsService;

@Configuration(proxyBeanMethods = false)
public class Securityconfig {

        @Bean
        @Order(1)
        SecurityFilterChain authorizationServerSecurityFilterChain(
                        HttpSecurity http,
                        RegisteredClientRepository registeredClientRepository,
                        OAuth2AuthorizationService authorizationService,
                        OAuth2AuthorizationConsentService authorizationConsentService) throws Exception {
                OAuth2AuthorizationServerConfigurer authorizationServerConfigurer = OAuth2AuthorizationServerConfigurer
                                .authorizationServer();

                http
                        .securityMatcher(authorizationServerConfigurer.getEndpointsMatcher())
                        .cors(Customizer.withDefaults())
                        .with(authorizationServerConfigurer, authorizationServer -> authorizationServer
                                        .registeredClientRepository(registeredClientRepository)
                                        .authorizationService(authorizationService)
                                        .authorizationConsentService(authorizationConsentService)
                                        .authorizationEndpoint(authorizationEndpoint -> authorizationEndpoint
                                                        .consentPage("/oauth2/consent"))
                                        .oidc(Customizer.withDefaults()))
                        .authorizeHttpRequests(authorize -> authorize
                                        .anyRequest().authenticated())
                        .exceptionHandling(exceptions -> exceptions
                                        .defaultAuthenticationEntryPointFor(
                                                        new LoginUrlAuthenticationEntryPoint("/login"),
                                                        new MediaTypeRequestMatcher(MediaType.TEXT_HTML)))
                        .csrf(csrf -> csrf
                                        .ignoringRequestMatchers(
                                                        authorizationServerConfigurer.getEndpointsMatcher()));

                return http.build();
        }

        @Bean
        @Order(2)
        SecurityFilterChain applicationSecurityFilterChain(HttpSecurity http) throws Exception {
                http.authorizeHttpRequests(authorize -> authorize
                                .requestMatchers(
                                                "/actuator/health",
                                                "/actuator/info",
                                                "/error",
                                                "/login")
                                .permitAll()
                                .requestMatchers("/oauth2/consent")
                                .authenticated()
                                .anyRequest().denyAll())
                                .formLogin(Customizer.withDefaults())
                                .sessionManagement(session -> session
                                                .sessionFixation(sessionFixation -> sessionFixation.changeSessionId()));

                return http.build();
        }

        @Bean
        PasswordEncoder passwordEncoder(@Value("${app.security.password.bcrypt-strength}") int bcryptStrength) {
                return new BCryptPasswordEncoder(bcryptStrength);
        }

        @Bean
        DaoAuthenticationProvider daoAuthenticationProvider(DatabaseUserDetailsService userDetailsService,
                        PasswordEncoder passwordEncoder) {
                DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);

                provider.setPasswordEncoder(passwordEncoder);
                return provider;
        }

        @Bean
        AuthenticationManager authenticationManager(DaoAuthenticationProvider daoAuthenticationProvider) {
                return new ProviderManager(daoAuthenticationProvider);
        }

        @Bean
        JwtDecoder jwtDecoder(
                        com.nimbusds.jose.jwk.source.JWKSource<com.nimbusds.jose.proc.SecurityContext> jwkSource) {

                return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
        }

        @Bean
        AuthorizationServerSettings authorizationServerSettings(
                        @Value("${app.security.issuer}") String issuer) {

                return AuthorizationServerSettings.builder()
                                .issuer(Objects.requireNonNull(issuer, "app.security.issuer is required"))
                                .build();
        }

        @Bean
        RegisteredClientRepository registeredClientRepository(JdbcOperations jdbcOperations) {
                return new JdbcRegisteredClientRepository(jdbcOperations);
        }

        @Bean
        OAuth2AuthorizationService authorizationService(
                        JdbcOperations jdbcOperations,
                        RegisteredClientRepository registeredClientRepository) {
                JdbcOAuth2AuthorizationService authorizationService = new JdbcOAuth2AuthorizationService(
                                jdbcOperations,
                                registeredClientRepository);

                AuthorizationServerAuthorizationRowMapper authorizationRowMapper = new AuthorizationServerAuthorizationRowMapper(
                                registeredClientRepository);

                JdbcOAuth2AuthorizationService.OAuth2AuthorizationParametersMapper authorizationParametersMapper = new JdbcOAuth2AuthorizationService.OAuth2AuthorizationParametersMapper();

                authorizationParametersMapper.setObjectMapper(
                                authorizationRowMapper.objectMapper());

                authorizationService.setAuthorizationRowMapper(
                                authorizationRowMapper);

                authorizationService.setAuthorizationParametersMapper(
                                authorizationParametersMapper);

                return authorizationService;
        }

        private static final class AuthorizationServerAuthorizationRowMapper
                        extends JdbcOAuth2AuthorizationService.OAuth2AuthorizationRowMapper {

                private AuthorizationServerAuthorizationRowMapper(
                                RegisteredClientRepository registeredClientRepository) {
                        super(registeredClientRepository);

                        getObjectMapper().addMixIn(
                                        AuthenticatedUser.class,
                                        AuthenticatedUserMixin.class);
                }

                private ObjectMapper objectMapper() {
                        return getObjectMapper();
                }
        }

        @Bean
        OAuth2AuthorizationConsentService authorizationConsentService(JdbcOperations jdbcOperations,
                        RegisteredClientRepository registeredClientRepository) {
                return new JdbcOAuth2AuthorizationConsentService(jdbcOperations, registeredClientRepository);
        }
}