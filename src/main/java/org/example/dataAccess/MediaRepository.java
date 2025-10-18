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
                (title, description, media_type, release_date, age_restriction, created_by, creation_date)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            RETURNING media_id
            """;

        UUID mediaId = db.insertReturningId(sql,
                entry.getTitle(),
                entry.getDescription(),
                entry.getMediaType() != null ? entry.getMediaType().name() : null,
                entry.getReleaseDate(),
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
            SELECT media_id, title, description, media_type, release_date,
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
            SELECT media_id, title, description, media_type, release_date,
                   age_restriction, created_by, creation_date
            FROM media_entries
            WHERE media_id = ?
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
            SET title = ?, description = ?, media_type = ?, release_date = ?, age_restriction = ?
            WHERE media_id = ? AND created_by = ?
            """;

        int affected = db.update(sql,
                entry.getTitle(),
                entry.getDescription(),
                entry.getMediaType() != null ? entry.getMediaType().name() : null,
                entry.getReleaseDate(),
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
        String delMain = "DELETE FROM media_entries WHERE media_id = ?";
        db.update(delMain, mediaId);
    }

    // =========================
    // Private Helper-Methoden
    // =========================

    // Mappt aktuelle ResultSet-Zeile zu einem MediaEntry-Objekt (ohne Genres).
    private MediaEntry mapResultSetToMediaEntry(ResultSet rs) throws SQLException {
        MediaEntry media = new MediaEntry();

        media.setMediaID(UUID.fromString(rs.getString("media_id")));
        media.setTitle(rs.getString("title"));
        media.setDescription(rs.getString("description"));

        String mediaTypeStr = rs.getString("media_type");
        media.setMediaType(MediaType.valueOf(mediaTypeStr));

        Timestamp releaseTs = rs.getTimestamp("release_date");
        media.setReleaseDate(releaseTs.toLocalDateTime());

        media.setAgeRestriction(rs.getInt("age_restriction"));

        String createdByStr = rs.getString("created_by");
        media.setCreatedBy(UUID.fromString(createdByStr));

        Timestamp creationTs = rs.getTimestamp("creation_date");
        media.setCreationDate(creationTs.toLocalDateTime());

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
        // Löschen
        String deleteSql = "DELETE FROM media_entry_genres WHERE media_id = ?";
        db.update(deleteSql, mediaId);

        // Einfügen (wenn Liste nicht leer)
        if (genresList != null && !genresList.isEmpty()) {
            String insertSql = "INSERT INTO media_entry_genres (media_id, genre) VALUES (?, ?)";
            for (Genre g : genresList) {
                db.update(insertSql, mediaId, g.name());
            }
        }
    }
}