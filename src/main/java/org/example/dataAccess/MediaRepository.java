package org.example.dataAccess;

import org.example.models.entity.MediaEntry;
import org.example.models.enums.Genre;
import org.example.models.enums.MediaType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MediaRepository implements DataBaseInstace {

     // Insertiert ein MediaEntry (Haupttabelle) und legt dann die Genres in media_entry_genres an.
     // Gibt die generierte media_id zurück.

    public UUID insert(MediaEntry entry) throws SQLException {
        String sql = """
                INSERT INTO media_entries
                        (title, description, media_type, release_year, age_restriction, created_by, creation_date)
                VALUES (?, ?, CAST(? AS media_type), ?, ?, ?, ?)
                RETURNING id
                """;


        UUID mediaId = db.insertReturningId(sql,
                entry.getTitle(),
                entry.getDescription(),
                entry.getMediaType() != null ? entry.getMediaType().name() : null,
                entry.getReleaseYear(),
                entry.getAgeRestriction(),
                entry.getCreatedBy(),
                entry.getCreationDate()
        );

        // Genres (falls vorhanden) eintragen
        if (entry.getGenres() != null && !entry.getGenres().isEmpty()) {
            replaceGenresForMedia(mediaId, entry.getGenres());
        }

        return mediaId;
    }

     //Findet alle MediaEntries des Users (inkl. Genres).
    public List<MediaEntry> findAllByUser(UUID userId) throws SQLException {
        String sql = """
            SELECT id, title, description, media_type, release_year,
                   age_restriction, created_by, creation_date
            FROM media_entries
            WHERE created_by = ?
            ORDER BY creation_date DESC
            """;

        List<MediaEntry> mediaList = new ArrayList<>();

        try (ResultSet rs = db.query(sql, userId)) {
            while (rs.next()) {
                MediaEntry media = mapResultSetToMediaEntry(rs);
                // Genres laden
                media.setGenres(loadGenres(media.getMediaID()));
                mediaList.add(media);
            }
        }

        return mediaList;
    }

     // Findet eine MediaEntry anhand der mediaId; gibt null wenn nicht gefunden.
    public MediaEntry findById(UUID mediaId) throws SQLException {
        String sql = """
            SELECT id, title, description, media_type, release_year,
                   age_restriction, created_by, creation_date
            FROM media_entries
            WHERE id = ?
            """;

        try (ResultSet rs = db.query(sql, mediaId)) {
            if (rs.next()) {
                MediaEntry media = mapResultSetToMediaEntry(rs);
                media.setGenres(loadGenres(media.getMediaID()));
                return media;
            } else {
                return null;
            }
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
                entry.getMediaID(),
                entry.getCreatedBy()
        );

        // Wenn affected == 0 -> entweder nicht existent oder gehört nicht zum user.
        // Service-Schicht sollte das behandeln (UnauthorizedOperationException)

        // Genres nur ersetzen, wenn genresList != null (Patch-Verhalten)
        if (genresList != null) {
            replaceGenresForMedia(entry.getMediaID(), genresList);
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
    private MediaEntry mapResultSetToMediaEntry(ResultSet rs) throws SQLException {
        MediaEntry media = new MediaEntry();;

        media.setMediaID(UUID.fromString(rs.getString("id")));
        media.setTitle(rs.getString("title"));
        media.setDescription(rs.getString("description"));

        String mediaTypeStr = rs.getString("media_type");
        media.setMediaType(MediaType.valueOf(mediaTypeStr));

        Integer year = (Integer) rs.getObject("release_year");  // erlaubt NULL
        media.setReleaseYear(year);

        media.setAgeRestriction(rs.getInt("age_restriction"));

        String createdByStr = rs.getString("created_by");
        media.setCreatedBy(UUID.fromString(createdByStr));


        return media;
    }

    // Lädt die Genres zu einer mediaId aus media_entry_genres.
    private List<Genre> loadGenres(UUID mediaId) throws SQLException {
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