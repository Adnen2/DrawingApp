package com.drawingapp.repository;

import com.drawingapp.model.IShape;

import java.util.ArrayList;
import java.util.List;

public class ShapeRepository {
    private final List<IShape> shapes = new ArrayList<>();

    public void save(IShape s) { shapes.add(s); }
    public void delete(IShape s) { shapes.remove(s); }
    public List<IShape> findAll() { return new ArrayList<>(shapes); }
}

