package org.echangedetemps.discussion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Contacting the author of a listing: the first message is mandatory. */
public record StartDiscussionRequest(

        @NotNull(message = "L'annonce est obligatoire")
        Long listingId,

        @NotBlank(message = "Le message est obligatoire")
        @Size(max = 2000, message = "Le message ne doit pas dépasser 2000 caractères")
        String content
) {
}
