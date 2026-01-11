package org.example.service;
import org.example.dataAccess.MediaRepository;
import org.example.dataAccess.RepositoryInterfaces.MediaRepositoryInterface;
import org.example.exception.InvalidInputException;
import org.example.exception.UnauthorizedOperationException;
import org.example.models.entity.MediaEntry;
import org.example.models.enums.Genre;
import org.example.models.enums.MediaType;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class MediaService {

    private MediaRepositoryInterface mediaRepository;

    public MediaService() {
        this.mediaRepository = new MediaRepository();
    }

    // Für UnitTests
    public MediaService(MediaRepositoryInterface mediaRepository) {
        this.mediaRepository = mediaRepository;
    }

    public MediaEntry createNewMediaEntry(MediaEntry request) throws SQLException {
        validateCreateRequest(request); //Class: MediaValidator

        // Neues MediaEntry zusammenbauen
        MediaEntry entry = new MediaEntry(
                null,
                request.getTitle(),
                request.getMediaType(),
                request.getDescription(),
                request.getReleaseYear(),
                request.getAgeRestriction(),
                request.getGenres(),
                request.getCreatedBy()
        );

        // In DB speichern
        return mediaRepository.insert(entry);
    }

    public List<MediaEntry> readMediaEntry(UUID userId) throws SQLException {
        return mediaRepository.findAllByUser(userId);
    }


    public MediaEntry updateMediaEntry(MediaEntry request) throws SQLException {
        UUID mediaId = request.getMediaId();

        if (request == null) throw new InvalidInputException("Request is null");
        if (mediaId == null) throw new InvalidInputException("mediaId is required for update");

        //existierendes Objekt laden
        MediaEntry existing = mediaRepository.findById(mediaId);
        if (existing == null) {
            throw new InvalidInputException("Media entry not found");
        }

        // Ownership prüfen
        if (!isEditableByUser(request.getCreatedBy(), existing)) {
            throw new UnauthorizedOperationException("You are not allowed to update this media entry");
        }

        // nur Felder überschreiben, die im Request nicht null sind
        // (createdBy bleibt fix)
        if (request.getTitle() != null) existing.setTitle(request.getTitle());
        if (request.getDescription() != null) existing.setDescription(request.getDescription());
        if (request.getMediaType() != null) existing.setMediaType(request.getMediaType());
        if (request.getReleaseYear() != null) existing.setReleaseYear(request.getReleaseYear());
        if (request.getAgeRestriction() != null) existing.setAgeRestriction(request.getAgeRestriction());


        // Repository kümmert sich auch um Genres, wenn nötig
        mediaRepository.updateEntry(existing, request.getGenres());

        // Neue Daten zurückgeben
        return mediaRepository.findById(mediaId);
    }

    public MediaEntry deleteMediaEntry(UUID mediaId, UUID userId) throws SQLException {
        // Existenz & Ownership prüfen
        MediaEntry existing = mediaRepository.findById(mediaId);
        if (existing == null) {
            throw new InvalidInputException("Media entry not found");
        }
        if (!isEditableByUser(userId, existing)) {
            throw new UnauthorizedOperationException("Not your media entry");
        }

        // Löschen
        mediaRepository.deleteById(mediaId);

        return existing;
    }

    public List<MediaEntry> searchMedia(
            String title,
            Genre genre,
            MediaType mediaType,
            Integer minYear,
            Integer maxAge,
            Double minRating,
            String sortBy
    ) throws SQLException {

        if (minRating != null && (minRating < 1 || minRating > 5)) {
            throw new InvalidInputException("Rating must be between 1 and 5");
        }

        return mediaRepository.search(
                title, genre, mediaType, minYear, maxAge, minRating, sortBy
        );
    }


    private boolean isEditableByUser(UUID userId,  MediaEntry media) {
        return media.getCreatedBy().equals(userId);
    }

    private void validateCreateRequest(MediaEntry request) {
        if (request == null) throw new InvalidInputException("Request is null");
        if (request.getTitle() == null || request.getTitle().isEmpty())
            throw new InvalidInputException("Title is required");
        if (request.getMediaType() == null)
            throw new InvalidInputException("Media type is required");
        if (request.getAgeRestriction() < 0 || request.getAgeRestriction() > 21)
            throw new InvalidInputException("Age restriction must be between 0 and 21");
    }

}
