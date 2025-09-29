package org.example.models.dto.request;

public class RegistrationRequest {
    private String username;
    private String password;
    private String firstName;
    private String lastName;

    // Konstruktoren
    public RegistrationRequest() {}

    public RegistrationRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getters und Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    // Validation Helper
    public boolean isValid() {
        return username != null && !username.trim().isEmpty() &&
                password != null && !password.trim().isEmpty() &&
                username.length() >= 3 && username.length() <= 50 &&
                password.length() >= 6;
    }
}