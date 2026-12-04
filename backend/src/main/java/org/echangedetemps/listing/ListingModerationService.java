package org.echangedetemps.listing;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import org.echangedetemps.listing.dto.ListingResponse;
import org.echangedetemps.listing.dto.RejectListingRequest;
import org.echangedetemps.user.CurrentUser;
import org.echangedetemps.user.User;
import org.jboss.logging.Logger;

import java.time.Instant;
import java.util.List;

/**
 * Moderation of new listings by an admin.
 * Every decision is traced: who, when, and why (in the database and in the logs).
 */
@ApplicationScoped
public class ListingModerationService {

    private static final Logger LOG = Logger.getLogger(ListingModerationService.class);

    private final ListingRepository listingRepository;
    private final CurrentUser currentUser;

    public ListingModerationService(ListingRepository listingRepository, CurrentUser currentUser) {
        this.listingRepository = listingRepository;
        this.currentUser = currentUser;
    }

    public List<ListingResponse> listPending() {
        return listingRepository.findPending().stream()
                .map(ListingResponse::from)
                .toList();
    }

    /** PENDING -> ACTIVE: the listing becomes public. */
    @Transactional
    public ListingResponse approve(Long id) {
        Listing listing = findPendingOrThrow(id);
        User admin = currentUser.get();

        listing.setStatus(ListingStatus.ACTIVE);
        listing.setModerationReason(null);
        trace(listing, admin);

        LOG.infof("Listing %d approved by user %d", listing.getId(), admin.getId());
        return ListingResponse.from(listing);
    }

    /** PENDING -> REJECTED: stays hidden, the author sees the reason and can edit it. */
    @Transactional
    public ListingResponse reject(Long id, RejectListingRequest request) {
        Listing listing = findPendingOrThrow(id);
        User admin = currentUser.get();

        listing.setStatus(ListingStatus.REJECTED);
        listing.setModerationReason(request.reason().strip());
        trace(listing, admin);

        LOG.infof("Listing %d rejected by user %d", listing.getId(), admin.getId());
        return ListingResponse.from(listing);
    }

    // ----- Helpers -----

    private Listing findPendingOrThrow(Long id) {
        Listing listing = listingRepository.findByIdWithAuthor(id)
                .orElseThrow(() -> new NotFoundException("Annonce introuvable"));
        if (listing.getStatus() != ListingStatus.PENDING) {
            throw new ClientErrorException("Cette annonce n'est pas en attente de modération",
                    Response.Status.CONFLICT);
        }
        return listing;
    }

    private static void trace(Listing listing, User admin) {
        listing.setModeratedBy(admin);
        listing.setModeratedAt(Instant.now());
    }
}
