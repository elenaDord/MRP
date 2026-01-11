package org.example.service;

import org.example.dataAccess.UserRepository;
import org.example.dataAccess.LeaderboardRepository;
import org.example.models.entity.User;
import org.example.models.entity.UserStats;

import java.sql.SQLException;
import java.util.UUID;

public class UserService {

    private UserRepository userRepo = new UserRepository();
    private FavoriteService favoriteService = new FavoriteService();
    private RatingService ratingService = new RatingService();
    private LeaderboardRepository leaderboardRepo = new LeaderboardRepository();

    public User getUserProfile(UUID userId) throws SQLException {
        return userRepo.findProfileById(userId);
    }

    public User updateProfile(UUID userId, User profile) throws SQLException {
        return userRepo.updateProfile(
                userId,
                profile.getFirstName(),
                profile.getLastName()
        );
    }

    public UserStats getUserStats(UUID userId) throws SQLException {
        int ratings = ratingService.countRatingByUser(userId);
        int favorites = favoriteService.countFavoriteByUser(userId);
        int score = ratings * 3 + favorites;
        int rank = leaderboardRepo.getRankForUser(userId);

        return new UserStats(ratings, favorites, score, rank);
    }
}
