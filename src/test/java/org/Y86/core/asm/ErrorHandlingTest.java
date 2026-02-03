package org.Y86.core.asm;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for error handling and error codes.
 */
public class ErrorHandlingTest {
    
    @Test
    void testDuplicateLabel() {
        String source = "main:\n    halt\nmain:\n    ret\n";
        AssemblerCore assembler = new AssemblerCore();
        AssemblyResult result = assembler.assemble(source);
        
        assertTrue(result.hasErrors(), "Should have errors for duplicate label");
        assertTrue(result.getErrors().get(0).getMessage().contains("E005"),
            "Error should be E005: Duplicate label");
        assertTrue(result.getErrors().get(0).getMessage().contains("main"),
            "Error message should mention label 'main'");
    }
    
    @Test
    void testUndefinedLabel() {
        String source = "jmp undefined_label\n";
        AssemblerCore assembler = new AssemblerCore();
        AssemblyResult result = assembler.assemble(source);
        
        assertTrue(result.hasErrors(), "Should have errors for undefined label");
        assertTrue(result.getErrors().get(0).getMessage().contains("E006"),
            "Error should be E006: Undefined label");
        assertTrue(result.getErrors().get(0).getMessage().contains("undefined_label"),
            "Error message should mention label 'undefined_label'");
    }
    
    @Test
    void testInvalidRegister() {
        String source = "irmovq $0x10, %r15\n";
        AssemblerCore assembler = new AssemblerCore();
        AssemblyResult result = assembler.assemble(source);
        
        assertTrue(result.hasErrors(), "Should have errors for invalid register");
        assertTrue(result.getErrors().get(0).getMessage().contains("E002"),
            "Error should be E002: Invalid register");
        assertTrue(result.getErrors().get(0).getMessage().contains("%r15"),
            "Error message should mention register '%r15'");
    }
    
    @Test
    void testInvalidImmediate() {
        String source = "irmovq $0xGG, %rax\n";
        AssemblerCore assembler = new AssemblerCore();
        AssemblyResult result = assembler.assemble(source);
        
        assertTrue(result.hasErrors(), "Should have errors for invalid immediate");
        assertTrue(result.getErrors().get(0).getMessage().contains("E003"),
            "Error should be E003: Invalid immediate");
    }
    
    @Test
    void testWrongOperandCount() {
        String source = "addq %rax\n";  // Missing second operand
        AssemblerCore assembler = new AssemblerCore();
        AssemblyResult result = assembler.assemble(source);
        
        assertTrue(result.hasErrors(), "Should have errors for wrong operand count");
        assertTrue(result.getErrors().get(0).getMessage().contains("E010"),
            "Error should be E010: Wrong number of operands");
    }
    
    @Test
    void testInvalidMemoryOperand() {
        String source = "mrmovq %rax, %rbx\n";  // Should be D(rB), rA format
        AssemblerCore assembler = new AssemblerCore();
        AssemblyResult result = assembler.assemble(source);
        
        assertTrue(result.hasErrors(), "Should have errors for invalid memory operand");
        // Could be E008 (invalid format) or E010 (wrong operand count)
        boolean hasError = result.getErrors().stream()
            .anyMatch(e -> e.getMessage().contains("E008") || e.getMessage().contains("E010"));
        assertTrue(hasError, "Should have E008 or E010 error");
    }
    
    @Test
    void testInvalidMemoryOperandFormat() {
        String source = "mrmovq invalid_format, %rax\n";
        AssemblerCore assembler = new AssemblerCore();
        AssemblyResult result = assembler.assemble(source);
        
        assertTrue(result.hasErrors(), "Should have errors for invalid memory operand format");
        assertTrue(result.getErrors().stream()
            .anyMatch(e -> e.getMessage().contains("E008")),
            "Error should be E008: Invalid memory operand format");
    }
}
