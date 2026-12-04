package org.echangedetemps.user;

import io.quarkus.security.UnauthorizedException;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

/**
 * Gives the user who is making the request, read from the session cookie
 * (see auth/SessionIdentityProvider).
 * Services call currentUser.get() and never deal with cookies themselves.
 */
@ApplicationScoped
public class CurrentUser {

    private final UserRepository userRepository;
    private final SecurityIdentity identity;

    public CurrentUser(UserRepository userRepository, SecurityIdentity identity) {
        this.userRepository = userRepository;
        this.identity = identity;
    }

    /** The logged-in user, or 401 if nobody is logged in. */
    public User get() {
        return find().orElseThrow(UnauthorizedException::new);
    }

    /** The logged-in user if there is one (for routes open to everyone). */
    public Optional<User> find() {
        if (identity.isAnonymous()) {
            return Optional.empty();
        }
        return userRepository.findByEmail(identity.getPrincipal().getName());
    }
}
