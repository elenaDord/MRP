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

    public String getPassword() { return password; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

}