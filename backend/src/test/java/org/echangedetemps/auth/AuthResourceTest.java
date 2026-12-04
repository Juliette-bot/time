package org.echangedetemps.auth;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.echangedetemps.user.UserRepository;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Register, login with the session cookie, /me, logout, banned accounts.
 * Uses the real login (no @TestSecurity), as the front-end will.
 */
@QuarkusTest
class AuthResourceTest {

    private static final String COOKIE = "quarkus-credential";
    private static final String DEMO_PASSWORD = "password123";
    private static final String NEW_PASSWORD = "un-mot-de-passe-solide";

    @Inject
    UserRepository userRepository;

    // ----- Register -----

    @Test
    void registerReturns201WithoutPassword() {
        given()
                .contentType(ContentType.JSON)
                .body(registerBody("Nina@Example.TEST", NEW_PASSWORD))
                .when().post("/api/auth/register")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("email", is("nina@example.test"))
                .body("role", is("USER"))
                .body("$", not(hasKey("password")))
                .body("$", not(hasKey("passwordHash")));
    }

    @Test
    void registerWithExistingEmailReturns409() {
        given()
                .contentType(ContentType.JSON)
                .body(registerBody("KARIMA@echange-temps.test", NEW_PASSWORD))
                .when().post("/api/auth/register")
                .then()
                .statusCode(409)
                .body("message", is("Un compte existe déjà avec cet email"));
    }

    @Test
    void registerWithShortPasswordReturns400() {
        given()
                .contentType(ContentType.JSON)
                .body(registerBody("court@example.test", "trop-court"))
                .when().post("/api/auth/register")
                .then()
                .statusCode(400)
                .body("violations.message",
                        hasItem("Le mot de passe doit contenir entre 12 et 72 caractères"));
    }

    // ----- Login, /me, logout -----

    @Test
    void loginWithDemoAccountThenMe() {
        String cookie = login("lucas@echange-temps.test", DEMO_PASSWORD);

        given()
                .cookie(COOKIE, cookie)
                .when().get("/api/auth/me")
                .then()
                .statusCode(200)
                .body("email", is("lucas@echange-temps.test"))
                .body("firstName", is("Lucas"))
                .body("$", not(hasKey("passwordHash")));
    }

    @Test
    void newAccountCanLogIn() {
        register("nouveau@example.test");
        String cookie = login("nouveau@example.test", NEW_PASSWORD);

        given()
                .cookie(COOKIE, cookie)
                .when().get("/api/auth/me")
                .then()
                .statusCode(200)
                .body("email", is("nouveau@example.test"));
    }

    @Test
    void loginWithWrongPasswordReturns401() {
        given()
                .formParam("email", "lucas@echange-temps.test")
                .formParam("password", "mauvais-mot-de-passe")
                .when().post("/api/auth/login")
                .then()
                .statusCode(401);
    }

    @Test
    void meWithoutCookieReturns401() {
        given()
                .when().get("/api/auth/me")
                .then()
                .statusCode(401);
    }

    @Test
    void logoutReturns204AndRemovesCookie() {
        String cookie = login("ines@echange-temps.test", DEMO_PASSWORD);

        given()
                .cookie(COOKIE, cookie)
                .when().post("/api/auth/logout")
                .then()
                .statusCode(204)
                .header("Set-Cookie", containsString(COOKIE));
    }

    // ----- Protected routes -----

    @Test
    void createListingWithoutLoginReturns401() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        { "title": "Test", "description": "Test", "type": "OFFER" }
                        """)
                .when().post("/api/listings")
                .then()
                .statusCode(401);
    }

    @Test
    void createListingWithSessionCookieUsesLoggedInUser() {
        String cookie = login("marc@echange-temps.test", DEMO_PASSWORD);

        given()
                .cookie(COOKIE, cookie)
                .contentType(ContentType.JSON)
                .body("""
                        { "title": "Prêt de perceuse", "description": "Pour un week-end.", "type": "OFFER" }
                        """)
                .when().post("/api/listings")
                .then()
                .statusCode(201)
                .body("author.firstName", is("Marc"));
    }

    // ----- Banned accounts -----

    @Test
    void bannedUserCannotLogIn() {
        register("banni@example.test");
        deactivate("banni@example.test");

        given()
                .formParam("email", "banni@example.test")
                .formParam("password", NEW_PASSWORD)
                .when().post("/api/auth/login")
                .then()
                .statusCode(401);
    }

    @Test
    void bannedUserLosesOpenSession() {
        register("banni-plus-tard@example.test");
        String cookie = login("banni-plus-tard@example.test", NEW_PASSWORD);

        deactivate("banni-plus-tard@example.test");

        given()
                .cookie(COOKIE, cookie)
                .when().get("/api/auth/me")
                .then()
                .statusCode(401);
    }

    // ----- Helpers -----

    /** Logs in like the front-end (HTML form format) and returns the session cookie. */
    private static String login(String email, String password) {
        return given()
                .formParam("email", email)
                .formParam("password", password)
                .when().post("/api/auth/login")
                .then()
                .statusCode(200)
                .extract().cookie(COOKIE);
    }

    private static void register(String email) {
        given()
                .contentType(ContentType.JSON)
                .body(registerBody(email, NEW_PASSWORD))
                .when().post("/api/auth/register")
                .then()
                .statusCode(201);
    }

    private void deactivate(String email) {
        QuarkusTransaction.requiringNew().run(() ->
                userRepository.findByEmail(email).orElseThrow().setActive(false));
    }

    private static String registerBody(String email, String password) {
        return """
                {
                  "email": "%s",
                  "password": "%s",
                  "firstName": "Test",
                  "lastName": "Utilisateur",
                  "postalCode": "69009"
                }
                """.formatted(email, password);
    }
}
