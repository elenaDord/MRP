package org.example.dataAccess;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Database {
    private static Database instance; // static instance, Dadurch teilen sich alle Teile der Anwendung dieselbe DB-Verbindung
    private Connection connection;

    private final String URL = "jdbc:postgresql://localhost:5433/mrp_db";
    private final String USER = "postgres";
    private final String PASSWORD = "postgres";

    // Private constructor prevents instantiation from outside
    private Database() {
        connect();
    }

    // Static method to get the singleton instance
    public static synchronized Database getInstance() { //synchronized stellt sicher, dass sie auch thread-sicher ist
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    private void connect() {
        try {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connected to PostgreSQL database!");
        } catch (SQLException e) {
            System.err.println("Connection failed: " + e.getMessage());
            throw new RuntimeException("Failed to connect to database", e);
        }
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connect();
            }
        } catch (SQLException e) {
            connect();
        }
        return connection;
    }

    // Execute a query and return ResultSet
    public ResultSet query(String sql, Object... params) throws SQLException {
        PreparedStatement stmt = prepareStatement(sql, params);
        return stmt.executeQuery();
    }

    // Execute an update (INSERT, UPDATE, DELETE) and return affected rows
    public int update(String sql, Object... params) throws SQLException {
        PreparedStatement stmt = prepareStatement(sql, params);
        return stmt.executeUpdate();
    }

    // Insert und automatisch generierte ID zurückbekommen
    public UUID insertReturningId(String sql, Object... params) throws SQLException {
        // Füge RETURNING id hinzu
        if (!sql.toLowerCase().contains("returning")) {
            sql += " RETURNING id";
        }

        try (PreparedStatement stmt = prepareStatement(sql, params);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return UUID.fromString(rs.getString("id"));
            } else {
                throw new SQLException("Insert failed, no ID returned");
            }
        }
    }


    // Execute an INSERT with provided ID (for special cases)
    public void insertWithId(String sql, Object... params) throws SQLException {
        PreparedStatement stmt = prepareStatement(sql, params);
        int affectedRows = stmt.executeUpdate();

        if (affectedRows == 0) {
            throw new SQLException("Insert failed, no rows affected.");
        }
    }

    // Check if a record exists
    public boolean exists(String sql, Object... params) throws SQLException {
        try (ResultSet rs = query(sql, params)) {
            return rs.next();
        }
    }

    // Get a single value
    public Object getValue(String sql, Object... params) throws SQLException {
        try (ResultSet rs = query(sql, params)) {
            if (rs.next()) {
                return rs.getObject(1);
            }
            return null;
        }
    }

    // Get a list of values
    public List<Object> getValues(String sql, Object... params) throws SQLException {
        List<Object> values = new ArrayList<>();
        try (ResultSet rs = query(sql, params)) {
            while (rs.next()) {
                values.add(rs.getObject(1));
            }
        }
        return values;
    }

    // Helper method to create a PreparedStatement with parameters safely set
    // This prevents SQL injection by using parameterized queries instead of string concatenation
    private PreparedStatement prepareStatement(String sql, Object... params) throws SQLException {
        PreparedStatement stmt = getConnection().prepareStatement(sql); //← Methode aus der Connection-Klasse (java.sql),  Erstellt ein PreparedStatement mit Platzhaltern (?) im SQL-String
        setParameters(stmt, params); //Füllt die Platzhalter mit Werten
        return stmt;
    }

    // Safely binds parameter values to the PreparedStatement placeholders (?)
    private void setParameters(PreparedStatement stmt, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]); // Wichtig: JDBC-Indizes beginnen bei 1!
        }
    }


    /*// Transaction support - begins a new transaction by disabling auto-commit
    // Use this when you need multiple operations to succeed or fail as a unit
    public void beginTransaction() throws SQLException {
        getConnection().setAutoCommit(false);
    }*/

    /*// Commits the current transaction, making all changes permanent
    // Re-enables auto-commit for future non-transactional operations
    public void commit() throws SQLException {
        getConnection().commit();
        getConnection().setAutoCommit(true);
    }

    // Rolls back the current transaction, undoing all changes since beginTransaction()
    // Use this in catch blocks when an error occurs during a transaction
    public void rollback() throws SQLException {
        getConnection().rollback();
        getConnection().setAutoCommit(true);
    }*/

    /*// Helper method to get UUID from ResultSet by column name
    // Safely converts string representation back to UUID object, handling nulls
    public UUID getUUID(ResultSet rs, String columnName) throws SQLException {
        String uuidString = rs.getString(columnName);
        return uuidString != null ? UUID.fromString(uuidString) : null;
    }
*/

    // Closes the database connection cleanly
    // Always call this when your application shuts down to free resources
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
}
}