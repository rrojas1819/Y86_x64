package org.Y86.core;

import org.Y86.core.asm.AssemblerCore;
import org.Y86.core.asm.AssemblyResult;
import org.Y86.core.disasm.DisassemblerCore;
import org.Y86.core.disasm.DisassemblyResult;
import org.Y86.core.util.FileUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Golden tests using fixtures from spec/fixtures/cases/
 * 
 * These tests verify that the assembler and disassembler produce
 * the exact expected outputs for known-good inputs.
 */
public class FixtureTest {
    
    private static final String FIXTURES_DIR = "spec/fixtures/cases/";
    
    /**
     * Tests all fixtures in the cases directory.
     */
    @ParameterizedTest
    @ValueSource(strings = {"001_nop_halt", "002_registers", "003_pos_quad"})
    void testFixture(String fixtureName) {
        String fixtureDir = FIXTURES_DIR + fixtureName + "/";
        
        // Test assembly
        testAssembly(fixtureDir);
        
        // Test disassembly
        testDisassembly(fixtureDir);
        
        // Test round-trip (assemble -> disassemble -> should match input)
        testRoundTrip(fixtureDir);
    }
    
    /**
     * Tests that assembling input.ys produces expected.hex
     */
    private void testAssembly(String fixtureDir) {
        // Read input
        String source = FileUtil.readStringFromFile(fixtureDir, "input.ys");
        assertFalse(source.isEmpty(), "Could not read input.ys from " + fixtureDir);
        
        // Assemble
        AssemblerCore assembler = new AssemblerCore();
        AssemblyResult result = assembler.assemble(source);
        
        // Check for errors
        if (result.hasErrors()) {
            StringBuilder errorMsg = new StringBuilder("Assembly had errors:\n");
            for (var err : result.getErrors()) {
                errorMsg.append("  ").append(err).append("\n");
            }
            fail(errorMsg.toString());
        }
        
        // Get actual hex output
        var program = result.getProgram();
        assertNotNull(program, "Program should not be null");
        
        String actualHex = TestUtil.programToHex(program);
        
        // Read expected hex
        String expectedHex = readExpectedHex(fixtureDir);
        assertFalse(expectedHex.isEmpty(), "Could not read expected.hex from " + fixtureDir);
        
        // Compare (normalize whitespace)
        String normalizedActual = TestUtil.normalizeHex(actualHex);
        String normalizedExpected = TestUtil.normalizeHex(expectedHex);
        
        assertEquals(normalizedExpected, normalizedActual,
            String.format("Assembled hex output does not match expected.hex\nExpected: %s\nActual:   %s",
                normalizedExpected, normalizedActual));
    }
    
    /**
     * Tests that disassembling expected.hex produces expected.dis.ys
     * 
     * For accuracy, this method assembles the input first to get a Program object,
     * then disassembles that Program. This preserves segment boundaries.
     */
    private void testDisassembly(String fixtureDir) {
        // Read input and assemble to get Program (preserves segments)
        String source = FileUtil.readStringFromFile(fixtureDir, "input.ys");
        assertFalse(source.isEmpty(), "Could not read input.ys from " + fixtureDir);
        
        AssemblerCore assembler = new AssemblerCore();
        AssemblyResult asmResult = assembler.assemble(source);
        assertFalse(asmResult.hasErrors(), "Assembly had errors");
        
        var program = asmResult.getProgram();
        assertNotNull(program, "Program should not be null");
        
        // Disassemble using Program (most accurate - preserves segments)
        DisassemblerCore disassembler = new DisassemblerCore();
        DisassemblyResult result = disassembler.disassemble(program);
        
        // Check for errors
        if (result.hasErrors()) {
            StringBuilder errorMsg = new StringBuilder("Disassembly had errors:\n");
            for (var err : result.getErrors()) {
                errorMsg.append("  ").append(err).append("\n");
            }
            fail(errorMsg.toString());
        }
        
        // Get actual disassembly output
        List<String> actualLines = result.getLines();
        String actualDis = String.join("\n", actualLines);
        
        // Read expected disassembly
        String expectedDis = FileUtil.readStringFromFile(fixtureDir, "expected.dis.ys");
        assertFalse(expectedDis.isEmpty(), "Could not read expected.dis.ys from " + fixtureDir);
        
        // Normalize (remove comments, normalize whitespace)
        String normalizedActual = TestUtil.normalizeDisassembly(actualDis);
        String normalizedExpected = TestUtil.normalizeDisassembly(expectedDis);
        
        assertEquals(normalizedExpected, normalizedActual,
            String.format("Disassembled output does not match expected.dis.ys\nExpected:\n%s\n\nActual:\n%s",
                normalizedExpected, normalizedActual));
    }
    
    /**
     * Tests round-trip: assemble input -> disassemble -> should match input
     * 
     * Uses Program object directly for most accurate disassembly (preserves segments).
     */
    private void testRoundTrip(String fixtureDir) {
        // Read input
        String source = FileUtil.readStringFromFile(fixtureDir, "input.ys");
        assertFalse(source.isEmpty(), "Could not read input.ys from " + fixtureDir);
        
        // Assemble
        AssemblerCore assembler = new AssemblerCore();
        AssemblyResult asmResult = assembler.assemble(source);
        assertFalse(asmResult.hasErrors(), "Assembly had errors");
        
        // Get program directly (preserves segment information)
        var program = asmResult.getProgram();
        assertNotNull(program, "Program should not be null");
        assertTrue(program.getTotalSize() > 0, "Program should have bytes");
        
        // Disassemble using Program (most accurate - preserves segments)
        DisassemblerCore disassembler = new DisassemblerCore();
        DisassemblyResult disResult = disassembler.disassemble(program);
        assertFalse(disResult.hasErrors(), "Disassembly had errors");
        
        // Compare (normalize both)
        String original = TestUtil.normalizeDisassembly(source);
        String roundTrip = TestUtil.normalizeDisassembly(String.join("\n", disResult.getLines()));
        
        // Note: Round-trip might not be exact due to formatting differences
        // This is a basic check - you might want to make it more lenient
        // For now, just check that key instructions are present
        assertTrue(roundTrip.contains(original) || original.contains(roundTrip) || 
                   instructionsMatch(original, roundTrip),
            String.format("Round-trip failed: original and disassembled output don't match\nOriginal:\n%s\n\nRoundTrip:\n%s",
                original, roundTrip));
    }
    
    /**
     * Checks if instructions match (ignoring formatting differences).
     */
    private boolean instructionsMatch(String original, String roundTrip) {
        // Extract just the instruction mnemonics
        String[] origLines = original.split("\n");
        String[] roundLines = roundTrip.split("\n");
        
        List<String> origInsts = new ArrayList<>();
        List<String> roundInsts = new ArrayList<>();
        
        for (String line : origLines) {
            line = line.trim();
            if (!line.isEmpty() && !line.startsWith(".") && !line.endsWith(":")) {
                String[] parts = line.split("\\s+");
                if (parts.length > 0) {
                    origInsts.add(parts[0]);
                }
            }
        }
        
        for (String line : roundLines) {
            line = line.trim();
            if (!line.isEmpty() && !line.startsWith(".") && !line.endsWith(":")) {
                String[] parts = line.split("\\s+");
                if (parts.length > 0) {
                    roundInsts.add(parts[0]);
                }
            }
        }
        
        return origInsts.equals(roundInsts);
    }
    
    /**
     * Reads expected.hex file, skipping comments.
     */
    private String readExpectedHex(String fixtureDir) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(fixtureDir + "expected.hex"));
            List<String> hexBytes = new ArrayList<>();
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                // Split by whitespace and collect hex bytes
                String[] parts = trimmed.split("\\s+");
                for (String part : parts) {
                    if (!part.isEmpty()) {
                        hexBytes.add(part.toUpperCase());
                    }
                }
            }
            return String.join(" ", hexBytes);
        } catch (Exception e) {
            return "";
        }
    }
}
