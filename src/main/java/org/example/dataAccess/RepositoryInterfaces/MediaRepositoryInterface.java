package org.example.dataAccess.RepositoryInterfaces;

import org.example.models.entity.MediaEntry;
import org.example.models.enums.Genre;
import org.example.models.enums.MediaType;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public interface MediaRepositoryInterface extends DataBaseInstace {
    MediaEntry insert(MediaEntry entry) throws SQLException;
    List<MediaEntry> findAllByUser(UUID userId) throws SQLException;
    MediaEntry findById(UUID mediaId) throws SQLException;
    void updateEntry(MediaEntry entry, List<Genre> genres) throws SQLException;
    void deleteById(UUID mediaId) throws SQLException;
    List<MediaEntry> search(
            String title,
            Genre genre,
            MediaType mediaType,
            Integer minYear,
            Integer maxAge,
            Double minRating,
            String sortBy
    ) throws SQLException;

}
