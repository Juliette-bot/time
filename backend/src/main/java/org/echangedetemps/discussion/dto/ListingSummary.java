package org.echangedetemps.discussion.dto;

import org.echangedetemps.listing.Listing;
import org.echangedetemps.listing.ListingStatus;

/** The listing a discussion is about, in short. */
public record ListingSummary(Long id, String title, ListingStatus status) {

    public static ListingSummary from(Listing listing) {
        return new ListingSummary(listing.getId(), listing.getTitle(), listing.getStatus());
    }
}
