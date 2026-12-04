package org.echangedetemps.auth;

import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.identity.AuthenticationRequestContext;
import io.quarkus.security.identity.IdentityProvider;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.request.UsernamePasswordAuthenticationRequest;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.echangedetemps.user.User;
import org.echangedetemps.user.UserRepository;

/**
 * Login (POST /api/auth/login): checks the email and the password.
 * A disabled (banned) account cannot log in.
 * runBlocking: bcrypt and the database are slow, so this runs on a worker thread.
 */
@ApplicationScoped
public class PasswordIdentityProvider implements IdentityProvider<UsernamePasswordAuthenticationRequest> {

    private final UserRepository userRepository;

    public PasswordIdentityProvider(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Class<UsernamePasswordAuthenticationRequest> getRequestType() {
        return UsernamePasswordAuthenticationRequest.class;
    }

    @Override
    public Uni<SecurityIdentity> authenticate(UsernamePasswordAuthenticationRequest request,
                                              AuthenticationRequestContext context) {
        return context.runBlocking(() -> {
            String email = AuthService.normalizeEmail(request.getUsername());
            String password = new String(request.getPassword().getPassword());

            User user = QuarkusTransaction.requiringNew()
                    .call(() -> userRepository.findByEmail(email).orElse(null));

            // Same error for "unknown email" and "wrong password":
            // the response must not reveal which accounts exist.
            if (user == null || !BcryptUtil.matches(password, user.getPasswordHash())) {
                throw new AuthenticationFailedException("Invalid email or password");
            }
            if (!user.isActive()) {
                throw new AuthenticationFailedException("Account disabled");
            }
            return UserIdentities.of(user);
        });
    }
}
