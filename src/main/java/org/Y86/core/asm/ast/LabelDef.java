package org.Y86.core.asm.ast;

/**
 * Represents a label definition (e.g., "main:").
 */
public class LabelDef implements AsmLine {
    private final int lineNumber;
    private final String labelName;

    public LabelDef(int lineNumber, String labelName) {
        this.lineNumber = lineNumber;
        this.labelName = labelName;
    }

    @Override
    public int getLineNumber() {
        return lineNumber;
    }

    public String getLabelName() {
        return labelName;
    }
}
