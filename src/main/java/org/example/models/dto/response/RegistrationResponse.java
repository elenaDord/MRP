package org.example.models.dto.response;

public class RegistrationResponse {
    private String id;
    private String username;
    private String message;

    // Konstruktoren
    public RegistrationResponse() {}

    public RegistrationResponse(String id, String username, String message) {
        this.id = id;
        this.username = username;
        this.message = message;
    }

    // Getters und Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}

