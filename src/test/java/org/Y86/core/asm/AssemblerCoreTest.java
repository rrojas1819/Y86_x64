package org.Y86.core.asm;

import org.Y86.core.TestUtil;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for AssemblerCore.
 */
public class AssemblerCoreTest {
    
    @Test
    void testAssembleNopHalt() {
        String source = ".pos 0\n    nop\n    halt\n";
        AssemblerCore assembler = new AssemblerCore();
        AssemblyResult result = assembler.assemble(source);
        
        assertFalse(result.hasErrors(), "Should assemble without errors");
        assertNotNull(result.getProgram(), "Program should not be null");
        assertEquals(2, result.getProgram().getTotalSize(), "Should be 2 bytes (nop + halt)");
        
        String hex = TestUtil.programToHex(result.getProgram());
        assertEquals("10 00", hex, "Should produce 10 00 (nop=0x10, halt=0x00)");
    }
    
    @Test
    void testAssembleWithErrors() {
        String source = "invalid_instruction %rax\n";
        AssemblerCore assembler = new AssemblerCore();
        AssemblyResult result = assembler.assemble(source);
        
        assertTrue(result.hasErrors(), "Should have errors for unknown instruction");
        assertTrue(result.getErrors().get(0).getMessage().contains("E001"),
            "Error should be E001: Unknown instruction");
    }
    
    @Test
    void testAssembleEmptySource() {
        AssemblerCore assembler = new AssemblerCore();
        AssemblyResult result = assembler.assemble("");
        
        assertTrue(result.hasErrors(), "Should have errors for empty source");
        assertTrue(result.getErrors().get(0).getMessage().contains("E200"),
            "Error should be E200: Empty source code");
    }
    
    @Test
    void testAssembleIrmovq() {
        String source = ".pos 0\n    irmovq $0x42, %rax\n    halt\n";
        AssemblerCore assembler = new AssemblerCore();
        AssemblyResult result = assembler.assemble(source);
        
        assertFalse(result.hasErrors(), "Should assemble without errors");
        var program = result.getProgram();
        assertNotNull(program);
        assertEquals(11, program.getTotalSize(), "Should be 11 bytes (10-byte irmovq + 1-byte halt)");
        
        String hex = TestUtil.programToHex(program);
        assertTrue(hex.startsWith("30 F0"), "Should start with irmovq opcode 0x30 and F:rA byte 0xF0");
        assertTrue(hex.contains("42"), "Should contain immediate value 0x42");
        assertTrue(hex.endsWith("00"), "Should end with halt 0x00");
    }
    
    @Test
    void testAssembleWithPosDirective() {
        String source = ".pos 0x100\n    nop\n";
        AssemblerCore assembler = new AssemblerCore();
        AssemblyResult result = assembler.assemble(source);
        
        assertFalse(result.hasErrors(), "Should assemble without errors");
        var program = result.getProgram();
        assertNotNull(program);
        assertEquals(1, program.getSegments().size(), "Should have 1 segment");
        assertEquals(0x100L, program.getSegments().get(0).getStartAddress(), 
            "Segment should start at 0x100");
    }
    
    @Test
    void testAssembleWithQuadDirective() {
        String source = ".pos 0\n    .quad 0x1234567890ABCDEF\n";
        AssemblerCore assembler = new AssemblerCore();
        AssemblyResult result = assembler.assemble(source);
        
        assertFalse(result.hasErrors(), "Should assemble without errors");
        var program = result.getProgram();
        assertNotNull(program);
        assertEquals(8, program.getTotalSize(), "Should be 8 bytes (.quad)");
        
        String hex = TestUtil.programToHex(program);
        // .quad 0x1234567890ABCDEF in little-endian: EF CD AB 90 78 56 34 12
        assertEquals("EF CD AB 90 78 56 34 12", hex, 
            "Should produce little-endian bytes for .quad");
    }
}
