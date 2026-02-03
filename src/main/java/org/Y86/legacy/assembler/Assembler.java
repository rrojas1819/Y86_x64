package org.Y86.legacy.assembler;

import org.Y86.core.asm.AssemblerCore;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/***
 * Legacy Class use Core/AssemblerCore
 */
@Deprecated
public class Assembler {
/***
 * Assembler object :D
 * 
 * Legacy
 * Maintained for backward compatibility.
 * */
@Deprecated
public static Assembled Read(String Dir, String fileName){
    StringBuilder fileContents = new StringBuilder();
    try (BufferedReader reader = new BufferedReader(new FileReader(Dir + fileName))) {
        String line;
        while ((line = reader.readLine()) != null) {
            if(!line.contains(".pos 0")) { //This gets rid of both pos, fix this later.
                fileContents.append(line).append(" ");
            }
            else{
                fileContents.append(".pos0\n");
            }
        }
    } catch (IOException _) {
    }
    if(fileContents.isEmpty()){
        return null;
    }
    
    // Delegate to core for structured result
    AssemblerCore core = new AssemblerCore();
    String source = fileContents.toString();
    core.assemble(source);  // Core does the real work (can be used for tests)
    
    // Still return Assembled for backward compatibility
    // Assembled constructor is called to maintain existing behavior
    return new Assembled(source.split("\\s+"));
}

}
