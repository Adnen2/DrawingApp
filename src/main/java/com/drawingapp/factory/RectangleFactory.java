package com.drawingapp.factory;

import com.drawingapp.model.IShape;
import com.drawingapp.model.RectangleShape;
import javafx.scene.paint.Color;

public class RectangleFactory extends ShapeFactory {
    @Override
    public IShape createShape(double x1, double y1, double x2, double y2, Color color) {
        double x = Math.min(x1, x2), y = Math.min(y1, y2);
        double w = Math.abs(x2 - x1), h = Math.abs(y2 - y1);
        return new RectangleShape(x, y, w, h, color);
    }
}