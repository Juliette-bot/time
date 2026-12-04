package org.echangedetemps.discussion.dto;

import org.echangedetemps.user.User;

/** Public information about a participant: never the email or the postal code. */
public record ParticipantSummary(Long id, String firstName) {

    public static ParticipantSummary from(User user) {
        return new ParticipantSummary(user.getId(), user.getFirstName());
    }
}
