package com.example.sudoku;

public final class GameEvent {
    public enum Type {
        SOLVED,
        NO_MISTAKES,
        MISTAKES_FOUND,
        SELECT_CELL_FIRST,
        CELL_IS_FIXED,
        GENERATION_FAILED
    }

    private final Type type;
    private final int count;
    private boolean handled;

    GameEvent(Type type, int count) {
        this.type = type;
        this.count = count;
    }

    public Type getType() {
        return type;
    }

    public int getCount() {
        return count;
    }

    /** Returns true only for the first caller so that an event is shown once. */
    public boolean markHandled() {
        if (handled) {
            return false;
        }
        handled = true;
        return true;
    }
}
