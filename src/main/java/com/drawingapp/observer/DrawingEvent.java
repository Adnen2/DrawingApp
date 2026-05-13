package com.drawingapp.observer;

public class DrawingEvent {
    public enum Type { SHAPE_ADDED, SHAPE_DELETED, UNDO, CANVAS_CLEARED,
         DRAWING_SAVED, DRAWING_OPENED }

    private final Type type;
    private final String details;
    private final long timestamp;

    public DrawingEvent(Type type, String details) {
        this.type = type;
        this.details = details;
        this.timestamp = System.currentTimeMillis();
    }

    public Type getType() { return type; }
    public String getDetails() { return details; }
    public long getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("[%tT] %s – %s", timestamp, type, details);
    }
}