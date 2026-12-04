package org.echangedetemps.listing;

import io.quarkus.security.Authenticated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.echangedetemps.listing.dto.CreateListingRequest;
import org.echangedetemps.listing.dto.ListingResponse;
import org.echangedetemps.listing.dto.UpdateListingRequest;

import java.net.URI;
import java.util.List;

/**
 * REST API for listings (the "controller" layer).
 * Reading is public; creating, editing and deleting need a logged-in user.
 */
@Path("/api/listings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ListingResource {

    private final ListingService listingService;

    public ListingResource(ListingService listingService) {
        this.listingService = listingService;
    }

    /** GET /api/listings : all active listings, newest first */
    @GET
    public List<ListingResponse> list() {
        return listingService.listActive();
    }

    /**
     * GET /api/listings/search?q=cour de guitard : active listings, best match first.
     * Tolerates typos and missing accents. 400 if q is missing or too short.
     */
    @GET
    @Path("/search")
    public List<ListingResponse> search(
            @QueryParam("q")
            @NotBlank(message = "Le texte à rechercher est obligatoire")
            @Size(min = 2, max = 100, message = "La recherche doit contenir entre 2 et 100 caractères")
            String q) {
        return listingService.search(q);
    }

    /** GET /api/listings/mine : my listings, whatever their status (pending, rejected...) */
    @GET
    @Path("/mine")
    @Authenticated
    public List<ListingResponse> mine() {
        return listingService.listMine();
    }

    /** GET /api/listings/42 : one listing, or 404 (also if not published and not mine) */
    @GET
    @Path("/{id}")
    public ListingResponse get(@PathParam("id") Long id) {
        return listingService.getById(id);
    }

    /**
     * POST /api/listings : creates a listing.
     * 201 Created + "Location" header pointing to the new listing,
     * or 400 Bad Request if the data is invalid (@Valid).
     */
    @POST
    @Authenticated
    public Response create(@Valid @NotNull CreateListingRequest request) {
        ListingResponse created = listingService.create(request);
        return Response.created(URI.create("/api/listings/" + created.id()))
                .entity(created)
                .build();
    }

    /** PUT /api/listings/42 : 200 + the modified listing (back to PENDING), or 400 / 403 / 404 / 409 */
    @PUT
    @Path("/{id}")
    @Authenticated
    public ListingResponse update(@PathParam("id") Long id,
                                  @Valid @NotNull UpdateListingRequest request) {
        return listingService.update(id, request);
    }

    /** DELETE /api/listings/42 : 204 No Content (void), or 403 / 404 / 409 */
    @DELETE
    @Path("/{id}")
    @Authenticated
    public void delete(@PathParam("id") Long id) {
        listingService.delete(id);
    }
}
