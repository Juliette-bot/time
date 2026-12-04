package org.echangedetemps.listing;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * GET /api/listings/search : typo- and accent-tolerant search (pg_trgm + unaccent).
 * Public route, uses the demo data.
 */
@QuarkusTest
class SearchListingTest {

    @Test
    void typoFindsTheRightListingFirst() {
        given()
                .queryParam("q", "cour de menuserie")
                .when().get("/api/listings/search")
                .then()
                .statusCode(200)
                .body("[0].title", is("Cours de menuiserie"));
    }

    @Test
    void searchWithoutAccentsFindsAccentedWords() {
        given()
                .queryParam("q", "demenagement")
                .when().get("/api/listings/search")
                .then()
                .statusCode(200)
                .body("title", hasItem("Aide pour un déménagement"));
    }

    @Test
    void searchAlsoLooksInTheDescription() {
        // "Hispanophone" is only in the description of "Conversation en espagnol"
        given()
                .queryParam("q", "hispanophone")
                .when().get("/api/listings/search")
                .then()
                .statusCode(200)
                .body("title", hasItem("Conversation en espagnol"));
    }

    @Test
    void pendingListingsAreNeverFound() {
        // "Réparation de vélo" exists, but is waiting for moderation
        given()
                .queryParam("q", "velo")
                .when().get("/api/listings/search")
                .then()
                .statusCode(200)
                .body("title", not(hasItem("Réparation de vélo")))
                .body("status", everyItem(is("ACTIVE")));
    }

    @Test
    void noMatchReturnsEmptyList() {
        given()
                .queryParam("q", "xylophone")
                .when().get("/api/listings/search")
                .then()
                .statusCode(200)
                .body("size()", is(0));
    }

    @Test
    void tooShortSearchReturns400() {
        given()
                .queryParam("q", "a")
                .when().get("/api/listings/search")
                .then()
                .statusCode(400)
                .body("violations.message", hasItem("La recherche doit contenir entre 2 et 100 caractères"));
    }

    @Test
    void missingSearchReturns400() {
        given()
                .when().get("/api/listings/search")
                .then()
                .statusCode(400)
                .body("violations.message", hasItem("Le texte à rechercher est obligatoire"));
    }
}
