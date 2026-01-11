package org.example.dataAccess;

import org.example.dataAccess.RepositoryInterfaces.DataBaseInstace;
import org.example.models.entity.MediaEntry;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RecommendationRepository implements DataBaseInstace {

    private final MediaRepository mediaRepository = new MediaRepository();

    public List<MediaEntry> findRecommendationsForUser(UUID userId)
            throws SQLException {

        String sql = """
        SELECT
            me.id,
            me.title,
            me.description,
            me.media_type,
            me.release_year,
            me.age_restriction,
            me.created_by,
            COUNT(*) AS genre_match_count
        FROM media_entries me
        JOIN media_entry_genres meg ON me.id = meg.media_id
        WHERE meg.genre IN (
            SELECT meg2.genre
            FROM rating r
            JOIN media_entry_genres meg2 ON r.media_id = meg2.media_id
            WHERE r.created_by = ?
              AND r.star_value >= 4
        )
        AND me.id NOT IN (
            SELECT media_id
            FROM rating
            WHERE created_by = ?
        )
        GROUP BY
            me.id,
            me.title,
            me.description,
            me.media_type,
            me.release_year,
            me.age_restriction,
            me.created_by
        ORDER BY genre_match_count DESC
        LIMIT 10
    """;

        List<MediaEntry> result = new ArrayList<>();

        try (ResultSet rs = db.query(sql, userId, userId)) {
            while (rs.next()) {
                MediaEntry media = mediaRepository.mapResultSetToMediaEntry(rs);
                media.setGenres(
                        mediaRepository.loadGenres(media.getMediaId())
                );
                result.add(media);
            }
        }

        return result;
    }


}
