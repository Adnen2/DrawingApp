package com.drawingapp.command;

import java.util.ArrayDeque;
import java.util.Deque;

public class UndoManager {
    private final Deque<ICommand> undoStack = new ArrayDeque<>();
    private final Deque<ICommand> redoStack = new ArrayDeque<>();
    private static final int MAX_HISTORY = 50;

    public void execute(ICommand command) {
        command.execute();
        if (undoStack.size() >= MAX_HISTORY) undoStack.pollFirst();
        undoStack.push(command);
        redoStack.clear(); // toute nouvelle action efface le redo
    }

    public void undo() {
        if (!undoStack.isEmpty()) {
            ICommand cmd = undoStack.pop();
            cmd.undo();
            redoStack.push(cmd);
        }
    }

    public void redo() {
        if (!redoStack.isEmpty()) {
            ICommand cmd = redoStack.pop();
            cmd.execute();
            undoStack.push(cmd);
        }
    }

    public boolean canUndo() { return !undoStack.isEmpty(); }
    public boolean canRedo() { return !redoStack.isEmpty(); }
    public void clear() { undoStack.clear(); redoStack.clear(); }
}