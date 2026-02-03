package org.Y86.core.asm;

import org.Y86.core.asm.ast.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Parser for Y86-64 assembly source code.
 * 
 * Builds an AST from assembly source lines.
 */
public class AsmParser {
    
    /**
     * Parses assembly source code into an AST.
     * 
     * @param source the assembly source code
     * @return list of AST nodes (one per line, or multiple if label on same line)
     */
    public List<AsmLine> parse(String source) {
        List<AsmLine> ast = new ArrayList<>();
        
        if (source == null || source.trim().isEmpty()) {
            return ast;
        }
        
        String[] lines = source.split("\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            int lineNumber = i + 1;
            
            // Remove comments FIRST before checking for labels
            int commentIndex = line.indexOf('#');
            String lineWithoutComment = line;
            if (commentIndex >= 0) {
                lineWithoutComment = line.substring(0, commentIndex).trim();
            }
            
            // If line is empty after removing comments, skip it
            if (lineWithoutComment.isEmpty()) {
                ast.add(new EmptyOrComment(lineNumber, line));
                continue;
            }
            
            // Check if line has label on same line as directive/instruction
            // Format: "label: directive" or "label: instruction"
            // Only check AFTER comments are removed
            int colonIndex = lineWithoutComment.indexOf(':');
            if (colonIndex > 0 && colonIndex < lineWithoutComment.length() - 1) {
                // Has label on same line
                String labelPart = lineWithoutComment.substring(0, colonIndex).trim();
                String restPart = lineWithoutComment.substring(colonIndex + 1).trim();
                
                if (!labelPart.isEmpty() && !restPart.isEmpty()) {
                    // Add label
                    ast.add(new LabelDef(lineNumber, labelPart));
                    // Parse the rest as directive or instruction
                    AsmLine restNode = parseLineContent(lineNumber, restPart);
                    if (restNode != null) {
                        ast.add(restNode);
                    }
                    continue;
                }
            }
            
            // Normal parsing (label on its own line, or no label)
            AsmLine astNode = parseLine(lineNumber, line);
            if (astNode != null) {
                ast.add(astNode);
            }
        }
        
        return ast;
    }
    
    /**
     * Parses a single line into an AST node.
     */
    private AsmLine parseLine(int lineNumber, String line) {
        // Remove comments
        int commentIndex = line.indexOf('#');
        if (commentIndex >= 0) {
            line = line.substring(0, commentIndex).trim();
        }
        
        // Empty line or comment-only
        if (line.isEmpty()) {
            return new EmptyOrComment(lineNumber, line);
        }
        
        // Check for label definition (ends with :)
        if (line.endsWith(":")) {
            String labelName = line.substring(0, line.length() - 1).trim();
            return new LabelDef(lineNumber, labelName);
        }
        
        // Parse as directive or instruction
        return parseLineContent(lineNumber, line);
    }
    
    /**
     * Parses line content (directive or instruction) without label handling.
     */
    private AsmLine parseLineContent(int lineNumber, String line) {
        // Check for .pos directive
        if (line.startsWith(".pos")) {
            String[] parts = line.split("\\s+");
            if (parts.length >= 2) {
                try {
                    String addrStr = parts[1];
                    long address = parseAddress(addrStr);
                    return new DirectivePos(lineNumber, address);
                } catch (NumberFormatException e) {
                    // Will be caught as error in pass 1
                    return new DirectivePos(lineNumber, 0);
                }
            }
        }
        
        // Check for .quad directive
        if (line.startsWith(".quad")) {
            String[] parts = line.split("\\s+");
            if (parts.length >= 2) {
                try {
                    String valueStr = parts[1];
                    long value = parseAddress(valueStr);
                    return new DirectiveQuad(lineNumber, value);
                } catch (NumberFormatException e) {
                    // Will be caught as error in pass 1
                    return new DirectiveQuad(lineNumber, 0);
                }
            }
        }
        
        // Parse instruction
        String[] parts = line.split("\\s+", 2);
        String mnemonic = parts[0].toLowerCase();
        List<String> operands = new ArrayList<>();
        
        if (parts.length > 1 && !parts[1].trim().isEmpty()) {
            // Split operands by comma
            String[] operandArray = parts[1].split(",");
            for (String op : operandArray) {
                operands.add(op.trim());
            }
        }
        
        return new InstructionLine(lineNumber, mnemonic, operands);
    }
    
    /**
     * Parses an address value (hex or decimal).
     */
    private long parseAddress(String addrStr) {
        addrStr = addrStr.trim();
        if (addrStr.startsWith("0x") || addrStr.startsWith("0X")) {
            return Long.parseUnsignedLong(addrStr.substring(2), 16);
        }
        return Long.parseLong(addrStr);
    }
}
