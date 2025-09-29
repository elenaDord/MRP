package org.example.models.entity;

public class User {

    private String userID;
    private String firstName;
    private String lastName;
    private String username;
    private String passwordHash;

    public User(String userID, String passwordHash, String username, String lastName, String firstName) {
        this.userID = userID;
        this.passwordHash = passwordHash;
        this.username = username;
        this.lastName = lastName;
        this.firstName = firstName;
    }

    public String getUserID() {
        return userID;
    }

    public String getUsername() {
        return username;
    }

}
