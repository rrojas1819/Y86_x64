package org.Y86.core.asm.ast;

/**
 * Base interface for all assembly source lines.
 */
public interface AsmLine {
    /**
     * Gets the line number in the source file (1-based).
     * @return line number
     */
    int getLineNumber();
}
