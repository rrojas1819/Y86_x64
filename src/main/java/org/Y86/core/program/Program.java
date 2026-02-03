package org.Y86.core.program;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a compiled Y86-64 program.
 * 
 * Contains the program's entry point and memory segments.
 * The simulator loads this into memory for execution.
 */
public class Program {
    private final Long entryPoint;  // Address where execution starts (e.g., main)
    private final List<Segment> segments;

    public Program(Long entryPoint, List<Segment> segments) {
        this.entryPoint = entryPoint;
        // Defensive copy to ensure immutability
        this.segments = segments != null ? new ArrayList<>(segments) : new ArrayList<>();
    }

    public Program(List<Segment> segments) {
        this.entryPoint = null;
        this.segments = segments != null ? new ArrayList<>(segments) : new ArrayList<>();
    }

    public Long getEntryPoint() {
        return entryPoint;
    }

    public List<Segment> getSegments() {
        // Return defensive copy to maintain immutability
        return new ArrayList<>(segments);
    }

    /**
     * Gets the total size of all segments in bytes.
     * @return total number of bytes across all segments
     */
    public int getTotalSize() {
        return segments.stream()
                .mapToInt(Segment::getLength)
                .sum();
    }

    /**
     * Checks if the program has an entry point defined.
     * @return true if entryPoint is not null
     */
    public boolean hasEntryPoint() {
        return entryPoint != null;
    }
}
