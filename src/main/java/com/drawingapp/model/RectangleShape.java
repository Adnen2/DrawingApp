package com.drawingapp.model;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class RectangleShape implements IShape {
    private double x, y, width, height;
    private Color color;

    public RectangleShape(double x, double y, double width, double height, Color color) {
        this.x = x; this.y = y;
        this.width = width; this.height = height;
        this.color = color;
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.setStroke(color);
        gc.setLineWidth(2);
        gc.strokeRect(x, y, width, height);
    }

    @Override
    public void erase(GraphicsContext gc) {
        gc.clearRect(x - 2, y - 2, width + 4, height + 4);
    }

    @Override
    public boolean contains(double px, double py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }

    @Override public String getType() { return "RECTANGLE"; }

    @Override
    public String serialize() {
        return String.format("RECTANGLE,%.1f,%.1f,%.1f,%.1f,%s",
                x, y, width, height, color.toString());
    }
}