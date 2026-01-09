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

        UUID favoriteId = favoriteRepository.insert(request);

        return favoriteRepository.findMediaByFavoriteId(favoriteId);
    }

    public MediaEntry removeFromFavorites(Favorite request) throws SQLException {
        if (request == null) throw new InvalidInputException("Request is null");

        UUID favoriteId = request.getFavoriteId(); // <-- stelle sicher, dass Favorite dieses Feld hat
        if (favoriteId == null) throw new InvalidInputException("favoriteId is required for deletion");

        // hole das Media über das Favorite
        MediaEntry mediaEntry = favoriteRepository.findMediaByFavoriteId(favoriteId);
        if (mediaEntry == null) throw new InvalidInputException("Media entry not found for given favoriteId");

        // Prüfe Besitz
        if (!mediaEntry.getCreatedBy().equals(request.getCreatedBy())) {
            throw new UnauthorizedOperationException("Media Entry was not favored by this user");
        }

        favoriteRepository.deleteById(favoriteId);

        return mediaEntry;
    }


    public List<MediaEntry> readFavorites(UUID favoredBy) throws SQLException {

        List<UUID> favoriteIds = favoriteRepository.findAllByUser(favoredBy);
        List<MediaEntry> mediaEntries = new ArrayList<>();

        for (UUID favoriteId : favoriteIds) {
            mediaEntries.add(favoriteRepository.findMediaByFavoriteId(favoriteId));
        }

        return mediaEntries;
    }

    private void validateRequest(Favorite request) throws InvalidInputException {
        if (request == null) throw new InvalidInputException("Request is null");
        if (request.getMediaId() == null) throw new InvalidInputException("mediaId is required for update");
    }

}

