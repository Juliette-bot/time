package org.echangedetemps.listing;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.echangedetemps.listing.dto.ListingResponse;
import org.echangedetemps.listing.dto.RejectListingRequest;

import java.util.List;

/**
 * Listing moderation, for admins only (401 if not logged in, 403 if not admin).
 */
@Path("/api/admin/listings")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("admin")
public class AdminListingResource {

    private final ListingModerationService moderationService;

    public AdminListingResource(ListingModerationService moderationService) {
        this.moderationService = moderationService;
    }

    /** GET /api/admin/listings : listings waiting for moderation, oldest first */
    @GET
    public List<ListingResponse> pending() {
        return moderationService.listPending();
    }

    /** POST /api/admin/listings/42/approve : 200 + the listing now ACTIVE, or 404 / 409 */
    @POST
    @Path("/{id}/approve")
    public ListingResponse approve(@PathParam("id") Long id) {
        return moderationService.approve(id);
    }

    /** POST /api/admin/listings/42/reject : 200 + the listing now REJECTED, or 400 / 404 / 409 */
    @POST
    @Path("/{id}/reject")
    @Consumes(MediaType.APPLICATION_JSON)
    public ListingResponse reject(@PathParam("id") Long id,
                                  @Valid @NotNull RejectListingRequest request) {
        return moderationService.reject(id, request);
    }
}
