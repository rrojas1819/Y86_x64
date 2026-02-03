package org.Y86.core.program;

/**
 * Represents a memory segment in a Y86-64 program.
 * 
 * A segment contains a contiguous block of bytes starting at a specific
 * memory address. This is used to represent .pos directives and memory layout.
 */
public class Segment {
    private final long startAddress;
    private final byte[] bytes;

    public Segment(long startAddress, byte[] bytes) {
        this.startAddress = startAddress;
        // Defensive copy to ensure immutability
        this.bytes = bytes != null ? bytes.clone() : new byte[0];
    }

    public long getStartAddress() {
        return startAddress;
    }

    public byte[] getBytes() {
        // Return defensive copy to maintain immutability
        return bytes.clone();
    }

    public int getLength() {
        return bytes.length;
    }

    /**
     * Gets the end address (exclusive) of this segment.
     * @return startAddress + bytes.length
     */
    public long getEndAddress() {
        return startAddress + bytes.length;
    }

    /**
     * Checks if an address is within this segment.
     * @param address the address to check
     * @return true if startAddress <= address < endAddress
     */
    public boolean contains(long address) {
        return address >= startAddress && address < getEndAddress();
    }
}
