package org.Y86.core.disasm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Result of a disassembly operation.
 * 
 * Contains the disassembled lines, any errors encountered, and optional
 * label mappings.
 */
public class DisassemblyResult {
    private final List<String> lines;
    private final List<DisasmError> errors;
    private final Map<Long, String> labels;  // Optional: address -> label name

    public DisassemblyResult(List<String> lines, List<DisasmError> errors) {
        this.lines = lines != null ? new ArrayList<>(lines) : new ArrayList<>();
        this.errors = errors != null ? new ArrayList<>(errors) : new ArrayList<>();
        this.labels = new HashMap<>();
    }

    public DisassemblyResult(List<String> lines, List<DisasmError> errors, Map<Long, String> labels) {
        this.lines = lines != null ? new ArrayList<>(lines) : new ArrayList<>();
        this.errors = errors != null ? new ArrayList<>(errors) : new ArrayList<>();
        this.labels = labels != null ? new HashMap<>(labels) : new HashMap<>();
    }

    public List<String> getLines() {
        return new ArrayList<>(lines);
    }

    public List<DisasmError> getErrors() {
        return new ArrayList<>(errors);
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public Map<Long, String> getLabels() {
        return new HashMap<>(labels);
    }
}
