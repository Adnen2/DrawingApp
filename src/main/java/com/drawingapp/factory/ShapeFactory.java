package com.drawingapp.factory;

import com.drawingapp.model.IShape;
import javafx.scene.paint.Color;

public abstract class ShapeFactory {
    public abstract IShape createShape(double x1, double y1,
                                       double x2, double y2, Color color);

    // Static convenience method
    public static ShapeFactory getFactory(String type) {
        return switch (type.toUpperCase()) {
            case "RECTANGLE" -> new RectangleFactory();
            case "CIRCLE"    -> new CircleFactory();
            case "LINE"      -> new LineFactory();
            default -> throw new IllegalArgumentException("Unknown shape: " + type);
        };
    }
}