package org.echangedetemps.discussion;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.echangedetemps.listing.ListingRepository;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Private messaging. Demo data: Lucas contacted Karima about
 * "Cours de menuiserie" (3 messages).
 */
@QuarkusTest
class DiscussionTest {

    private static final String KARIMA = "karima@echange-temps.test";
    private static final String LUCAS = "lucas@echange-temps.test";
    private static final String INES = "ines@echange-temps.test";

    @Inject
    DiscussionRepository discussionRepository;

    @Inject
    ListingRepository listingRepository;

    // ----- Reading -----

    @Test
    @TestSecurity(user = LUCAS, roles = "user")
    void myDiscussionsShowTheOtherPersonAndTheLastMessage() {
        given()
                .when().get("/api/discussions")
                .then()
                .statusCode(200)
                .body("find { it.listing.title == 'Cours de menuiserie' }.otherParticipant.firstName", is("Karima"))
                .body("find { it.listing.title == 'Cours de menuiserie' }.lastMessage", notNullValue());
    }

    @Test
    @TestSecurity(user = KARIMA, roles = "user")
    void listingAuthorAlsoSeesTheDiscussion() {
        given()
                .when().get("/api/discussions/" + demoDiscussionId())
                .then()
                .statusCode(200)
                .body("otherParticipant.firstName", is("Lucas"))
                .body("messages[0].content", startsWith("Salut Karima"))
                .body("messages[0].author.firstName", is("Lucas"))
                .body("messages[0].author.email", nullValue());
    }

    @Test
    @TestSecurity(user = INES, roles = "user")
    void someoneElseCannotReadTheDiscussion() {
        given()
                .when().get("/api/discussions/" + demoDiscussionId())
                .then()
                .statusCode(404);
    }

    @Test
    void notLoggedInReturns401() {
        given()
                .when().get("/api/discussions")
                .then()
                .statusCode(401);
    }

    // ----- Contacting the author of a listing -----

    @Test
    @TestSecurity(user = INES, roles = "user")
    void contactingTheAuthorOpensADiscussionOnlyOnce() {
        Long listingId = listingIdOf("Aide pour un déménagement");

        Long discussionId = given()
                .contentType(ContentType.JSON)
                .body(startBody(listingId, "Bonjour Lucas, je peux t'aider samedi !"))
                .when().post("/api/discussions")
                .then()
                .statusCode(201)
                .header("Location", containsString("/api/discussions/"))
                .body("otherParticipant.firstName", is("Lucas"))
                .body("messages.size()", is(1))
                .extract().jsonPath().getLong("id");

        // Second time: same discussion, the message is added to it
        given()
                .contentType(ContentType.JSON)
                .body(startBody(listingId, "Je peux venir avec une camionnette."))
                .when().post("/api/discussions")
                .then()
                .statusCode(200)
                .body("id", is(discussionId.intValue()))
                .body("messages.size()", is(2));
    }

    @Test
    @TestSecurity(user = LUCAS, roles = "user")
    void cannotAnswerOwnListing() {
        given()
                .contentType(ContentType.JSON)
                .body(startBody(listingIdOf("Aide pour un déménagement"), "Moi-même"))
                .when().post("/api/discussions")
                .then()
                .statusCode(409)
                .body("message", is("Vous ne pouvez pas répondre à votre propre annonce"));
    }

    @Test
    @TestSecurity(user = KARIMA, roles = "user")
    void cannotContactAboutAPendingListing() {
        given()
                .contentType(ContentType.JSON)
                .body(startBody(listingIdOf("Réparation de vélo"), "Bonjour !"))
                .when().post("/api/discussions")
                .then()
                .statusCode(404);
    }

    // ----- Sending messages -----

    @Test
    @TestSecurity(user = KARIMA, roles = "user")
    void participantCanSendAMessage() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        { "content": "  N'oublie pas tes chaussures de sécurité !  " }
                        """)
                .when().post("/api/discussions/" + demoDiscussionId() + "/messages")
                .then()
                .statusCode(201)
                .body("content", is("N'oublie pas tes chaussures de sécurité !"))
                .body("author.firstName", is("Karima"))
                .body("sentAt", notNullValue());
    }

    @Test
    @TestSecurity(user = INES, roles = "user")
    void someoneElseCannotWriteInTheDiscussion() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        { "content": "Je m'invite" }
                        """)
                .when().post("/api/discussions/" + demoDiscussionId() + "/messages")
                .then()
                .statusCode(404);
    }

    @Test
    @TestSecurity(user = KARIMA, roles = "user")
    void emptyMessageReturns400() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        { "content": "   " }
                        """)
                .when().post("/api/discussions/" + demoDiscussionId() + "/messages")
                .then()
                .statusCode(400)
                .body("violations.message", hasItem("Le message est obligatoire"));
    }

    // ----- Helpers -----

    private Long demoDiscussionId() {
        return QuarkusTransaction.requiringNew()
                .call(() -> discussionRepository.find("listing.title", "Cours de menuiserie").firstResult().getId());
    }

    private Long listingIdOf(String title) {
        return QuarkusTransaction.requiringNew()
                .call(() -> listingRepository.find("title", title).firstResult().getId());
    }

    private static String startBody(Long listingId, String content) {
        return """
                { "listingId": %d, "content": "%s" }
                """.formatted(listingId, content);
    }
}
