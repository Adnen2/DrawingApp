package com.drawingapp.logger;

import java.io.*;
import java.time.LocalDateTime;

public class FileLogStrategy implements ILogStrategy {
    private final PrintWriter writer;

    public FileLogStrategy(String filePath) {
        PrintWriter w;
        try {
            w = new PrintWriter(new FileWriter(filePath, true));
        } catch (IOException e) {
            w = new PrintWriter(System.out);
            System.err.println("Cannot open log file: " + e.getMessage());
        }
        this.writer = w;
    }

    @Override
    public void log(String message) {
        writer.println("[" + LocalDateTime.now() + "] " + message);
        writer.flush();
    }

    @Override
    public void close() { writer.close(); }
}