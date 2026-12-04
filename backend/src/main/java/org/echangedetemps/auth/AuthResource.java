package org.echangedetemps.auth;

import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.vertx.http.runtime.security.FormAuthenticationMechanism;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.echangedetemps.auth.dto.RegisterRequest;
import org.echangedetemps.user.CurrentUser;
import org.echangedetemps.user.dto.UserResponse;

/**
 * Account and session endpoints.
 * The login itself (POST /api/auth/login) is handled by Quarkus
 * form authentication (see application.properties), not by this class.
 */
@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {

    private final AuthService authService;
    private final CurrentUser currentUser;
    private final SecurityIdentity identity;

    public AuthResource(AuthService authService, CurrentUser currentUser, SecurityIdentity identity) {
        this.authService = authService;
        this.currentUser = currentUser;
        this.identity = identity;
    }

    /** POST /api/auth/register : 201 + the new account, or 400 / 409 (email already used) */
    @POST
    @Path("/register")
    @PermitAll
    @Consumes(MediaType.APPLICATION_JSON)
    public Response register(@Valid @NotNull RegisterRequest request) {
        UserResponse created = authService.register(request);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    /** GET /api/auth/me : the logged-in user, or 401 */
    @GET
    @Path("/me")
    @Authenticated
    public UserResponse me() {
        return UserResponse.from(currentUser.get());
    }

    /** POST /api/auth/logout : removes the session cookie, 204 */
    @POST
    @Path("/logout")
    @Authenticated
    public Response logout() {
        FormAuthenticationMechanism.logout(identity);
        return Response.noContent().build();
    }
}
