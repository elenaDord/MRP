package org.example.models.entity;

import java.util.UUID;

public class LeaderboardEntry {
    private UUID userId;
    private String username;
    private int score;
    private int ratings;
    private int favorites;

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getRatings() {
        return ratings;
    }

    public void setRatings(int ratings) {
        this.ratings = ratings;
    }

    public int getFavorites() {
        return favorites;
    }

    public void setFavorites(int favorites) {
        this.favorites = favorites;
    }

    public LeaderboardEntry(UUID userId, String username, int score, int ratings, int favorites) {
        this.userId = userId;
        this.username = username;
        this.score = score;
        this.ratings = ratings;
        this.favorites = favorites;
    }
}
