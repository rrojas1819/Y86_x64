package org.Y86.core.asm;

import org.Y86.core.asm.ast.*;
import org.Y86.core.isa.Opcode;
import org.Y86.core.isa.Register;
import org.Y86.core.program.Program;
import org.Y86.core.program.Segment;

import java.util.*;

/**
 * Two-pass assembler for Y86-64.
 * 
 * Pass 1: Build symbol table, track addresses, handle .pos
 * Pass 2: Resolve labels, emit bytes into Program
 */
public class TwoPassAssembler {
    
    private final List<AsmError> errors = new ArrayList<>();
    private final Map<String, Long> symbols = new HashMap<>();
    private final List<Segment> segments = new ArrayList<>();
    private long currentAddress = 0;
    private List<Byte> currentSegmentBytes = new ArrayList<>();
    private long currentSegmentStart = 0;
    
    /**
     * Assembles the AST into a Program.
     * 
     * @param ast the parsed AST
     * @return AssemblyResult with Program, errors, and symbols
     */
    public AssemblyResult assemble(List<AsmLine> ast) {
        errors.clear();
        symbols.clear();
        segments.clear();
        currentAddress = 0;
        currentSegmentBytes = new ArrayList<>();
        currentSegmentStart = 0;
        
        // Pass 1: Build symbol table and track addresses
        pass1(ast);
        
        // If errors in pass 1, return early
        if (!errors.isEmpty()) {
            return new AssemblyResult(null, errors, symbols);
        }
        
        // Pass 2: Resolve labels and emit bytes
        pass2(ast);
        
        // Finalize last segment
        if (!currentSegmentBytes.isEmpty()) {
            byte[] bytes = new byte[currentSegmentBytes.size()];
            for (int i = 0; i < currentSegmentBytes.size(); i++) {
                bytes[i] = currentSegmentBytes.get(i);
            }
            segments.add(new Segment(currentSegmentStart, bytes));
        }
        
        Program program = new Program(null, segments);
        return new AssemblyResult(program, errors, symbols);
    }
    
    /**
     * Pass 1: Build symbol table, track addresses, handle .pos
     */
    private void pass1(List<AsmLine> ast) {
        currentAddress = 0;
        currentSegmentStart = 0;
        
        for (AsmLine line : ast) {
            if (line instanceof EmptyOrComment) {
                continue;
            }
            
            if (line instanceof DirectivePos) {
                DirectivePos pos = (DirectivePos) line;
                // Start new segment
                if (!currentSegmentBytes.isEmpty()) {
                    // Finalize previous segment (will be done in pass2)
                }
                currentAddress = pos.getAddress();
                currentSegmentStart = currentAddress;
                currentSegmentBytes = new ArrayList<>();
                continue;
            }
            
            if (line instanceof LabelDef) {
                LabelDef label = (LabelDef) line;
                String labelName = label.getLabelName();
                
                // Check for duplicate labels
                if (symbols.containsKey(labelName)) {
                    errors.add(new AsmError(label.getLineNumber(), 0, 
                        "E005: Duplicate label: " + labelName));
                } else {
                    symbols.put(labelName, currentAddress);
                }
                continue;
            }
            
            if (line instanceof DirectiveQuad) {
                currentAddress += 8;  // .quad is 8 bytes
                continue;
            }
            
            if (line instanceof InstructionLine) {
                InstructionLine inst = (InstructionLine) line;
                int size = getInstructionSize(inst);
                if (size > 0) {
                    currentAddress += size;
                } else {
                    errors.add(new AsmError(inst.getLineNumber(), 0,
                        "E001: Unknown instruction: " + inst.getMnemonic()));
                }
                continue;
            }
        }
    }
    
    /**
     * Pass 2: Resolve labels and emit bytes
     */
    private void pass2(List<AsmLine> ast) {
        currentAddress = 0;
        currentSegmentStart = 0;
        currentSegmentBytes = new ArrayList<>();
        
        for (AsmLine line : ast) {
            if (line instanceof EmptyOrComment) {
                continue;
            }
            
            if (line instanceof DirectivePos) {
                DirectivePos pos = (DirectivePos) line;
                // Finalize previous segment
                if (!currentSegmentBytes.isEmpty()) {
                    byte[] bytes = new byte[currentSegmentBytes.size()];
                    for (int i = 0; i < currentSegmentBytes.size(); i++) {
                        bytes[i] = currentSegmentBytes.get(i);
                    }
                    segments.add(new Segment(currentSegmentStart, bytes));
                }
                // Start new segment
                currentAddress = pos.getAddress();
                currentSegmentStart = currentAddress;
                currentSegmentBytes = new ArrayList<>();
                continue;
            }
            
            if (line instanceof LabelDef) {
                // Labels don't emit bytes, just update address tracking
                continue;
            }
            
            if (line instanceof DirectiveQuad) {
                DirectiveQuad quad = (DirectiveQuad) line;
                long value = quad.getValue();
                // Emit 8 bytes (little-endian)
                for (int i = 0; i < 8; i++) {
                    currentSegmentBytes.add((byte) (value & 0xFF));
                    value >>>= 8;
                }
                currentAddress += 8;
                continue;
            }
            
            if (line instanceof InstructionLine) {
                InstructionLine inst = (InstructionLine) line;
                emitInstruction(inst);
                continue;
            }
        }
    }
    
    /**
     * Gets the size of an instruction in bytes.
     */
    private int getInstructionSize(InstructionLine inst) {
        try {
            Opcode opcode = Opcode.fromMnemonic(inst.getMnemonic());
            return opcode.getSize();
        } catch (IllegalArgumentException e) {
            return 0;  // Unknown instruction
        }
    }
    
    /**
     * Emits an instruction as bytes.
     */
    private void emitInstruction(InstructionLine inst) {
        try {
            Opcode opcode = Opcode.fromMnemonic(inst.getMnemonic());
            int size = opcode.getSize();
            
            // Emit opcode byte
            currentSegmentBytes.add((byte) opcode.getBaseByte());
            currentAddress++;
            
            // Emit operands based on format
            switch (opcode.getFormat()) {
                case NONE:
                    // halt, nop, ret - no operands
                    break;
                    
                case R:
                    // pushq, popq - single register
                    if (inst.getOperands().size() != 1) {
                        errors.add(new AsmError(inst.getLineNumber(), 0,
                            "E010: Expected 1 operand for " + inst.getMnemonic() + ", found " + inst.getOperands().size()));
                        return;
                    }
                    try {
                        Register reg = Register.fromAsm(inst.getOperands().get(0));
                        currentSegmentBytes.add((byte) ((reg.getId() << 4) | 0xF));
                        currentAddress++;
                    } catch (IllegalArgumentException e) {
                        errors.add(new AsmError(inst.getLineNumber(), 0,
                            "E002: Invalid register: " + inst.getOperands().get(0)));
                        return;
                    }
                    break;
                    
                case RR:
                    // rrmovq, addq, etc. - two registers
                    if (inst.getOperands().size() != 2) {
                        errors.add(new AsmError(inst.getLineNumber(), 0,
                            "E010: Expected 2 operands for " + inst.getMnemonic() + ", found " + inst.getOperands().size()));
                        return;
                    }
                    try {
                        Register rA = Register.fromAsm(inst.getOperands().get(0));
                        Register rB = Register.fromAsm(inst.getOperands().get(1));
                        currentSegmentBytes.add((byte) ((rA.getId() << 4) | rB.getId()));
                        currentAddress++;
                    } catch (IllegalArgumentException e) {
                        // Determine which register is invalid
                        String regName = inst.getOperands().get(0);
                        try {
                            Register.fromAsm(regName);
                            // First is valid, so second must be invalid
                            regName = inst.getOperands().get(1);
                        } catch (IllegalArgumentException e2) {
                            // First register is invalid
                        }
                        errors.add(new AsmError(inst.getLineNumber(), 0,
                            "E002: Invalid register: " + regName));
                        return;
                    }
                    break;
                    
                case IR:
                    // irmovq - immediate and register
                    if (inst.getOperands().size() != 2) {
                        errors.add(new AsmError(inst.getLineNumber(), 0,
                            "E010: Expected 2 operands for " + inst.getMnemonic() + ", found " + inst.getOperands().size()));
                        return;
                    }
                    try {
                        // Format: F, rB, V (8 bytes)
                        Register rB_ir = Register.fromAsm(inst.getOperands().get(1));
                        currentSegmentBytes.add((byte) ((0xF << 4) | rB_ir.getId()));
                        currentAddress++;
                        long immValue = parseImmediate(inst.getOperands().get(0));
                        emitLong(immValue);
                        currentAddress += 8;
                    } catch (NumberFormatException e) {
                        // Catch immediate parsing errors first (more specific)
                        String immStr = inst.getOperands().get(0);
                        if (immStr.startsWith("$")) {
                            immStr = immStr.substring(1);
                        }
                        errors.add(new AsmError(inst.getLineNumber(), 0,
                            "E003: Invalid immediate: " + immStr));
                        return;
                    } catch (IllegalArgumentException e) {
                        // Catch register errors (more general)
                        errors.add(new AsmError(inst.getLineNumber(), 0,
                            "E002: Invalid register: " + inst.getOperands().get(1)));
                        return;
                    }
                    break;
                    
                case RM:
                    // rmmovq rA, D(rB)
                    if (inst.getOperands().size() != 2) {
                        errors.add(new AsmError(inst.getLineNumber(), 0,
                            "E010: Expected 2 operands for " + inst.getMnemonic() + ", found " + inst.getOperands().size()));
                        return;
                    }
                    try {
                        Register rA_rm = Register.fromAsm(inst.getOperands().get(0));
                        MemoryOperand memOp = parseMemoryOperand(inst.getOperands().get(1), inst.getLineNumber());
                        if (memOp == null) return;
                        currentSegmentBytes.add((byte) ((rA_rm.getId() << 4) | memOp.baseRegister.getId()));
                        currentAddress++;
                        emitLong(memOp.displacement);
                        currentAddress += 8;
                    } catch (IllegalArgumentException e) {
                        errors.add(new AsmError(inst.getLineNumber(), 0,
                            "E002: Invalid register: " + inst.getOperands().get(0)));
                        return;
                    }
                    break;
                    
                case MR:
                    // mrmovq D(rB), rA
                    if (inst.getOperands().size() != 2) {
                        errors.add(new AsmError(inst.getLineNumber(), 0,
                            "E010: Expected 2 operands for " + inst.getMnemonic() + ", found " + inst.getOperands().size()));
                        return;
                    }
                    try {
                        MemoryOperand memOp_mr = parseMemoryOperand(inst.getOperands().get(0), inst.getLineNumber());
                        if (memOp_mr == null) return;
                        Register rA_mr = Register.fromAsm(inst.getOperands().get(1));
                        currentSegmentBytes.add((byte) ((rA_mr.getId() << 4) | memOp_mr.baseRegister.getId()));
                        currentAddress++;
                        emitLong(memOp_mr.displacement);
                        currentAddress += 8;
                    } catch (IllegalArgumentException e) {
                        errors.add(new AsmError(inst.getLineNumber(), 0,
                            "E002: Invalid register: " + inst.getOperands().get(1)));
                        return;
                    }
                    break;
                    
                case DEST:
                    // jmp, call, etc. - destination address (label or immediate)
                    if (inst.getOperands().size() != 1) {
                        errors.add(new AsmError(inst.getLineNumber(), 0,
                            "E010: Expected 1 operand for " + inst.getMnemonic() + ", found " + inst.getOperands().size()));
                        return;
                    }
                    String dest = inst.getOperands().get(0);
                    long targetAddr;
                    
                    // Check if it's a label
                    if (symbols.containsKey(dest)) {
                        targetAddr = symbols.get(dest);
                    } else {
                        // Try parsing as immediate
                        try {
                            targetAddr = parseImmediate(dest);
                        } catch (NumberFormatException e) {
                            errors.add(new AsmError(inst.getLineNumber(), 0,
                                "E006: Undefined label: " + dest));
                            return;
                        }
                    }
                    
                    emitLong(targetAddr);
                    currentAddress += 8;
                    break;
            }
            
        } catch (IllegalArgumentException e) {
            errors.add(new AsmError(inst.getLineNumber(), 0,
                "E001: Unknown instruction: " + inst.getMnemonic()));
        }
    }
    
    /**
     * Emits a 64-bit value in little-endian format.
     */
    private void emitLong(long value) {
        for (int i = 0; i < 8; i++) {
            currentSegmentBytes.add((byte) (value & 0xFF));
            value >>>= 8;
        }
    }
    
    /**
     * Parses an immediate value (hex or decimal).
     */
    private long parseImmediate(String str) {
        str = str.trim();
        // Remove $ prefix if present
        if (str.startsWith("$")) {
            str = str.substring(1);
        }
        // Remove 0x prefix if present and parse
        if (str.startsWith("0x") || str.startsWith("0X")) {
            return Long.parseUnsignedLong(str.substring(2), 16);
        }
        return Long.parseLong(str);
    }
    
    /**
     * Helper class for memory operands.
     */
    private static class MemoryOperand {
        final long displacement;
        final Register baseRegister;
        
        MemoryOperand(long displacement, Register baseRegister) {
            this.displacement = displacement;
            this.baseRegister = baseRegister;
        }
    }
    
    /**
     * Parses a memory operand in the form D(rB) or (rB).
     * Examples: "0x100(%rsi)", "(%rax)", "0x10(%rbp)"
     */
    private MemoryOperand parseMemoryOperand(String str, int lineNumber) {
        str = str.trim();
        long disp = 0;
        Register baseReg = null;
        
        // Find the opening parenthesis
        int parenIndex = str.indexOf('(');
        if (parenIndex < 0) {
            errors.add(new AsmError(lineNumber, 0, "E008: Invalid memory operand format: " + str + " (expected D(rB) format)"));
            return null;
        }
        
        // Parse displacement (if present)
        if (parenIndex > 0) {
            String dispStr = str.substring(0, parenIndex).trim();
            try {
                disp = parseImmediate(dispStr);
            } catch (NumberFormatException e) {
                errors.add(new AsmError(lineNumber, 0, "E003: Invalid displacement: " + dispStr));
                return null;
            }
        }
        
        // Parse register
        int closeParen = str.indexOf(')', parenIndex);
        if (closeParen < 0) {
            errors.add(new AsmError(lineNumber, 0, "E008: Invalid memory operand format: " + str + " (expected D(rB) format)"));
            return null;
        }
        
        String regStr = str.substring(parenIndex + 1, closeParen).trim();
        try {
            baseReg = Register.fromAsm(regStr);
        } catch (IllegalArgumentException e) {
            errors.add(new AsmError(lineNumber, 0, "E002: Invalid register in memory operand: " + regStr));
            return null;
        }
        
        return new MemoryOperand(disp, baseReg);
    }
}
