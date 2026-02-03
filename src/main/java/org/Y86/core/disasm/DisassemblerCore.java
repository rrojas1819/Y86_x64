package org.Y86.core.disasm;

import org.Y86.core.isa.Opcode;
import org.Y86.core.isa.Register;
import org.Y86.core.program.Program;
import org.Y86.core.program.Segment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Core disassembly engine.
 * 
 * Provides a clean API for disassembling Y86-64 bytecode without
 * filesystem dependencies or side effects.
 * 
 * Uses only the ISA enums (Opcode, Register) as the single source of truth.
 */
public class DisassemblerCore {
    
    /**
     * Disassembles a Program object, handling multiple segments.
     * 
     * This method processes each segment separately and emits .pos directives
     * at segment boundaries, preserving the original memory layout. This is the
     * most accurate disassembly when you have a Program object (e.g., from the assembler).
     * 
     * @param program the Program to disassemble
     * @return DisassemblyResult containing disassembled lines, errors, and labels
     */
    public DisassemblyResult disassemble(Program program) {
        if (program == null) {
            return new DisassemblyResult(new ArrayList<>(), 
                List.of(new DisasmError(0L, 0, "E202: Empty bytecode")), 
                new HashMap<>());
        }
        
        List<String> allLines = new ArrayList<>();
        List<DisasmError> allErrors = new ArrayList<>();
        Map<Long, String> allLabels = new HashMap<>();
        
        // First, collect all labels from all segments (for cross-segment references)
        // Also create labels for segment start addresses (but not address 0)
        for (Segment segment : program.getSegments()) {
            long segStart = segment.getStartAddress();
            
            // Create a label for segment start address (if non-zero)
            // Address 0 doesn't need a label unless it's referenced by a jump/call
            // This ensures labels appear before data/instructions at segment boundaries
            if (segStart != 0) {
                allLabels.put(segStart, createLabel(segStart));
            }
            
            // Also collect jump/call targets from this segment
            DisassemblyResult tempResult = disassemble(segment.getBytes(), segStart);
            allLabels.putAll(tempResult.getLabels());
        }
        
        // Now process each segment with the complete labels map
        for (Segment segment : program.getSegments()) {
            DisassemblyResult segmentResult = disassembleWithLabels(
                segment.getBytes(), 
                segment.getStartAddress(),
                allLabels  // Pass the complete labels map
            );
            
            // Merge results
            allLines.addAll(segmentResult.getLines());
            allErrors.addAll(segmentResult.getErrors());
        }
        
        return new DisassemblyResult(allLines, allErrors, allLabels);
    }
    
    /**
     * Disassembles bytecode with a pre-populated labels map.
     * This is used when disassembling Program objects to ensure segment start
     * labels are available during disassembly.
     */
    private DisassemblyResult disassembleWithLabels(byte[] bytes, long baseAddr, Map<Long, String> existingLabels) {
        List<DisasmError> errors = new ArrayList<>();
        Map<Long, String> labels = new HashMap<>(existingLabels);  // Start with existing labels
        List<String> outputLines = new ArrayList<>();
        
        if (bytes == null || bytes.length == 0) {
            return new DisassemblyResult(outputLines, errors, labels);
        }
        
        // Emit .pos directive at the start (even if baseAddr is 0)
        outputLines.add(".pos " + formatAddress(baseAddr));
        
        // First pass: collect all jump/call targets to generate labels
        Map<Long, String> targetAddresses = new HashMap<>();
        long currentAddr = baseAddr;
        int offset = 0;
        
        while (offset < bytes.length) {
            if (offset >= bytes.length) break;
            
            int opcodeByte = bytes[offset] & 0xFF;
            Opcode opcode;
            try {
                opcode = Opcode.fromByte(opcodeByte);
            } catch (IllegalArgumentException e) {
                // Unknown opcode - try to interpret as .quad data (8 bytes)
                if (offset + 8 <= bytes.length) {
                    offset += 8;
                    currentAddr += 8;
                    continue;
                } else {
                    offset++;
                    currentAddr++;
                    continue;
                }
            }
            
            // Check if this instruction has a destination address (jumps/calls)
            if (opcode.getFormat() == Opcode.Format.DEST) {
                if (offset + 9 <= bytes.length) {
                    long destAddr = readLittleEndian64(bytes, offset + 1);
                    if (!targetAddresses.containsKey(destAddr)) {
                        targetAddresses.put(destAddr, createLabel(destAddr));
                    }
                }
            }
            
            offset += opcode.getSize();
            currentAddr += opcode.getSize();
        }
        
        // Merge new labels
        labels.putAll(targetAddresses);
        
        // Second pass: disassemble instructions
        offset = 0;
        currentAddr = baseAddr;
        
        while (offset < bytes.length) {
            // Check if we need to emit a label at this address
            if (labels.containsKey(currentAddr)) {
                outputLines.add(labels.get(currentAddr) + ":");
            }
            
            if (offset >= bytes.length) break;
            
            int opcodeByte = bytes[offset] & 0xFF;
            Opcode opcode;
            try {
                opcode = Opcode.fromByte(opcodeByte);
            } catch (IllegalArgumentException e) {
                // Unknown opcode - try to interpret as .quad data
                if (offset + 8 <= bytes.length) {
                    // We have at least 8 bytes - try to interpret as .quad value
                    long quadValue = readLittleEndian64(bytes, offset);
                    outputLines.add("    .quad 0x" + Long.toHexString(quadValue).toUpperCase());
                    offset += 8;
                    currentAddr += 8;
                    continue;
                } else {
                    String errorMsg = "Program failed to understand instruction?: " + 
                        String.format("%02X", opcodeByte);
                    outputLines.add(errorMsg);
                    errors.add(new DisasmError(currentAddr, offset, errorMsg));
                    offset++;
                    currentAddr++;
                    continue;
                }
            }
            
            // Check if we have enough bytes for this instruction
            if (offset + opcode.getSize() > bytes.length) {
                String errorMsg = "Incomplete instruction: " + getMnemonic(opcode) + 
                    " requires " + opcode.getSize() + " bytes, found only " + 
                    (bytes.length - offset) + " bytes";
                errors.add(new DisasmError(currentAddr, offset, errorMsg));
                break;
            }
            
            // Disassemble the instruction
            String instruction = disassembleInstruction(opcode, bytes, offset, labels);
            outputLines.add("    " + instruction);
            
            offset += opcode.getSize();
            currentAddr += opcode.getSize();
        }
        
        return new DisassemblyResult(outputLines, errors, labels);
    }
    
    /**
     * Disassembles Y86-64 bytecode from a flat byte array.
     * 
     * Use this method when you have raw bytecode from external sources (hex files, etc.).
     * For disassembling Program objects (e.g., from the assembler), use disassemble(Program)
     * instead, which preserves segment boundaries.
     * 
     * @param bytes the bytecode to disassemble
     * @param baseAddr the base memory address (for .pos directive)
     * @return DisassemblyResult containing disassembled lines, errors, and labels
     */
    public DisassemblyResult disassemble(byte[] bytes, long baseAddr) {
        List<DisasmError> errors = new ArrayList<>();
        Map<Long, String> labels = new HashMap<>();
        List<String> outputLines = new ArrayList<>();
        
        if (bytes == null || bytes.length == 0) {
            errors.add(new DisasmError(0L, 0, "Empty bytecode"));
            return new DisassemblyResult(outputLines, errors, labels);
        }
        
        // Emit .pos directive at the start (even if baseAddr is 0)
        outputLines.add(".pos " + formatAddress(baseAddr));
        
        // First pass: collect all jump/call targets to generate labels
        Map<Long, String> targetAddresses = new HashMap<>();
        long currentAddr = baseAddr;
        int offset = 0;
        
        while (offset < bytes.length) {
            if (offset >= bytes.length) break;
            
            int opcodeByte = bytes[offset] & 0xFF;
            Opcode opcode;
            try {
                opcode = Opcode.fromByte(opcodeByte);
            } catch (IllegalArgumentException e) {
                // Unknown opcode - try to interpret as .quad data (8 bytes)
                // This ensures address tracking is correct in pass 1
                if (offset + 8 <= bytes.length) {
                    // Skip 8 bytes (treat as .quad data)
                    offset += 8;
                    currentAddr += 8;
                    continue;
                } else {
                    // Not enough bytes for .quad, skip 1 byte
                    offset++;
                    currentAddr++;
                    continue;
                }
            }
            
            // Check if this instruction has a destination address (jumps/calls)
            if (opcode.getFormat() == Opcode.Format.DEST) {
                if (offset + 9 <= bytes.length) {
                    long destAddr = readLittleEndian64(bytes, offset + 1);
                    if (!targetAddresses.containsKey(destAddr)) {
                        targetAddresses.put(destAddr, createLabel(destAddr));
                    }
                }
            }
            
            offset += opcode.getSize();
            currentAddr += opcode.getSize();
        }
        
        // Store labels in result
        labels.putAll(targetAddresses);
        
        // Second pass: disassemble instructions
        offset = 0;
        currentAddr = baseAddr;
        
        while (offset < bytes.length) {
            // Check if we need to emit a label at this address
            if (labels.containsKey(currentAddr)) {
                outputLines.add(labels.get(currentAddr) + ":");
            }
            
            if (offset >= bytes.length) break;
            
            int opcodeByte = bytes[offset] & 0xFF;
            Opcode opcode;
            try {
                opcode = Opcode.fromByte(opcodeByte);
            } catch (IllegalArgumentException e) {
                // Unknown opcode - try to interpret as .quad data
                if (offset + 8 <= bytes.length) {
                    // Check if we need to emit a label at this address (for data)
                    // This handles cases where a label exists at the start of a data segment
                    if (labels.containsKey(currentAddr) && !outputLines.isEmpty()) {
                        String lastLine = outputLines.get(outputLines.size() - 1);
                        // Only add label if we haven't already added it (avoid duplicates)
                        if (!lastLine.endsWith(":")) {
                            outputLines.add(labels.get(currentAddr) + ":");
                        }
                    }
                    
                    // We have at least 8 bytes - try to interpret as .quad value
                    long quadValue = readLittleEndian64(bytes, offset);
                    outputLines.add("    .quad 0x" + Long.toHexString(quadValue).toUpperCase());
                    offset += 8;
                    currentAddr += 8;
                    continue;
                } else {
                    // Not enough bytes for .quad, treat as error
                    String errorMsg = "Program failed to understand instruction?: " + 
                        String.format("%02X", opcodeByte);
                    outputLines.add(errorMsg);
                    errors.add(new DisasmError(currentAddr, offset, errorMsg));
                    offset++;
                    currentAddr++;
                    continue;
                }
            }
            
            // Check if we have enough bytes for this instruction
            if (offset + opcode.getSize() > bytes.length) {
                String errorMsg = "Incomplete instruction: " + getMnemonic(opcode) + 
                    " requires " + opcode.getSize() + " bytes, found only " + 
                    (bytes.length - offset) + " bytes";
                errors.add(new DisasmError(currentAddr, offset, errorMsg));
                break;
            }
            
            // Disassemble the instruction
            String instruction = disassembleInstruction(opcode, bytes, offset, labels);
            outputLines.add("    " + instruction);
            
            offset += opcode.getSize();
            currentAddr += opcode.getSize();
        }
        
        return new DisassemblyResult(outputLines, errors, labels);
    }
    
    /**
     * Disassembles a single instruction.
     */
    private String disassembleInstruction(Opcode opcode, byte[] bytes, int offset, Map<Long, String> labels) {
        String mnemonic = getMnemonic(opcode);
        
        switch (opcode.getFormat()) {
            case NONE:
                return mnemonic;
                
            case R:
                // Format: pushq rA, popq rA
                int regByte = bytes[offset + 1] & 0xFF;
                int regId = (regByte >> 4) & 0xF;
                Register reg = Register.fromId(regId);
                return mnemonic + " " + reg.getAsmName();
                
            case RR:
                // Format: rrmovq rA, rB or addq rA, rB
                regByte = bytes[offset + 1] & 0xFF;
                int rA = (regByte >> 4) & 0xF;
                int rB = regByte & 0xF;
                Register regA = Register.fromId(rA);
                Register regB = Register.fromId(rB);
                return mnemonic + " " + regA.getAsmName() + ", " + regB.getAsmName();
                
            case IR:
                // Format: irmovq $V, rB
                regByte = bytes[offset + 1] & 0xFF;
                rB = regByte & 0xF;
                Register regB_ir = Register.fromId(rB);
                long immediate = readLittleEndian64(bytes, offset + 2);
                return mnemonic + " $0x" + Long.toHexString(immediate).toUpperCase() + ", " + regB_ir.getAsmName();
                
            case RM:
                // Format: rmmovq rA, D(rB)
                regByte = bytes[offset + 1] & 0xFF;
                rA = (regByte >> 4) & 0xF;
                rB = regByte & 0xF;
                Register regA_rm = Register.fromId(rA);
                Register regB_rm = Register.fromId(rB);
                long displacement = readLittleEndian64(bytes, offset + 2);
                String memOp = formatMemoryOperand(displacement, regB_rm);
                return mnemonic + " " + regA_rm.getAsmName() + ", " + memOp;
                
            case MR:
                // Format: mrmovq D(rB), rA
                regByte = bytes[offset + 1] & 0xFF;
                rA = (regByte >> 4) & 0xF;
                rB = regByte & 0xF;
                Register regA_mr = Register.fromId(rA);
                Register regB_mr = Register.fromId(rB);
                displacement = readLittleEndian64(bytes, offset + 2);
                memOp = formatMemoryOperand(displacement, regB_mr);
                return mnemonic + " " + memOp + ", " + regA_mr.getAsmName();
                
            case DEST:
                // Format: jmp Dest, call Dest, etc.
                long destAddr = readLittleEndian64(bytes, offset + 1);
                String label = labels.get(destAddr);
                if (label != null) {
                    return mnemonic + " " + label;
                } else {
                    // No label found, use address directly
                    return mnemonic + " 0x" + formatAddress(destAddr);
                }
                
            default:
                return mnemonic;
        }
    }
    
    /**
     * Formats a memory operand as D(rB).
     */
    private String formatMemoryOperand(long displacement, Register regB) {
        if (displacement == 0) {
            return "(" + regB.getAsmName() + ")";
        } else {
            return "0x" + Long.toHexString(displacement).toUpperCase() + "(" + regB.getAsmName() + ")";
        }
    }
    
    /**
     * Reads a 64-bit little-endian value from the byte array.
     */
    private long readLittleEndian64(byte[] bytes, int offset) {
        long value = 0;
        for (int i = 0; i < 8; i++) {
            if (offset + i < bytes.length) {
                value |= ((long)(bytes[offset + i] & 0xFF)) << (i * 8);
            }
        }
        return value;
    }
    
    /**
     * Gets the assembly mnemonic for an opcode (lowercase).
     */
    private String getMnemonic(Opcode opcode) {
        String name = opcode.name();
        // Convert enum name to lowercase mnemonic
        // HALT -> halt, RRMOVQ -> rrmovq, CMOVLE -> cmovle, etc.
        return name.toLowerCase();
    }
    
    /**
     * Creates a deterministic label name from an address.
     * Format: L + 16-digit zero-padded uppercase hex address
     */
    private String createLabel(long address) {
        return "L" + String.format("%016X", address);
    }
    
    /**
     * Formats an address as a hex string for .pos directive.
     * For address 0, outputs "0" (not "0x0").
     * For other addresses, outputs "0x" + hex (e.g., "0x100").
     */
    private String formatAddress(long address) {
        if (address == 0) {
            return "0";
        }
        return "0x" + Long.toHexString(address).toUpperCase();
    }
}
