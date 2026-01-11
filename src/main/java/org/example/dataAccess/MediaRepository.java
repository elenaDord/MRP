package org.example.dataAccess;

import org.example.dataAccess.RepositoryInterfaces.MediaRepositoryInterface;
import org.example.models.entity.MediaEntry;
import org.example.models.enums.Genre;
import org.example.models.enums.MediaType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MediaRepository implements MediaRepositoryInterface {

     // Insertiert ein MediaEntry (Haupttabelle) und legt dann die Genres in media_entry_genres an.
     // Gibt die generierte media_id zurück.
    public MediaEntry insert(MediaEntry entry) throws SQLException {
        String sql = """
            INSERT INTO media_entries
                    (title, description, media_type, release_year, age_restriction, created_by)
            VALUES (?, ?, CAST(? AS media_type), ?, ?, ?)
            RETURNING id
            """;

        UUID mediaId = db.insertReturningId(sql,
                entry.getTitle(),
                entry.getDescription(),
                entry.getMediaType() != null ? entry.getMediaType().name() : null, //verhindert eine NullPointerException
                entry.getReleaseYear(),
                entry.getAgeRestriction(),
                entry.getCreatedBy()
        );

        if (entry.getGenres() != null && !entry.getGenres().isEmpty()) {
            replaceGenresForMedia(mediaId, entry.getGenres());
        }

        return findById(mediaId);
    }


     //Findet alle MediaEntries des Users (inkl. Genres).
     public List<MediaEntry> findAllByUser(UUID userId) throws SQLException {
         String sql = """
        SELECT m.id, m.title, m.description, m.media_type, m.release_year,
               m.age_restriction, m.created_by,
               AVG(r.star_value) AS avg_rating
        FROM media_entries m
        LEFT JOIN rating r ON r.media_id = m.id
        WHERE m.created_by = ?
        GROUP BY m.id
        ORDER BY m.id
        """;

         List<MediaEntry> mediaList = new ArrayList<>();

         try (ResultSet rs = db.query(sql, userId)) {
             while (rs.next()) {
                 MediaEntry media = mapResultSetToMediaEntry(rs);
                 media.setGenres(loadGenres(media.getMediaId()));
                 mediaList.add(media);
             }
         }

         return mediaList;
     }


    // Findet eine MediaEntry anhand der mediaId; gibt null wenn nicht gefunden.
     public MediaEntry findById(UUID mediaId) throws SQLException {
         String sql = """
        SELECT m.id, m.title, m.description, m.media_type, m.release_year,
               m.age_restriction, m.created_by,
               AVG(r.star_value) AS avg_rating
        FROM media_entries m
        LEFT JOIN rating r ON r.media_id = m.id
        WHERE m.id = ?
        GROUP BY m.id
        """;

         try (ResultSet rs = db.query(sql, mediaId)) {
             if (rs.next()) {
                 MediaEntry media = mapResultSetToMediaEntry(rs);
                 media.setGenres(loadGenres(media.getMediaId()));
                 return media;
             }
             return null;
         }
     }



    //Update (Patch-Style): aktualisiert die Haupttabelle und -falls genresList != null- die Genres.
    public void updateEntry(MediaEntry entry, List<Genre> genresList) throws SQLException {
        String sql = """
            UPDATE media_entries
            SET title = ?, description = ?, media_type = CAST(? AS media_type), release_year = ?, age_restriction = ?
            WHERE id = ? AND created_by = ?
            """;


        int affected = db.update(sql,
                entry.getTitle(),
                entry.getDescription(),
                entry.getMediaType() != null ? entry.getMediaType().name() : null,
                entry.getReleaseYear(),
                entry.getAgeRestriction(),
                entry.getMediaId(),
                entry.getCreatedBy()
        );

        // Wenn affected == 0 -> entweder nicht existent oder gehört nicht zum user.
        // Service-Schicht behandelt das(UnauthorizedOperationException)
        // Genres nur ersetzen, wenn genresList != null (Patch-Verhalten)

        if (genresList != null) {
            replaceGenresForMedia(entry.getMediaId(), genresList);
        }
    }

    public void deleteById(UUID mediaId) throws SQLException {
        // Genres löschen
        String delGenres = "DELETE FROM media_entry_genres WHERE media_id = ?";
        db.update(delGenres, mediaId);

        // Haupttabelle löschen
        String delMain = "DELETE FROM media_entries WHERE id = ?";
        db.update(delMain, mediaId);
    }

    // =========================
    // Private Helper-Methoden
    // =========================

    // Mappt aktuelle ResultSet-Zeile zu einem MediaEntry-Objekt (ohne Genres).
    public MediaEntry mapResultSetToMediaEntry(ResultSet rs) throws SQLException {
        MediaEntry media = new MediaEntry();

        media.setMediaId(UUID.fromString(rs.getString("id")));
        media.setTitle(rs.getString("title"));
        media.setDescription(rs.getString("description"));
        media.setMediaType(MediaType.valueOf(rs.getString("media_type")));
        media.setReleaseYear((Integer) rs.getObject("release_year"));
        media.setAgeRestriction(rs.getInt("age_restriction"));
        media.setCreatedBy(UUID.fromString(rs.getString("created_by")));
        // AVG RATING
        double avg = rs.getDouble("avg_rating");
        if (!rs.wasNull()) {
            media.setAvgRating(avg);
        }

        return media;
    }

    // Lädt die Genres zu einer mediaId aus media_entry_genres.
    public List<Genre> loadGenres(UUID mediaId) throws SQLException {
        String sql = "SELECT genre FROM media_entry_genres WHERE media_id = ?";
        List<Object> raw = db.getValues(sql, mediaId);
        List<Genre> genres = new ArrayList<>(raw.size());
        for (Object o : raw) {
            if (o != null) {
                genres.add(Genre.valueOf(o.toString()));
            }
        }
        return genres;
    }

    public List<MediaEntry> search(
            String title,
            Genre genre,
            MediaType mediaType,
            Integer minYear,
            Integer maxAge,
            Double minRating,
            String sortBy
    ) throws SQLException {

        StringBuilder sql = new StringBuilder("""
        SELECT m.id, m.title, m.description, m.media_type, m.release_year,
               m.age_restriction, m.created_by,
               AVG(r.star_value) AS avg_rating
        FROM media_entries m
        LEFT JOIN rating r ON r.media_id = m.id
        """);

        List<Object> params = new ArrayList<>();
        List<String> where = new ArrayList<>();

        // title (partial)
        if (title != null && !title.isBlank()) {
            where.add("LOWER(m.title) LIKE ?");
            params.add("%" + title.toLowerCase() + "%");
        }

        // genre
        if (genre != null) {
            sql.append(" JOIN media_entry_genres g ON g.media_id = m.id ");
            where.add("g.genre = CAST(? AS genre)");
            params.add(genre.name());
        }

        // media type
        if (mediaType != null) {
            where.add("m.media_type = CAST(? AS media_type)");
            params.add(mediaType.name());
        }

        // release year
        if (minYear != null) {
            where.add("m.release_year >= ?");
            params.add(minYear);
        }

        // age restriction
        if (maxAge != null) {
            where.add("m.age_restriction <= ?");
            params.add(maxAge);
        }

        sql.append(" WHERE 1=1 ");
        if (!where.isEmpty()) {
            sql.append(" AND ").append(String.join(" AND ", where));
        }

        sql.append(" GROUP BY m.id ");

        // rating filter
        if (minRating != null) {
            sql.append(" HAVING AVG(r.star_value) >= ?");
            params.add(minRating);
        }

        // sorting
        sql.append(" ORDER BY ");
        if (sortBy == null) {
            sql.append("m.title ASC"); // Default-Sort
        } else {
            switch (sortBy) {
                case "title" -> sql.append("m.title ASC");
                case "year"  -> sql.append("m.release_year DESC");
                case "score" -> sql.append("avg_rating DESC NULLS LAST");
                default      -> sql.append("m.title ASC");
            }
        }

        List<MediaEntry> result = new ArrayList<>();

        try (ResultSet rs = db.query(sql.toString(), params.toArray())) {
            while (rs.next()) {
                MediaEntry m = mapResultSetToMediaEntry(rs);
                m.setGenres(loadGenres(m.getMediaId()));
                result.add(m);
            }
        }

        return result;
    }

    // Ersetzt die Genres für ein Media: löscht alte Einträge und fügt neue ein.
    // Wenn genresList leer ist, werden danach keine Genres existieren
    private void replaceGenresForMedia(UUID mediaId, List<Genre> genresList) throws SQLException {
        String deleteSql = "DELETE FROM media_entry_genres WHERE media_id = ?";
        db.update(deleteSql, mediaId);

        if (genresList != null && !genresList.isEmpty()) {
            String insertSql = "INSERT INTO media_entry_genres (media_id, genre) VALUES (?, CAST(? AS genre))";
            for (Genre g : genresList) {
                db.update(insertSql, mediaId, g.name());
            }
        }
    }

}