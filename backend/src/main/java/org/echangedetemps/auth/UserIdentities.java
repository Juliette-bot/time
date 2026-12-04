package org.echangedetemps.auth;

import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.runtime.QuarkusPrincipal;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;
import org.echangedetemps.user.User;

import java.util.Locale;

/**
 * Builds the SecurityIdentity of a user: who they are (email)
 * and their role ("user" or "admin", used by @RolesAllowed).
 */
final class UserIdentities {

    private UserIdentities() {
    }

    static SecurityIdentity of(User user) {
        return QuarkusSecurityIdentity.builder()
                .setPrincipal(new QuarkusPrincipal(user.getEmail()))
                .addRole(user.getRole().name().toLowerCase(Locale.ROOT))
                .build();
    }
}
