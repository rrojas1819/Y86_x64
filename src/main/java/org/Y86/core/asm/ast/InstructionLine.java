package org.Y86.core.asm.ast;

import java.util.List;

/**
 * Represents an instruction line (e.g., "addq %rax, %rbx").
 */
public class InstructionLine implements AsmLine {
    private final int lineNumber;
    private final String mnemonic;
    private final List<String> operands;

    public InstructionLine(int lineNumber, String mnemonic, List<String> operands) {
        this.lineNumber = lineNumber;
        this.mnemonic = mnemonic;
        this.operands = operands != null ? List.copyOf(operands) : List.of();
    }

    @Override
    public int getLineNumber() {
        return lineNumber;
    }

    public String getMnemonic() {
        return mnemonic;
    }

    public List<String> getOperands() {
        return operands;
    }
}
