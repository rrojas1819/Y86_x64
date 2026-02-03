package org.Y86.legacy.disassembler;

import org.Y86.core.disasm.DisassemblerCore;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/***
 * Legacy Class use Core/DisassemblerCore
 */
@Deprecated
public class Disassembler{

    /***
     *
     * Reads the name of the file in the given directory
     *
     * @param Dir directory path
     * @param fileName file name
     * @param memStartPos base memory address
     * @return Disassembled object
     */
    public static Disassembled Break(String Dir, String fileName, int memStartPos){
        StringBuilder fileContents = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(Dir + fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                fileContents.append(line).append(" ");

            }
        } catch (IOException _) {
        }
        if(fileContents.isEmpty()){
            return null;
        }
        
        // Convert hex strings to bytes for core
        String[] hexStrings = fileContents.toString().trim().split("\\s+");
        byte[] bytes = hexStringsToBytes(hexStrings);
        
        // Delegate to core for structured result
        DisassemblerCore core = new DisassemblerCore();
        core.disassemble(bytes, memStartPos);  // Core does the real work (can be used for tests)
        
        // Still return Disassembled for backward compatibility
        // Disassembled constructor is called to maintain existing behavior
        return new Disassembled(hexStrings, memStartPos);
    }
    
    /**
     * Converts an array of hex strings to a byte array.
     * 
     * @param hexStrings array of two-digit hex strings (e.g., ["00", "10", "A0"])
     * @return byte array
     */
    private static byte[] hexStringsToBytes(String[] hexStrings) {
        byte[] bytes = new byte[hexStrings.length];
        for (int i = 0; i < hexStrings.length; i++) {
            try {
                bytes[i] = (byte) Integer.parseInt(hexStrings[i], 16);
            } catch (NumberFormatException e) {
                bytes[i] = 0;  // Default to 0 for invalid hex
            }
        }
        return bytes;
    }

}
