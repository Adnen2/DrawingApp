package com.drawingapp.model;

import java.util.ArrayList;
import java.util.List;

public class DrawingCanvas {
    private final List<IShape> shapes = new ArrayList<>();

    public void addShape(IShape shape) { shapes.add(shape); }
    public void removeShape(IShape shape) { shapes.remove(shape); }
    public List<IShape> getShapes() { return new ArrayList<>(shapes); }

    public IShape findShapeAt(double x, double y) {
        for (int i = shapes.size() - 1; i >= 0; i--) {
            if (shapes.get(i).contains(x, y)) return shapes.get(i);
        }
        return null;
    }

    public void clear() { shapes.clear(); }
}