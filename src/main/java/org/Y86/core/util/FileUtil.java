package org.Y86.core.util;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Utility class for file I/O operations.
 * 
 * Provides methods to read assembly source files and hex byte files
 * for use with the core assembler and disassembler APIs.
 */
public class FileUtil {
    
    /**
     * Reads an assembly source file and returns its contents as a String.
     * 
     * @param dir the directory path (e.g., "./spec/fixtures/cases/001_nop_halt/")
     * @param fileName the file name (e.g., "input.ys")
     * @return the file contents as a String, or empty string if file cannot be read
     */
    public static String readStringFromFile(String dir, String fileName) {
        StringBuilder fileContents = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(dir + fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                fileContents.append(line).append("\n");
            }
        } catch (IOException e) {
            // Return empty string on error
            return "";
        }
        return fileContents.toString();
    }
    
    /**
     * Reads a hex file (space-separated hex strings) and returns bytes.
     * 
     * Skips comment lines (lines starting with '#').
     * Parses each space-separated hex string (e.g., "10", "00", "A0") to a byte.
     * 
     * @param dir the directory path
     * @param fileName the file name (e.g., "expected.hex")
     * @return byte array, or empty array if file cannot be read
     */
    public static byte[] readHexBytesFromFile(String dir, String fileName) {
        StringBuilder fileContents = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(dir + fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Skip comment lines
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                fileContents.append(line).append(" ");
            }
        } catch (IOException e) {
            // Return empty array on error
            return new byte[0];
        }
        
        if (fileContents.length() == 0) {
            return new byte[0];
        }
        
        // Split by whitespace and parse each hex string
        String[] hexStrings = fileContents.toString().trim().split("\\s+");
        byte[] bytes = new byte[hexStrings.length];
        for (int i = 0; i < hexStrings.length; i++) {
            try {
                bytes[i] = (byte) Integer.parseInt(hexStrings[i], 16);
            } catch (NumberFormatException e) {
                // Default to 0 for invalid hex
                bytes[i] = 0;
            }
        }
        return bytes;
    }
}
