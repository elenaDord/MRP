package org.example.models.dto.response;

public class LoginResponse {
    private String token;
    private String message;
    private String userId;

    // Konstruktoren
    public LoginResponse() {}

    public LoginResponse(String token, String message) {
        this.token = token;
        this.message = message;
    }

    public LoginResponse(String token, String message, String userId) {
        this.token = token;
        this.message = message;
        this.userId = userId;
    }

    // Getters und Setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}