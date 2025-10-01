package org.example.repository;

public class MockUserRepository {

    private String mockUserName = "user123";
    private String mockPassword = "password123"; // würde normal gehasht in DB stehen
    private String mockUserId = "0189e8c6-6b1b-7def-b95b-6f2b8cdffd5a";

    public String getUserId() {
        return mockUserId;
    }

    public boolean validateCredentials(String username, String password) {
        return mockUserName.equals(username) && mockPassword.equals(password);
    }

    public boolean userExists(String username) {
        return mockUserName.equals(username);
    }
}
