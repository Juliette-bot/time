package org.echangedetemps.discussion.dto;

import org.echangedetemps.discussion.Message;

import java.time.Instant;

public record MessageResponse(Long id, ParticipantSummary author, String content, Instant sentAt) {

    public static MessageResponse from(Message message) {
        return new MessageResponse(
                message.getId(),
                ParticipantSummary.from(message.getAuthor()),
                message.getContent(),
                message.getSentAt()
        );
    }
}
