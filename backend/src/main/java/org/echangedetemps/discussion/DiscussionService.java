package org.echangedetemps.discussion;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import org.echangedetemps.discussion.dto.DiscussionDetail;
import org.echangedetemps.discussion.dto.DiscussionSummary;
import org.echangedetemps.discussion.dto.MessageResponse;
import org.echangedetemps.discussion.dto.SendMessageRequest;
import org.echangedetemps.discussion.dto.StartDiscussionRequest;
import org.echangedetemps.listing.Listing;
import org.echangedetemps.listing.ListingRepository;
import org.echangedetemps.listing.ListingStatus;
import org.echangedetemps.user.CurrentUser;
import org.echangedetemps.user.User;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class DiscussionService {

    /** Result of "contact the author": created = a new discussion was opened (201) */
    public record StartedDiscussion(DiscussionDetail discussion, boolean created) {
    }

    private final DiscussionRepository discussionRepository;
    private final MessageRepository messageRepository;
    private final ListingRepository listingRepository;
    private final CurrentUser currentUser;

    public DiscussionService(DiscussionRepository discussionRepository,
                             MessageRepository messageRepository,
                             ListingRepository listingRepository,
                             CurrentUser currentUser) {
        this.discussionRepository = discussionRepository;
        this.messageRepository = messageRepository;
        this.listingRepository = listingRepository;
        this.currentUser = currentUser;
    }

    /** My discussions, the most recent activity first. */
    public List<DiscussionSummary> listMine() {
        User me = currentUser.get();
        List<Discussion> discussions = discussionRepository.findByParticipant(me);
        Map<Long, Message> lastMessages = messageRepository.findLastMessages(
                discussions.stream().map(Discussion::getId).toList());

        return discussions.stream()
                .map(d -> DiscussionSummary.from(d, me, lastMessages.get(d.getId())))
                .sorted(Comparator.comparing(DiscussionService::lastActivity).reversed())
                .toList();
    }

    public DiscussionDetail get(Long id) {
        User me = currentUser.get();
        Discussion discussion = findMineOrThrow(id, me);
        return DiscussionDetail.from(discussion, me, messageRepository.findByDiscussion(discussion));
    }

    /**
     * Contacts the author of an ACTIVE listing, with a first message.
     * If I already have a discussion about this listing, the message is added to it
     * (one discussion per listing and per person).
     */
    @Transactional
    public StartedDiscussion start(StartDiscussionRequest request) {
        User me = currentUser.get();
        Listing listing = listingRepository.findByIdWithAuthor(request.listingId())
                .filter(l -> l.getStatus() == ListingStatus.ACTIVE)
                .orElseThrow(() -> new NotFoundException("Annonce introuvable"));

        if (listing.getAuthor().getId().equals(me.getId())) {
            throw new ClientErrorException("Vous ne pouvez pas répondre à votre propre annonce",
                    Response.Status.CONFLICT);
        }

        Optional<Discussion> existing = discussionRepository.findByListingAndRequester(listing, me);
        Discussion discussion = existing.orElseGet(() -> {
            Discussion created = new Discussion();
            created.setListing(listing);
            created.setRequester(me);
            discussionRepository.persist(created);
            return created;
        });

        addMessage(discussion, me, request.content());
        DiscussionDetail detail = DiscussionDetail.from(discussion, me, messageRepository.findByDiscussion(discussion));
        return new StartedDiscussion(detail, existing.isEmpty());
    }

    /** Sends a message in one of my discussions. */
    @Transactional
    public MessageResponse send(Long discussionId, SendMessageRequest request) {
        User me = currentUser.get();
        Discussion discussion = findMineOrThrow(discussionId, me);
        return MessageResponse.from(addMessage(discussion, me, request.content()));
    }

    // ----- Helpers -----

    private Message addMessage(Discussion discussion, User author, String content) {
        Message message = new Message();
        message.setDiscussion(discussion);
        message.setAuthor(author);
        message.setContent(content.strip());
        messageRepository.persist(message);
        return message;
    }

    /** 404 (not 403) if I am not a participant: nothing is revealed about other people's discussions. */
    private Discussion findMineOrThrow(Long id, User me) {
        return discussionRepository.findByIdWithParticipants(id)
                .filter(d -> d.hasParticipant(me))
                .orElseThrow(() -> new NotFoundException("Discussion introuvable"));
    }

    private static Instant lastActivity(DiscussionSummary summary) {
        return summary.lastMessage() == null ? Instant.MIN : summary.lastMessage().sentAt();
    }
}
