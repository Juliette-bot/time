package org.echangedetemps.discussion;

import io.quarkus.security.Authenticated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.echangedetemps.discussion.dto.DiscussionDetail;
import org.echangedetemps.discussion.dto.DiscussionSummary;
import org.echangedetemps.discussion.dto.MessageResponse;
import org.echangedetemps.discussion.dto.SendMessageRequest;
import org.echangedetemps.discussion.dto.StartDiscussionRequest;

import java.net.URI;
import java.util.List;

/**
 * Private messaging about a listing. Logged-in users only,
 * and only the two participants can read or write in a discussion.
 */
@Path("/api/discussions")
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
public class DiscussionResource {

    private final DiscussionService discussionService;

    public DiscussionResource(DiscussionService discussionService) {
        this.discussionService = discussionService;
    }

    /** GET /api/discussions : my discussions, most recent activity first */
    @GET
    public List<DiscussionSummary> list() {
        return discussionService.listMine();
    }

    /** GET /api/discussions/7 : one of my discussions with its messages, or 404 */
    @GET
    @Path("/{id}")
    public DiscussionDetail get(@PathParam("id") Long id) {
        return discussionService.get(id);
    }

    /**
     * POST /api/discussions : contacts the author of a listing.
     * 201 if a new discussion is opened, 200 if the message is added to my existing one.
     * 404 if the listing is not active, 409 if it is my own listing.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response start(@Valid @NotNull StartDiscussionRequest request) {
        DiscussionService.StartedDiscussion started = discussionService.start(request);
        DiscussionDetail discussion = started.discussion();
        if (started.created()) {
            return Response.created(URI.create("/api/discussions/" + discussion.id()))
                    .entity(discussion)
                    .build();
        }
        return Response.ok(discussion).build();
    }

    /** POST /api/discussions/7/messages : 201 + the message, or 400 / 404 */
    @POST
    @Path("/{id}/messages")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response send(@PathParam("id") Long id, @Valid @NotNull SendMessageRequest request) {
        MessageResponse message = discussionService.send(id, request);
        return Response.status(Response.Status.CREATED).entity(message).build();
    }
}
