package com.drawingapp.model;

import javafx.scene.canvas.GraphicsContext;

public interface IShape {
    void draw(GraphicsContext gc);
    void erase(GraphicsContext gc);
    boolean contains(double x, double y);
    String getType();
    String serialize();
}