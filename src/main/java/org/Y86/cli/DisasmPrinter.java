package org.Y86.cli;

import java.util.List;

/**
 * CLI printer for disassembly output.
 * 
 * Handles printing of disassembled instruction lines.
 */
public class DisasmPrinter {
    
    /**
     * Prints disassembled lines.
     * @param lines list of disassembled instruction lines
     */
    public void printLines(List<String> lines) {
        if (lines == null) {
            return;
        }
        for (String line : lines) {
            System.out.println(line);
        }
    }
}
