package org.example.service;
import org.example.dataAccess.MediaRepository;
import org.example.exception.InvalidInputException;
import org.example.exception.UnauthorizedOperationException;
import org.example.models.dto.request.MediaRequest;
import org.example.models.entity.MediaEntry;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class MediaService {

    private MediaRepository mediaRepository = new MediaRepository();

    public MediaEntry createNewMediaEntry(MediaRequest request, UUID userId) throws SQLException {
        validateCreateRequest(request);

        // Neues MediaEntry zusammenbauen
        MediaEntry entry = new MediaEntry(
                UUID.randomUUID(),//Falsch Datenbank erstellt UUID selbst
                request.getTitle(),
                request.getMediaType(),
                request.getDescription(),
                request.getReleaseYear(),
                request.getAgeRestriction(),
                request.getGenres(),
                userId
        );

        // In DB speichern
        return mediaRepository.insert(entry);
    }

    public List<MediaEntry> readMediaEntry(UUID userId) throws SQLException {
        return mediaRepository.findAllByUser(userId);
    }


    public MediaEntry updateMediaEntry(MediaRequest request, UUID userId) throws SQLException {
        if (request == null) throw new InvalidInputException("Request is null");
        if (request.getMediaId() == null) throw new InvalidInputException("mediaId is required for update");

        UUID mediaId = request.getMediaId();

        //existierendes Objekt laden
        MediaEntry existing = mediaRepository.findById(mediaId);
        if (existing == null) {
            throw new InvalidInputException("Media entry not found");
        }

        // Ownership prüfen
        if (existing.getCreatedBy() == null || !existing.getCreatedBy().equals(userId)) {
            throw new UnauthorizedOperationException("You are not allowed to update this media entry");
        }

        // nur Felder überschreiben, die im Request nicht null sind
        // (creationDate und createdBy bleibt fix)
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
        if (!existing.getCreatedBy().equals(userId)) {
            throw new UnauthorizedOperationException("Not your media entry");
        }

        // Löschen
        mediaRepository.deleteById(mediaId);

        return existing;
    }

    private void validateCreateRequest(MediaRequest request) {
        if (request == null) throw new InvalidInputException("Request is null");
        if (request.getTitle() == null || request.getTitle().isEmpty())
            throw new InvalidInputException("Title is required");
        if (request.getMediaType() == null)
            throw new InvalidInputException("Media type is required");
        if (request.getAgeRestriction() < 0 || request.getAgeRestriction() > 21)
            throw new InvalidInputException("Age restriction must be between 0 and 21");
    }

}
