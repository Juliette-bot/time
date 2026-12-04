package org.echangedetemps.listing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** What an admin sends to reject a listing: the reason is shown to its author. */
public record RejectListingRequest(

        @NotBlank(message = "Le motif du refus est obligatoire")
        @Size(max = 1000, message = "Le motif ne doit pas dépasser 1000 caractères")
        String reason
) {
}
