package org.echangedetemps.discussion.dto;

import org.echangedetemps.discussion.Discussion;
import org.echangedetemps.discussion.Message;
import org.echangedetemps.user.User;

/** One line of "my discussions": the listing, the other person, the last message. */
public record DiscussionSummary(
        Long id,
        ListingSummary listing,
        ParticipantSummary otherParticipant,
        MessageResponse lastMessage
) {

    public static DiscussionSummary from(Discussion discussion, User me, Message lastMessage) {
        return new DiscussionSummary(
                discussion.getId(),
                ListingSummary.from(discussion.getListing()),
                ParticipantSummary.from(discussion.otherParticipant(me)),
                lastMessage == null ? null : MessageResponse.from(lastMessage)
        );
    }
}
