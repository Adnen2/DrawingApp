package com.drawingapp.command;

import com.drawingapp.model.DrawingCanvas;
import com.drawingapp.model.IShape;
import javafx.scene.canvas.GraphicsContext;

public class DeleteCommand implements ICommand {
    private final DrawingCanvas canvas;
    private final IShape shape;
    private final GraphicsContext gc;

    public DeleteCommand(DrawingCanvas canvas, IShape shape, GraphicsContext gc) {
        this.canvas = canvas;
        this.shape = shape;
        this.gc = gc;
    }

    @Override
    public void execute() {
        canvas.removeShape(shape);
        shape.erase(gc);
        canvas.getShapes().forEach(s -> s.draw(gc));
    }

    @Override
    public void undo() {
        canvas.addShape(shape);
        shape.draw(gc);
    }
}