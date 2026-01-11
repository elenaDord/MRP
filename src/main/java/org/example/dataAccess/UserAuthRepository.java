package org.example.dataAccess;

import org.example.dataAccess.RepositoryInterfaces.UserAuthRepositoryInterface;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class UserAuthRepository implements UserAuthRepositoryInterface {

    // Prüft, ob ein Benutzer existiert
    public boolean userExists(String username) throws SQLException {
        return db.exists(
                "SELECT id FROM app_user WHERE username = ?",
                username
        );
    }

    // Holt einen Benutzer mit Passwort-Hash
    public ResultSet findUserByUsername(String username) throws SQLException {
        return db.query(
                "SELECT id, password_hash FROM app_user WHERE username = ?",
                username
        );
    }

    // Speichert das Auth-Token für einen Benutzer
    public void saveAuthToken(UUID token, UUID userId) throws SQLException {
        db.update(
                "INSERT INTO auth_token (token, user_id, expires_at) " +
                        "VALUES (?, ?, now() + interval '7 days') " +
                        "ON CONFLICT (user_id) DO UPDATE SET " +
                        "token = (?), " +
                        "expires_at = now() + interval '7 days'",
                token, userId, token
        );
    }


    // Speichert einen neuen User bei der Registrierung und gibt die UUID zurück
    public UUID saveUser(String username,
                         String passwordHash,
                         String firstName,
                         String lastName) throws SQLException {

        return db.insertReturningId(
                """
                INSERT INTO app_user (username, password_hash, first_name, last_name)
                VALUES (?, ?, ?, ?)
                """,
                username,
                passwordHash,
                firstName,   // kann null sein → OK
                lastName    // kann null sein → OK
        );
    }

    public UUID validateUser(UUID token) throws SQLException {

        ResultSet rs = db.query(
                "SELECT user_id FROM auth_token WHERE token = ? AND expires_at > NOW()",
                token
        );

        if (rs.next()) {
            return rs.getObject("user_id", UUID.class); // direkt als UUID holen
        }
        return null;
    }

}

