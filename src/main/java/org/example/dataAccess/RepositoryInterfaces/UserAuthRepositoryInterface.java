package org.example.dataAccess.RepositoryInterfaces;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public interface UserAuthRepositoryInterface extends DataBaseInstace{
    public boolean userExists(String username) throws SQLException;
    public ResultSet findUserByUsername(String username) throws SQLException;
    public void saveAuthToken(UUID token, UUID userId) throws SQLException;
    public UUID saveUser(String username, String passwordHash) throws SQLException;
    public UUID validateUser(UUID token) throws SQLException;
}
