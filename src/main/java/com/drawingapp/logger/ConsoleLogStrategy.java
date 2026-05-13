package com.drawingapp.logger;

public class ConsoleLogStrategy implements ILogStrategy {
    @Override
    public void log(String message) {
        System.out.println("[CONSOLE] " + message);
    }

    @Override public void close() {}
}