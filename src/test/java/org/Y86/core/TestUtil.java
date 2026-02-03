package org.Y86.core;

import org.Y86.core.program.Program;
import org.Y86.core.program.Segment;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for tests.
 * 
 * Provides helper methods for converting Program objects to testable formats.
 */
public class TestUtil {
    
    /**
     * Converts Program to hex string for comparison.
     * 
     * @param program the Program to convert
     * @return space-separated hex bytes (uppercase)
     */
    public static String programToHex(Program program) {
        if (program == null) {
            return "";
        }
        List<String> hexBytes = new ArrayList<>();
        for (Segment seg : program.getSegments()) {
            for (byte b : seg.getBytes()) {
                hexBytes.add(String.format("%02X", b & 0xFF));
            }
        }
        return String.join(" ", hexBytes);
    }
    
    /**
     * Converts Program to byte array.
     * 
     * @param program the Program to convert
     * @return byte array containing all bytes from all segments
     */
    public static byte[] programToBytes(Program program) {
        if (program == null) {
            return new byte[0];
        }
        List<Byte> allBytes = new ArrayList<>();
        for (Segment seg : program.getSegments()) {
            for (byte b : seg.getBytes()) {
                allBytes.add(b);
            }
        }
        byte[] bytes = new byte[allBytes.size()];
        for (int i = 0; i < allBytes.size(); i++) {
            bytes[i] = allBytes.get(i);
        }
        return bytes;
    }
    
    /**
     * Normalizes hex string (uppercase, single spaces).
     * 
     * @param hex the hex string to normalize
     * @return normalized hex string
     */
    public static String normalizeHex(String hex) {
        if (hex == null) {
            return "";
        }
        return hex.trim().toUpperCase().replaceAll("\\s+", " ");
    }
    
    /**
     * Normalizes disassembly output (removes comments, normalizes whitespace).
     * 
     * @param dis the disassembly string to normalize
     * @return normalized disassembly string
     */
    public static String normalizeDisassembly(String dis) {
        if (dis == null) {
            return "";
        }
        String[] lines = dis.split("\n");
        List<String> normalized = new ArrayList<>();
        for (String line : lines) {
            // Remove comments
            int commentIndex = line.indexOf('#');
            if (commentIndex >= 0) {
                line = line.substring(0, commentIndex);
            }
            line = line.trim();
            if (!line.isEmpty()) {
                normalized.add(line);
            }
        }
        return String.join("\n", normalized);
    }
}
