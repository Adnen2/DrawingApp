package com.drawingapp.factory;

import com.drawingapp.model.IShape;
import com.drawingapp.model.LineShape;
import javafx.scene.paint.Color;

public class LineFactory extends ShapeFactory {
    @Override
    public IShape createShape(double x1, double y1, double x2, double y2, Color color) {
        return new LineShape(x1, y1, x2, y2, color);
    }
}