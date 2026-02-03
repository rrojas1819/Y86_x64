package org.Y86.core.asm;

import org.Y86.core.asm.ast.AsmLine;

import java.util.List;

/**
 * Core assembly engine.
 * 
 * Provides a clean API for assembling Y86-64 source code without
 * filesystem dependencies or side effects.
 * 
 * Uses a 2-pass assembler with AST for proper label resolution and .pos handling.
 */
public class AssemblerCore {
    
    /**
     * Assembles Y86-64 source code.
     * 
     * @param source the assembly source code (multi-line string)
     * @return AssemblyResult containing the compiled program, errors, and metadata
     */
    public AssemblyResult assemble(String source) {
        if (source == null || source.trim().isEmpty()) {
            return new AssemblyResult(null, 
                List.of(new AsmError(0, 0, "E200: Empty source code")));
        }
        
        try {
            // Parse source into AST
            AsmParser parser = new AsmParser();
            List<AsmLine> ast = parser.parse(source);
            
            // Assemble using 2-pass assembler
            TwoPassAssembler assembler = new TwoPassAssembler();
            AssemblyResult result = assembler.assemble(ast);
            
            return result;
            
        } catch (Exception e) {
            return new AssemblyResult(null, 
                List.of(new AsmError(0, 0, "E200: Assembly failed: " + e.getMessage())));
        }
    }
}
