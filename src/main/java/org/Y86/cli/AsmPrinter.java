package org.Y86.cli;

import org.Y86.core.program.Program;
import org.Y86.core.program.Segment;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * CLI printer for assembly output.
 * 
 * Handles printing of assembled programs, listings, and symbol tables.
 */
public class AsmPrinter {
    
    /**
     * Prints a program in hex format (one instruction per line).
     * @param hexLines list of hex instruction lines
     */
    public void printHex(List<String> hexLines) {
        if (hexLines == null) {
            return;
        }
        for (String line : hexLines) {
            System.out.println(line);
        }
    }

    /**
     * Prints a program in hex format from a Program object.
     * Extracts all bytes from all segments and formats as space-separated hex.
     * @param program the Program object
     */
    public void printHex(Program program) {
        if (program == null) {
            return;
        }
        List<String> hexBytes = new ArrayList<>();
        for (Segment seg : program.getSegments()) {
            for (byte b : seg.getBytes()) {
                hexBytes.add(String.format("%02X", b & 0xFF));
            }
        }
        if (!hexBytes.isEmpty()) {
            System.out.println(String.join(" ", hexBytes));
        }
    }

    /**
     * Prints an assembly listing.
     * @param listing the listing string (can be null)
     */
    public void printListing(String listing) {
        if (listing != null) {
            System.out.print(listing);
        }
    }

    /**
     * Prints a symbol table.
     * @param symbols map of symbol name to address
     */
    public void printSymbols(Map<String, Long> symbols) {
        if (symbols == null || symbols.isEmpty()) {
            return;
        }
        for (Map.Entry<String, Long> entry : symbols.entrySet()) {
            System.out.println(entry.getKey() + " = 0x" + String.format("%016x", entry.getValue()));
        }
    }
}
