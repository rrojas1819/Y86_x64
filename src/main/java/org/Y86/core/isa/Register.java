package org.Y86.core.isa;

/**
 * Y86-64 register definitions.
 * 
 * Single source of truth for register encoding (0-15).
 */
public enum Register {
    RAX(0, "%rax"),
    RCX(1, "%rcx"),
    RDX(2, "%rdx"),
    RBX(3, "%rbx"),
    RSP(4, "%rsp"),
    RBP(5, "%rbp"),
    RSI(6, "%rsi"),
    RDI(7, "%rdi"),
    R8(8, "%r8"),
    R9(9, "%r9"),
    R10(10, "%r10"),
    R11(11, "%r11"),
    R12(12, "%r12"),
    R13(13, "%r13"),
    R14(14, "%r14"),
    F(15, "F");

    private final int id;
    private final String asmName;

    Register(int id, String asmName) {
        this.id = id;
        this.asmName = asmName;
    }

    /**
     * Gets the register ID (0-15).
     * @return the register encoding
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the assembly syntax name (e.g., "%rax").
     * @return the assembly name
     */
    public String getAsmName() {
        return asmName;
    }

    /**
     * Parses an assembly register name and returns the corresponding Register.
     * @param asmName the assembly name (e.g., "%rax", "F")
     * @return the Register enum value
     * @throws IllegalArgumentException if the name is not recognized
     */
    public static Register fromAsm(String asmName) {
        if (asmName == null) {
            throw new IllegalArgumentException("Register name cannot be null");
        }
        for (Register reg : values()) {
            if (reg.asmName.equals(asmName)) {
                return reg;
            }
        }
        throw new IllegalArgumentException("Unknown register: " + asmName);
    }

    /**
     * Gets a register by its ID.
     * @param id the register ID (0-15)
     * @return the Register enum value
     * @throws IllegalArgumentException if the ID is out of range
     */
    public static Register fromId(int id) {
        if (id < 0 || id > 15) {
            throw new IllegalArgumentException("Register ID must be 0-15, got: " + id);
        }
        for (Register reg : values()) {
            if (reg.id == id) {
                return reg;
            }
        }
        throw new IllegalArgumentException("No register with ID: " + id);
    }
}
