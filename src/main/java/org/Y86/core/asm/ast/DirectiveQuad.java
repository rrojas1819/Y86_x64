package org.Y86.core.asm.ast;

/**
 * Represents a .quad directive (e.g., ".quad 0x1234").
 */
public class DirectiveQuad implements AsmLine {
    private final int lineNumber;
    private final long value;

    public DirectiveQuad(int lineNumber, long value) {
        this.lineNumber = lineNumber;
        this.value = value;
    }

    @Override
    public int getLineNumber() {
        return lineNumber;
    }

    public long getValue() {
        return value;
    }
}
