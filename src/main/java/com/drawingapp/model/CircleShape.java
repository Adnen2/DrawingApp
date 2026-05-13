package com.drawingapp.model;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class CircleShape implements IShape {
    private double centerX, centerY, radius;
    private Color color;

    public CircleShape(double centerX, double centerY, double radius, Color color) {
        this.centerX = centerX; this.centerY = centerY;
        this.radius = radius; this.color = color;
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.setStroke(color);
        gc.setLineWidth(2);
        gc.strokeOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
    }

    @Override
    public void erase(GraphicsContext gc) {
        gc.clearRect(centerX - radius - 3, centerY - radius - 3,
                radius * 2 + 6, radius * 2 + 6);
    }

    @Override
    public boolean contains(double px, double py) {
        double dx = px - centerX, dy = py - centerY;
        return Math.sqrt(dx * dx + dy * dy) <= radius;
    }

    @Override public String getType() { return "CIRCLE"; }

    @Override
    public String serialize() {
        return String.format("CIRCLE,%.1f,%.1f,%.1f,%s",
                centerX, centerY, radius, color.toString());
    }
}