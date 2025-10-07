package org.example.models.dto.response;

import java.util.UUID;

public class RegistrationResponse {
    private UUID id;
    private String username;
    private String message;

    // Konstruktor
    public RegistrationResponse(UUID id, String username, String message) {
        this.id = id;
        this.username = username;
        this.message = message;
    }

    // Getters und Setters
    public UUID getId() { return id; }

    public String getUsername() { return username; }

    public String getMessage() { return message; }
}

