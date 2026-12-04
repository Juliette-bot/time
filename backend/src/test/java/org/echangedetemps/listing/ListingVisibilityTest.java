package org.echangedetemps.listing;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Who can see a listing that is not published yet (PENDING or REJECTED),
 * and moderation again after an edit.
 * "Réparation de vélo" is Marc's pending listing in the demo data.
 */
@QuarkusTest
class ListingVisibilityTest {

    private static final String PENDING_DEMO_LISTING = "Réparation de vélo";

    @Inject
    ListingRepository listingRepository;

    @Test
    void pendingListingIsHiddenFromVisitors() {
        given()
                .when().get("/api/listings/" + idOf(PENDING_DEMO_LISTING))
                .then()
                .statusCode(404);
    }

    @Test
    @TestSecurity(user = "karima@echange-temps.test", roles = "user")
    void pendingListingIsHiddenFromOtherUsers() {
        given()
                .when().get("/api/listings/" + idOf(PENDING_DEMO_LISTING))
                .then()
                .statusCode(404);
    }

    @Test
    @TestSecurity(user = "marc@echange-temps.test", roles = "user")
    void authorSeesOwnPendingListing() {
        given()
                .when().get("/api/listings/" + idOf(PENDING_DEMO_LISTING))
                .then()
                .statusCode(200)
                .body("status", is("PENDING"));
    }

    @Test
    @TestSecurity(user = "admin@echange-temps.test", roles = "admin")
    void adminSeesPendingListing() {
        given()
                .when().get("/api/listings/" + idOf(PENDING_DEMO_LISTING))
                .then()
                .statusCode(200);
    }

    @Test
    @TestSecurity(user = "karima@echange-temps.test", roles = "user")
    void mineReturnsOwnListingsWhateverTheirStatus() {
        createListing("Mon annonce en attente");

        given()
                .when().get("/api/listings/mine")
                .then()
                .statusCode(200)
                .body("title", hasItem("Mon annonce en attente"))
                .body("author.firstName", everyItem(is("Karima")));
    }

    @Test
    void mineWithoutLoginReturns401() {
        given()
                .when().get("/api/listings/mine")
                .then()
                .statusCode(401);
    }

    @Test
    @TestSecurity(user = "karima@echange-temps.test", roles = "user")
    void editingApprovedListingSendsItBackToModeration() {
        Long id = createListing("Annonce approuvée puis modifiée");
        setStatus(id, ListingStatus.ACTIVE);

        given()
                .contentType(ContentType.JSON)
                .body("""
                        { "title": "Titre modifié après validation", "description": "Nouvelle description", "type": "OFFER" }
                        """)
                .when().put("/api/listings/" + id)
                .then()
                .statusCode(200)
                .body("status", is("PENDING"));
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

    private void setStatus(Long id, ListingStatus status) {
        QuarkusTransaction.requiringNew().run(() ->
                listingRepository.findById(id).setStatus(status));
    }
}
