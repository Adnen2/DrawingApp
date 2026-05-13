package com.drawingapp.logger;

import com.drawingapp.repository.DatabaseConnection;
import java.sql.*;

public class DatabaseLogStrategy implements ILogStrategy {

    public DatabaseLogStrategy() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("CREATE TABLE IF NOT EXISTS logs (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "message TEXT NOT NULL," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

        } catch (SQLException e) {
            System.err.println("Log table error: " + e.getMessage());
        }
    }

    @Override
    public void log(String message) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO logs(message) VALUES(?)")) {
            ps.setString(1, message);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("DB log error: " + e.getMessage());
        }
    }

    @Override
    public void close() {}
}