package com.drawingapp.repository;

import com.drawingapp.model.*;
import javafx.scene.paint.Color;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DrawingRepository {

    public DrawingRepository() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("CREATE TABLE IF NOT EXISTS drawings (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "name VARCHAR(255) NOT NULL," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            stmt.execute("CREATE TABLE IF NOT EXISTS shapes (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "drawing_id INT," +
                    "type VARCHAR(50) NOT NULL," +
                    "data TEXT NOT NULL," +
                    "FOREIGN KEY(drawing_id) REFERENCES drawings(id))");

        } catch (SQLException e) {
            System.err.println("Schema error: " + e.getMessage());
        }
    }

    public int saveDrawing(String name, List<IShape> shapes) throws SQLException {
        int drawingId = -1;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO drawings(name) VALUES(?)",
                     Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) drawingId = keys.getInt(1);
        }

        if (drawingId == -1) throw new SQLException("Échec création drawing");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO shapes(drawing_id, type, data) VALUES(?,?,?)")) {

            for (IShape shape : shapes) {
                ps.setInt(1, drawingId);
                ps.setString(2, shape.getType());
                ps.setString(3, shape.serialize());
                ps.addBatch();
            }
            ps.executeBatch();
        }

        return drawingId;
    }

    public List<String[]> listDrawings() throws SQLException {
        List<String[]> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT id, name, created_at FROM drawings ORDER BY created_at DESC")) {
            while (rs.next()) {
                result.add(new String[]{
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("created_at")
                });
            }
        }
        return result;
    }

    public List<IShape> loadDrawing(int drawingId) throws SQLException {
        List<IShape> shapes = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT data FROM shapes WHERE drawing_id=?")) {
            ps.setInt(1, drawingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    IShape shape = deserialize(rs.getString("data"));
                    if (shape != null) shapes.add(shape);
                }
            }
        }
        return shapes;
    }

    private IShape deserialize(String data) {
        String[] parts = data.split(",");
        try {
            Color color = Color.valueOf(parts[parts.length - 1]);
            return switch (parts[0]) {
                case "RECTANGLE" -> new RectangleShape(
                        Double.parseDouble(parts[1]), Double.parseDouble(parts[2]),
                        Double.parseDouble(parts[3]), Double.parseDouble(parts[4]), color);
                case "CIRCLE" -> new CircleShape(
                        Double.parseDouble(parts[1]), Double.parseDouble(parts[2]),
                        Double.parseDouble(parts[3]), color);
                case "LINE" -> new LineShape(
                        Double.parseDouble(parts[1]), Double.parseDouble(parts[2]),
                        Double.parseDouble(parts[3]), Double.parseDouble(parts[4]), color);
                default -> null;
            };
        } catch (Exception e) {
            return null;
        }
    }
}