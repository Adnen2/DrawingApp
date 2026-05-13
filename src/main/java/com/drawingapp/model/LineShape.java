package com.drawingapp.model;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class LineShape implements IShape {
    private double x1, y1, x2, y2;
    private Color color;

    public LineShape(double x1, double y1, double x2, double y2, Color color) {
        this.x1 = x1; this.y1 = y1;
        this.x2 = x2; this.y2 = y2;
        this.color = color;
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.setStroke(color);
        gc.setLineWidth(2);
        gc.strokeLine(x1, y1, x2, y2);
    }

    @Override
    public void erase(GraphicsContext gc) {
        // Erase bounding box
        double minX = Math.min(x1, x2), minY = Math.min(y1, y2);
        double maxX = Math.max(x1, x2), maxY = Math.max(y1, y2);
        gc.clearRect(minX - 4, minY - 4, maxX - minX + 8, maxY - minY + 8);
    }

    @Override
    public boolean contains(double px, double py) {
        // Distance from point to segment
        double dx = x2 - x1, dy = y2 - y1;
        double len = Math.sqrt(dx * dx + dy * dy);
        if (len == 0) return false;
        double t = ((px - x1) * dx + (py - y1) * dy) / (len * len);
        t = Math.max(0, Math.min(1, t));
        double nearX = x1 + t * dx, nearY = y1 + t * dy;
        double dist = Math.sqrt((px - nearX) * (px - nearX) + (py - nearY) * (py - nearY));
        return dist <= 5;
    }

    @Override public String getType() { return "LINE"; }

    @Override
    public String serialize() {
        return String.format("LINE,%.1f,%.1f,%.1f,%.1f,%s",
                x1, y1, x2, y2, color.toString());
    }
}