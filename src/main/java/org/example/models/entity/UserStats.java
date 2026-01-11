package org.example.models.entity;

public class UserStats {
    private int ratingCount;
    private int favoriteCount;
    private int activityScore;
    private int leaderboardRank;

    public void setFavoriteCount(int favoriteCount) {
        this.favoriteCount = favoriteCount;
    }

    public void setRatingCount(int ratingCount) {
        this.ratingCount = ratingCount;
    }

    public void setActivityScore(int activityScore) {
        this.activityScore = activityScore;
    }

    public void setLeaderboardRank(int leaderboardRank) {
        this.leaderboardRank = leaderboardRank;
    }

    public int getFavoriteCount() {
        return favoriteCount;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    public int getActivityScore() {
        return activityScore;
    }

    public int getLeaderboardRank() {
        return leaderboardRank;
    }

    public UserStats(int ratingCount, int favoriteCount,
                     int activityScore, int leaderboardRank) {
        this.ratingCount = ratingCount;
        this.favoriteCount = favoriteCount;
        this.activityScore = activityScore;
        this.leaderboardRank = leaderboardRank;
    }
}
