package com.drawingapp.logger;

public interface ILogStrategy {
    void log(String message);
    void close();
}