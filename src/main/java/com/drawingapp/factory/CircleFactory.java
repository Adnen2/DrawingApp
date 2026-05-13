package com.drawingapp.factory;

import com.drawingapp.model.CircleShape;
import com.drawingapp.model.IShape;
import javafx.scene.paint.Color;

public class CircleFactory extends ShapeFactory {
    @Override
    public IShape createShape(double x1, double y1, double x2, double y2, Color color) {
        double dx = x2 - x1, dy = y2 - y1;
        double radius = Math.sqrt(dx * dx + dy * dy) / 2;
        double cx = (x1 + x2) / 2, cy = (y1 + y2) / 2;
        return new CircleShape(cx, cy, radius, color);
    }
}