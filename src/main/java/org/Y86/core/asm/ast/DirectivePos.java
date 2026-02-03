package org.Y86.core.asm.ast;

/**
 * Represents a .pos directive (e.g., ".pos 0x100").
 */
public class DirectivePos implements AsmLine {
    private final int lineNumber;
    private final long address;

    public DirectivePos(int lineNumber, long address) {
        this.lineNumber = lineNumber;
        this.address = address;
    }

    @Override
    public int getLineNumber() {
        return lineNumber;
    }

    public long getAddress() {
        return address;
    }
}
