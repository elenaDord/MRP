package org.example.dataAccess.RepositoryInterfaces;

import org.example.models.entity.User;

import java.sql.SQLException;
import java.util.UUID;

public interface UserRepositoryInterface extends DataBaseInstace{
    public User findProfileById(UUID userId) throws SQLException;
    public User updateProfile(UUID userId, String firstName, String lastName) throws SQLException;
}
