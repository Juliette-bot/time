package org.echangedetemps.user.dto;

import org.echangedetemps.user.Role;
import org.echangedetemps.user.User;

/**
 * What the front-end receives for the logged-in user.
 * Never contains the password hash.
 */
public record UserResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        String postalCode,
        Role role
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPostalCode(),
                user.getRole()
        );
    }
}
