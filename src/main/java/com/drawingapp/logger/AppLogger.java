package com.drawingapp.logger;

import com.drawingapp.observer.DrawingEvent;
import com.drawingapp.observer.IDrawingObserver;

public class AppLogger implements IDrawingObserver {
    private static AppLogger instance;
    private ILogStrategy strategy;

    private AppLogger() {
        this.strategy = new ConsoleLogStrategy(); // default
    }

    public static synchronized AppLogger getInstance() {
        if (instance == null) instance = new AppLogger();
        return instance;
    }

    public void setStrategy(ILogStrategy strategy) {
        if (this.strategy != null) this.strategy.close();
        this.strategy = strategy;
    }

    public void log(String message) {
        if (strategy != null) strategy.log(message);
    }

    @Override
    public void onEvent(DrawingEvent event) {
        log(event.toString());
    }
}