package org.example.service;

import org.example.dataAccess.RepositoryInterfaces.FavoriteRepositoryInterface;
import org.example.exception.InvalidInputException;
import org.example.exception.UnauthorizedOperationException;
import org.example.models.entity.Favorite;
import org.example.models.entity.MediaEntry;
import org.example.dataAccess.MediaRepository;
import org.example.dataAccess.FavoriteRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FavoriteService {
    private FavoriteRepositoryInterface favoriteRepository;

    public FavoriteService() {
        this.favoriteRepository = new FavoriteRepository();
    }

    // Für UnitTests
    public FavoriteService(FavoriteRepositoryInterface favoriteRepository) {
        this.favoriteRepository = favoriteRepository;
    }

    public MediaEntry addToFavorites(Favorite request) throws SQLException {
        validateRequest(request);

        if (!favoriteRepository.existsByUserAndMedia(
                request.getCreatedBy(),
                request.getMediaId()
        )) {
            favoriteRepository.insert(request);
        }

        return favoriteRepository.findMediaByMediaId(request.getMediaId());
    }


    public MediaEntry removeFromFavorites(Favorite request) throws SQLException {
        if (request == null) {
            throw new InvalidInputException("Request is null");
        }

        UUID userId = request.getCreatedBy();
        UUID mediaId = request.getMediaId();

        if (userId == null) {
            throw new InvalidInputException("userId is required");
        }

        if (mediaId == null) {
            throw new InvalidInputException("mediaId is required for deletion");
        }

        // Prüfen, ob dieses Favorite überhaupt existiert
        boolean exists = favoriteRepository.existsByUserAndMedia(userId, mediaId);
        if (!exists) {
            throw new InvalidInputException("Media is not favorited by this user");
        }

        // Media holen (für Response)
        MediaEntry mediaEntry = favoriteRepository.findMediaByMediaId(mediaId);
        if (mediaEntry == null) {
            throw new InvalidInputException("Media entry not found");
        }

        // Favorite löschen
        favoriteRepository.deleteByUserAndMedia(userId, mediaId);

        return mediaEntry;
    }


    public List<MediaEntry> readFavorites(UUID userId) throws SQLException {
        return favoriteRepository.findFavoritesByUser(userId);
    }


    private void validateRequest(Favorite request) throws InvalidInputException {
        if (request == null) throw new InvalidInputException("Request is null");
        if (request.getMediaId() == null) throw new InvalidInputException("mediaId is required for update");
    }

    public int countFavoriteByUser(UUID userId) throws SQLException {
        return favoriteRepository.countFavoriteByUser(userId);
    }
}

