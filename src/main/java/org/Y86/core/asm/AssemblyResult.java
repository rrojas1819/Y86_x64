package org.Y86.core.asm;

import org.Y86.core.program.Program;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Result of an assembly operation.
 * 
 * Contains the compiled program, any errors encountered, and optional
 * symbol table and listing information.
 */
public class AssemblyResult {
    private final Program program;
    private final List<AsmError> errors;
    private final Map<String, Long> symbols;  // Optional: symbol name -> address
    private final String listing;  // Optional: assembly listing

    public AssemblyResult(Program program, List<AsmError> errors) {
        this.program = program;
        this.errors = errors != null ? new ArrayList<>(errors) : new ArrayList<>();
        this.symbols = new HashMap<>();
        this.listing = null;
    }

    public AssemblyResult(Program program, List<AsmError> errors, Map<String, Long> symbols) {
        this.program = program;
        this.errors = errors != null ? new ArrayList<>(errors) : new ArrayList<>();
        this.symbols = symbols != null ? new HashMap<>(symbols) : new HashMap<>();
        this.listing = null;
    }

    public AssemblyResult(Program program, List<AsmError> errors, Map<String, Long> symbols, String listing) {
        this.program = program;
        this.errors = errors != null ? new ArrayList<>(errors) : new ArrayList<>();
        this.symbols = symbols != null ? new HashMap<>(symbols) : new HashMap<>();
        this.listing = listing;
    }

    public Program getProgram() {
        return program;
    }

    public List<AsmError> getErrors() {
        return new ArrayList<>(errors);
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public Map<String, Long> getSymbols() {
        return new HashMap<>(symbols);
    }

    public String getListing() {
        return listing;
    }
}
