package org.echangedetemps.discussion;

import jakarta.persistence.*;
import org.echangedetemps.listing.Listing;
import org.echangedetemps.user.User;

import java.util.ArrayList;
import java.util.List;

/**
 * A private discussion about a listing, between its author
 * and the person who contacted them (the requester).
 * One discussion per listing and per requester (see V4 migration).
 */
@Entity
@Table(name = "discussion")
public class Discussion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The listing the discussion is about */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false)
    private Listing listing;

    /** The person who contacted the listing author */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @OneToMany(mappedBy = "discussion")
    @OrderBy("sentAt ASC")
    private List<Message> messages = new ArrayList<>();

    @OneToMany(mappedBy = "discussion")
    private List<Proposal> proposals = new ArrayList<>();

    // ----- Participants -----

    /** The only two participants: the listing author and the requester. */
    public boolean hasParticipant(User user) {
        return isRequester(user) || listing.getAuthor().getId().equals(user.getId());
    }

    /** The participant who is not the given user. */
    public User otherParticipant(User user) {
        return isRequester(user) ? listing.getAuthor() : requester;
    }

    private boolean isRequester(User user) {
        return requester.getId().equals(user.getId());
    }

    // ----- Getters / setters -----

    public Long getId() {
        return id;
    }

    public Listing getListing() {
        return listing;
    }

    public void setListing(Listing listing) {
        this.listing = listing;
    }

    public User getRequester() {
        return requester;
    }

    public void setRequester(User requester) {
        this.requester = requester;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public List<Proposal> getProposals() {
        return proposals;
    }
}
