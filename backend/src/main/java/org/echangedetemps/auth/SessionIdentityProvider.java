package org.echangedetemps.auth;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.identity.AuthenticationRequestContext;
import io.quarkus.security.identity.IdentityProvider;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.request.TrustedAuthenticationRequest;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.echangedetemps.user.User;
import org.echangedetemps.user.UserRepository;

/**
 * Every request with a session cookie: Quarkus has already decrypted the cookie
 * (so the email is trusted), and asks us to rebuild the user's identity.
 * The user is read again from the database each time, so a banned or
 * deleted account loses access immediately, and a role change applies at once.
 */
@ApplicationScoped
public class SessionIdentityProvider implements IdentityProvider<TrustedAuthenticationRequest> {

    private final UserRepository userRepository;

    public SessionIdentityProvider(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Class<TrustedAuthenticationRequest> getRequestType() {
        return TrustedAuthenticationRequest.class;
    }

    @Override
    public Uni<SecurityIdentity> authenticate(TrustedAuthenticationRequest request,
                                              AuthenticationRequestContext context) {
        return context.runBlocking(() -> {
            String email = request.getPrincipal();

            User user = QuarkusTransaction.requiringNew()
                    .call(() -> userRepository.findByEmail(email).orElse(null));

            if (user == null || !user.isActive()) {
                throw new AuthenticationFailedException("Account not found or disabled");
            }
            return UserIdentities.of(user);
        });
    }
}
