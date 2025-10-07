package org.example.models.dto.response;

import java.util.UUID;

public class LoginResponse {
    private String token;
    private String message;
    private UUID userId;


    public LoginResponse(String token, String message) {
        this.token = token;
        this.message = message;
    }

    public LoginResponse(String token, String message, UUID userId) {
        this.token = token;
        this.message = message;
        this.userId = userId;
    }

    // Getters und Setters
    public String getToken() { return token; }

    public String getMessage() { return message; }

    public UUID getUserId() { return userId; }
}