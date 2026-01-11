package org.example.models.dto.response;

import java.util.UUID;

public class RegistrationResponse {
    private UUID id;
    private String username;
    private String message;
    private String firstname;
    private String lastname;

    // Konstruktor
    public RegistrationResponse(UUID id, String username, String firstname, String lastname, String message) {
        this.id = id;
        this.username = username;
        this.firstname = firstname;
        this.lastname = lastname;
        this.message = message;
    }

    // Getters
    public UUID getId() { return id; }

    public String getUsername() { return username; }

    public String getMessage() { return message; }

    public String getFirstName() { return firstname; }

    public String getLastName() { return lastname; }
}

