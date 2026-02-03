package org.Y86;

import org.Y86.cli.AsmPrinter;
import org.Y86.cli.DisasmPrinter;
import org.Y86.core.asm.AssemblerCore;
import org.Y86.core.asm.AssemblyResult;
import org.Y86.core.asm.AsmError;
import org.Y86.core.disasm.DisassemblerCore;
import org.Y86.core.disasm.DisassemblyResult;
import org.Y86.core.disasm.DisasmError;
import org.Y86.core.util.FileUtil;

public class Main {
    public static void main(String[] args) {
/*
Was able to GCC the test.c file via Java, not needed right now but in the future YES!
ProcessBuilder builder = new ProcessBuilder("cmd","/c","gcc","test.c");
        builder.directory(new File("./src/main/java/org/C/testCode"));
        try {
            Process process = builder.start();
            BufferedReader r = new BufferedReader(new InputStreamReader(process.getInputStream()));

            String line;
            while (true) {
                line = r.readLine();
                if (line == null) {
                    break;
                }
                System.out.println(line);
            }
        } catch (java.io.IOException e) {
            // Handle exception
        }
 */
        //Disassembler.fakeBreak("./src/main/java/org/Y86/disassembler/disassembledCode/fakeExamples/","E3.txt");

        /*
        Besides E1, Examples don't reflect the changed of 13!
         */

        AsmPrinter asmPrinter = new AsmPrinter();
        DisasmPrinter disasmPrinter = new DisasmPrinter();
        
        try {
            // Assemble using core API
            String source = FileUtil.readStringFromFile("./spec/fixtures/cases/001_nop_halt/", "input.ys");
            if (source.isEmpty()) {
                System.err.println("Error: Could not read input file");
                return;
            }
            
            AssemblerCore assemblerCore = new AssemblerCore();
            AssemblyResult result = assemblerCore.assemble(source);
            
            if (result.hasErrors()) {
                for (AsmError err : result.getErrors()) {
                    System.err.println("Assembly error: " + err);
                }
            }
            
            if (result.getProgram() != null) {
                asmPrinter.printHex(result.getProgram());
                if (result.getListing() != null) {
                    asmPrinter.printListing(result.getListing());
                }
                if (!result.getSymbols().isEmpty()) {
                    asmPrinter.printSymbols(result.getSymbols());
                }
            }


            

            // Disassemble using core API (example for future use)
            byte[] bytes = FileUtil.readHexBytesFromFile("./spec/fixtures/cases/001_nop_halt/", "expected.hex");
            if (bytes.length == 0) {
                System.err.println("Error: Could not read hex file");
                return;
            }
            
            DisassemblerCore disassemblerCore = new DisassemblerCore();
            DisassemblyResult disResult = disassemblerCore.disassemble(bytes, 0L);
            
            if (disResult.hasErrors()) {
                for (DisasmError err : disResult.getErrors()) {
                    System.err.println("Disassembly error: " + err);
                }
            }
            
            disasmPrinter.printLines(disResult.getLines());

        }catch(Exception e){
            System.out.println("Error was detected!\n" + e + "\n");
            e.printStackTrace();
        }

    }
}