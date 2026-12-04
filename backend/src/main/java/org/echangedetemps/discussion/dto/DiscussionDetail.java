package org.echangedetemps.discussion.dto;

import org.echangedetemps.discussion.Discussion;
import org.echangedetemps.discussion.Message;
import org.echangedetemps.user.User;

import java.util.List;

/** A discussion with all its messages, oldest first. */
public record DiscussionDetail(
        Long id,
        ListingSummary listing,
        ParticipantSummary otherParticipant,
        List<MessageResponse> messages
) {

    public static DiscussionDetail from(Discussion discussion, User me, List<Message> messages) {
        return new DiscussionDetail(
                discussion.getId(),
                ListingSummary.from(discussion.getListing()),
                ParticipantSummary.from(discussion.otherParticipant(me)),
                messages.stream().map(MessageResponse::from).toList()
        );
    }
}
