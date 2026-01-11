package org.example.dataAccess;

import org.example.dataAccess.RepositoryInterfaces.DataBaseInstace;
import org.example.dataAccess.RepositoryInterfaces.UserRepositoryInterface;
import org.example.models.entity.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class UserRepository implements UserRepositoryInterface {

    public User findProfileById(UUID userId) throws SQLException {
        ResultSet rs = db.query(
                "SELECT id, username, first_name, last_name FROM app_user WHERE id = ?",
                userId
        );

        if (rs.next()) {
            return new User(
                    rs.getObject("id", UUID.class),
                    rs.getString("username"),
                    rs.getString("last_name"),
                    rs.getString("first_name")
            );
        }
        return null;
    }

    public User updateProfile(UUID userId, String firstName, String lastName) throws SQLException {

        db.update(
                "UPDATE app_user SET first_name = ?, last_name = ? WHERE id = ?",
                firstName, lastName, userId
        );

        return findProfileById(userId);
    }

}
