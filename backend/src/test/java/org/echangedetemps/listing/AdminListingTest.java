package org.echangedetemps.listing;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Moderation of listings by an admin: /api/admin/listings */
@QuarkusTest
@TestSecurity(user = "admin@echange-temps.test", roles = "admin")
class AdminListingTest {

    private static final String ADMIN_EMAIL = "admin@echange-temps.test";

    @Inject
    ListingRepository listingRepository;

    @Test
    void pendingListContainsOnlyPendingListings() {
        given()
                .when().get("/api/admin/listings")
                .then()
                .statusCode(200)
                .body("status", everyItem(is("PENDING")))
                .body("title", hasItem("Réparation de vélo"));
    }

    @Test
    void approveMakesListingPublic() {
        Long id = createListing("Annonce à valider");

        given()
                .when().post("/api/admin/listings/" + id + "/approve")
                .then()
                .statusCode(200)
                .body("status", is("ACTIVE"));

        given()
                .when().get("/api/listings")
                .then()
                .body("title", hasItem("Annonce à valider"));
    }

    @Test
    void rejectKeepsReasonAndTracesTheAdmin() {
        Long id = createListing("Annonce à refuser");

        given()
                .contentType(ContentType.JSON)
                .body("""
                        { "reason": "Les annonces commerciales sont interdites" }
                        """)
                .when().post("/api/admin/listings/" + id + "/reject")
                .then()
                .statusCode(200)
                .body("status", is("REJECTED"))
                .body("moderationReason", is("Les annonces commerciales sont interdites"));

        String moderatorEmail = QuarkusTransaction.requiringNew().call(() -> {
            Listing listing = listingRepository.findById(id);
            assertNotNull(listing.getModeratedAt());
            return listing.getModeratedBy().getEmail();
        });
        assertEquals(ADMIN_EMAIL, moderatorEmail);
    }

    @Test
    void rejectWithoutReasonReturns400() {
        Long id = createListing("Annonce sans motif");

        given()
                .contentType(ContentType.JSON)
                .body("{}")
                .when().post("/api/admin/listings/" + id + "/reject")
                .then()
                .statusCode(400)
                .body("violations.message", hasItem("Le motif du refus est obligatoire"));
    }

    @Test
    void approveListingThatIsNotPendingReturns409() {
        Long activeListing = idOf("Conversation en espagnol");

        given()
                .when().post("/api/admin/listings/" + activeListing + "/approve")
                .then()
                .statusCode(409)
                .body("message", is("Cette annonce n'est pas en attente de modération"));
    }

    @Test
    void approveUnknownListingReturns404() {
        given()
                .when().post("/api/admin/listings/999999/approve")
                .then()
                .statusCode(404);
    }

    @Test
    @TestSecurity(user = "karima@echange-temps.test", roles = "user")
    void regularUserCannotModerate() {
        given()
                .when().get("/api/admin/listings")
                .then()
                .statusCode(403);
    }

    // ----- Helpers -----

    private Long createListing(String title) {
        return given()
                .contentType(ContentType.JSON)
                .body("""
                        { "title": "%s", "description": "Description de test", "type": "OFFER" }
                        """.formatted(title))
                .when().post("/api/listings")
                .then().statusCode(201)
                .extract().jsonPath().getLong("id");
    }

    private Long idOf(String title) {
        return QuarkusTransaction.requiringNew()
                .call(() -> listingRepository.find("title", title).firstResult().getId());
    }
}
