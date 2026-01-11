package org.example.models.entity;

import java.util.UUID;

public class User {

    private UUID userID;
    private String firstName;
    private String lastName;
    private String username;

    public User() {}

    public User(UUID userID, String username, String lastName, String firstName) {
        this.userID = userID;
        this.username = username;
        this.lastName = lastName;
        this.firstName = firstName;
    }

    public UUID getUserID() {
        return userID;
    }

    public String getUsername() {
        return username;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setUserID(UUID userID) {
        this.userID = userID;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
