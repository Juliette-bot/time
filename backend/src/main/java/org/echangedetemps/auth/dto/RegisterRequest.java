package org.echangedetemps.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * What the front-end sends to create an account.
 * Validation messages are shown to users, so they are in French.
 * Password: at least 12 characters (CNIL recommendation),
 * at most 72 because bcrypt ignores everything after 72 bytes.
 */
public record RegisterRequest(

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "L'email n'est pas valide")
        @Size(max = 255, message = "L'email ne doit pas dépasser 255 caractères")
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 12, max = 72, message = "Le mot de passe doit contenir entre 12 et 72 caractères")
        String password,

        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 150, message = "Le prénom ne doit pas dépasser 150 caractères")
        String firstName,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 150, message = "Le nom ne doit pas dépasser 150 caractères")
        String lastName,

        @NotBlank(message = "Le code postal est obligatoire")
        @Pattern(regexp = "^[0-9]{5}$", message = "Le code postal doit contenir 5 chiffres")
        String postalCode
) {
}
