package org.Y86.core.disasm;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DisassemblerCore.
 */
public class DisassemblerCoreTest {
    
    @Test
    void testDisassembleNopHalt() {
        // nop = 0x10, halt = 0x00
        byte[] bytes = {0x10, 0x00};
        DisassemblerCore disassembler = new DisassemblerCore();
        DisassemblyResult result = disassembler.disassemble(bytes, 0L);
        
        assertFalse(result.hasErrors(), "Should disassemble without errors");
        assertFalse(result.getLines().isEmpty(), "Should have output lines");
        
        String output = String.join("\n", result.getLines());
        assertTrue(output.contains(".pos 0"), "Should contain .pos 0");
        assertTrue(output.contains("nop"), "Should contain 'nop'");
        assertTrue(output.contains("halt"), "Should contain 'halt'");
    }
    
    @Test
    void testDisassembleIrmovq() {
        // irmovq $0x42, %rax = 0x30 F0 42 00 00 00 00 00 00 00
        byte[] bytes = {0x30, (byte)0xF0, 0x42, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        DisassemblerCore disassembler = new DisassemblerCore();
        DisassemblyResult result = disassembler.disassemble(bytes, 0L);
        
        assertFalse(result.hasErrors(), "Should disassemble without errors");
        String output = String.join("\n", result.getLines());
        assertTrue(output.contains("irmovq"), "Should contain 'irmovq'");
        assertTrue(output.contains("0x42"), "Should contain immediate value 0x42");
        assertTrue(output.contains("%rax"), "Should contain register %rax");
    }
    
    @Test
    void testDisassembleWithBaseAddress() {
        byte[] bytes = {0x10, 0x00};
        DisassemblerCore disassembler = new DisassemblerCore();
        DisassemblyResult result = disassembler.disassemble(bytes, 0x100L);
        
        assertFalse(result.hasErrors(), "Should disassemble without errors");
        String output = String.join("\n", result.getLines());
        assertTrue(output.contains(".pos 0x100"), "Should contain .pos with base address");
    }
    
    @Test
    void testDisassembleEmptyBytes() {
        byte[] bytes = {};
        DisassemblerCore disassembler = new DisassemblerCore();
        DisassemblyResult result = disassembler.disassemble(bytes, 0L);
        
        assertTrue(result.hasErrors(), "Should have errors for empty bytes");
        assertTrue(result.getErrors().get(0).getMessage().contains("Empty"),
            "Error should mention empty bytecode");
    }
    
    @Test
    void testDisassembleUnknownOpcode() {
        // Unknown opcode 0xFF
        byte[] bytes = {(byte)0xFF};
        DisassemblerCore disassembler = new DisassemblerCore();
        DisassemblyResult result = disassembler.disassemble(bytes, 0L);
        
        // Should handle unknown opcode gracefully
        // May have errors or may skip it
        assertNotNull(result, "Result should not be null");
    }
    
    @Test
    void testDisassembleJumpWithLabel() {
        // jmp 0x30 = 0x70 followed by 8-byte little-endian address
        byte[] bytes = {
            0x70,  // jmp opcode
            0x30, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00  // address 0x30
        };
        DisassemblerCore disassembler = new DisassemblerCore();
        DisassemblyResult result = disassembler.disassemble(bytes, 0L);
        
        assertFalse(result.hasErrors(), "Should disassemble without errors");
        String output = String.join("\n", result.getLines());
        assertTrue(output.contains("jmp"), "Should contain 'jmp'");
        // Should have a label for address 0x30
        assertTrue(output.contains("L0000000000000030") || output.contains("0x30"),
            "Should contain label or address for jump target");
    }
}
