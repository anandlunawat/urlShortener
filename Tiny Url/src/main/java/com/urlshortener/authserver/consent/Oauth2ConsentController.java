package com.urlshortener.authserver.consent;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.ui.Model;

@Controller
public class Oauth2ConsentController {
    
    private RegisteredClientRepository registeredClientRepository;

    Oauth2ConsentController(RegisteredClientRepository registeredClientRepository) {
        this.registeredClientRepository = registeredClientRepository;
    }

    @GetMapping("/oauth2/consent")
    public String consent(
        @RequestParam(OAuth2ParameterNames.CLIENT_ID) String clientID,
        @RequestParam(OAuth2ParameterNames.SCOPE) String scope,
        @RequestParam(OAuth2ParameterNames.STATE) String state,
        Authentication authentication,
        Model model
    ) {
        RegisteredClient registeredClient = registeredClientRepository.findByClientId(clientID);
        if(registeredClient == null) {
            throw new IllegalArgumentException("Unknown Auth Client");
        }

        Set<String> requestedScopes = Arrays.stream(scope.split(" ")).filter(requestedScope -> registeredClient.getScopes().contains(requestedScope))
                                            .collect(Collectors.toUnmodifiableSet());

        List<ScopeView> scopes = requestedScopes.stream()
                .map(this::toScopeView)
                .sorted(Comparator.comparing(ScopeView::scope))
                .toList();

        model.addAttribute("clientId", registeredClient.getClientId());
        model.addAttribute("clientName", registeredClient.getClientName());
        model.addAttribute("state", state);
        model.addAttribute("scopes", scopes);
        model.addAttribute("username", authentication.getName());

        return "oauth2-consent";


    }

    private ScopeView toScopeView(String scope) {
        return switch (scope) {
            case OidcScopes.OPENID -> new ScopeView(
                    scope,
                    "Verify your identity",
                    "Required to complete an OpenID Connect sign-in.",
                    true
            );
            case OidcScopes.PROFILE -> new ScopeView(
                    scope,
                    "Access your basic profile",
                    "Allows access to configured basic profile information.",
                    false
            );
            case "account:read" -> new ScopeView(
                    scope,
                    "View account information",
                    "Allows viewing account balances and account details.",
                    false
            );
            case "account:write" -> new ScopeView(
                    scope,
                    "Modify account information",
                    "Allows approved account updates.",
                    false
            );
            case "order:read" -> new ScopeView(
                    scope,
                    "View orders",
                    "Allows viewing order history and order details.",
                    false
            );
            default -> new ScopeView(
                    scope,
                    scope,
                    "Requested permission.",
                    false
            );
        };
    }

    public record ScopeView(
            String scope,
            String title,
            String description,
            boolean required
    ) {
    }


}
