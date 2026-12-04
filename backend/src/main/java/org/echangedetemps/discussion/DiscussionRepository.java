package org.echangedetemps.discussion;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.echangedetemps.listing.Listing;
import org.echangedetemps.user.User;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class DiscussionRepository implements PanacheRepository<Discussion> {

    /** Loads the listing, its author and the requester in the same query (no N+1). */
    private static final String WITH_PARTICIPANTS = """
            select d from Discussion d
            join fetch d.listing l
            join fetch l.author
            join fetch d.requester
            """;

    /** The discussions of a user, as listing author or as requester. */
    public List<Discussion> findByParticipant(User user) {
        return find(WITH_PARTICIPANTS + "where d.requester = ?1 or l.author = ?1", user).list();
    }

    public Optional<Discussion> findByIdWithParticipants(Long id) {
        return find(WITH_PARTICIPANTS + "where d.id = ?1", id).firstResultOptional();
    }

    public Optional<Discussion> findByListingAndRequester(Listing listing, User requester) {
        return find(WITH_PARTICIPANTS + "where d.listing = ?1 and d.requester = ?2", listing, requester)
                .firstResultOptional();
    }
}
