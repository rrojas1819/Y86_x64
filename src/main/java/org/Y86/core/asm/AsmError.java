package org.Y86.core.asm;

/**
 * Represents an error encountered during assembly.
 */
public class AsmError {
    private final int line;
    private final int col;
    private final String message;

    public AsmError(int line, int col, String message) {
        this.line = line;
        this.col = col;
        this.message = message;
    }

    public int getLine() {
        return line;
    }

    public int getCol() {
        return col;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return String.format("Line %d, Col %d: %s", line, col, message);
    }
}
