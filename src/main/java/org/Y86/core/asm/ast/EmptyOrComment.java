package org.Y86.core.asm.ast;

/**
 * Represents an empty line or comment (ignored during assembly).
 */
public class EmptyOrComment implements AsmLine {
    private final int lineNumber;
    private final String content;  // Original line content for debugging

    public EmptyOrComment(int lineNumber, String content) {
        this.lineNumber = lineNumber;
        this.content = content;
    }

    @Override
    public int getLineNumber() {
        return lineNumber;
    }

    public String getContent() {
        return content;
    }
}
