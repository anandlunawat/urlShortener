package com.urlshortener.authserver.token;

import java.util.LinkedHashSet;
import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class AccessTokenAudienceResolver {

    public Set<String> resolve(Set<String> authorizedScopes) {
        Set<String> audiences = new LinkedHashSet<>();

        if (containsAny(
                authorizedScopes,
                "account:read",
                "account:write"
        )) {
            audiences.add("account-api");
        }

        if (containsAny(
                authorizedScopes,
                "order:read",
                "order:write"
        )) {
            audiences.add("order-api");
        }

        if (containsAny(
                authorizedScopes,
                "payment:read",
                "payment:write"
        )) {
            audiences.add("payment-api");
        }

        return Set.copyOf(audiences);
    }

    private boolean containsAny(
            Set<String> authorizedScopes,
            String firstScope,
            String secondScope
    ) {
        return authorizedScopes.contains(firstScope)
                || authorizedScopes.contains(secondScope);
    }
}
