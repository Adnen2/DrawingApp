package com.drawingapp.observer;

import java.util.ArrayList;
import java.util.List;

public class DrawingEventPublisher {
    private final List<IDrawingObserver> observers = new ArrayList<>();

    public void subscribe(IDrawingObserver observer) { observers.add(observer); }
    public void unsubscribe(IDrawingObserver observer) { observers.remove(observer); }

    public void publish(DrawingEvent event) {
        observers.forEach(o -> o.onEvent(event));
    }
}