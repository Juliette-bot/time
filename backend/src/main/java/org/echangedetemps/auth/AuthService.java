package org.echangedetemps.auth;

import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.core.Response;
import org.echangedetemps.auth.dto.RegisterRequest;
import org.echangedetemps.user.User;
import org.echangedetemps.user.UserRepository;
import org.echangedetemps.user.dto.UserResponse;

import java.util.Locale;

@ApplicationScoped
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Creates an account with the USER role.
     * The password is hashed with bcrypt, never stored in plain text.
     * The user is not logged in automatically: the front-end calls the login after.
     */
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.findByEmail(email).isPresent()) {
            throw new ClientErrorException("Un compte existe déjà avec cet email",
                    Response.Status.CONFLICT);
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(BcryptUtil.bcryptHash(request.password()));
        user.setFirstName(request.firstName().strip());
        user.setLastName(request.lastName().strip());
        user.setPostalCode(request.postalCode());

        userRepository.persist(user);
        return UserResponse.from(user);
    }

    /** "  Karima@Mail.FR " -> "karima@mail.fr", so the same email always matches. */
    public static String normalizeEmail(String email) {
        return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }
}
