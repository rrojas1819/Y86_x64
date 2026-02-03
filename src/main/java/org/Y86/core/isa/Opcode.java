package org.Y86.core.isa;

/**
 * Y86-64 instruction opcodes.
 * 
 * Single source of truth for instruction encoding.
 * Each opcode has a base byte value and format information.
 */
public enum Opcode {
    // Halt and Nop
    HALT(0x00, 1, Format.NONE),
    NOP(0x10, 1, Format.NONE),

    // Register-to-register moves
    RRMOVQ(0x20, 2, Format.RR),
    CMOVLE(0x21, 2, Format.RR),
    CMOVL(0x22, 2, Format.RR),
    CMOVE(0x23, 2, Format.RR),
    CMOVNE(0x24, 2, Format.RR),
    CMOVGE(0x25, 2, Format.RR),
    CMOVG(0x26, 2, Format.RR),

    // Immediate to register
    IRMOVQ(0x30, 10, Format.IR),

    // Register to memory
    RMMOVQ(0x40, 10, Format.RM),

    // Memory to register
    MRMOVQ(0x50, 10, Format.MR),

    // Arithmetic/logical operations
    ADDQ(0x60, 2, Format.RR),
    SUBQ(0x61, 2, Format.RR),
    ANDQ(0x62, 2, Format.RR),
    ORQ(0x63, 2, Format.RR),

    // Jumps
    JMP(0x70, 9, Format.DEST),
    JLE(0x71, 9, Format.DEST),
    JL(0x72, 9, Format.DEST),
    JE(0x73, 9, Format.DEST),
    JNE(0x74, 9, Format.DEST),
    JGE(0x75, 9, Format.DEST),
    JG(0x76, 9, Format.DEST),

    // Call and return
    CALL(0x80, 9, Format.DEST),
    RET(0x90, 1, Format.NONE),

    // Stack operations
    PUSHQ(0xA0, 2, Format.R),
    POPQ(0xB0, 2, Format.R);

    private final int baseByte;
    private final int size;
    private final Format format;

    Opcode(int baseByte, int size, Format format) {
        this.baseByte = baseByte;
        this.size = size;
        this.format = format;
    }

    /**
     * Gets the base opcode byte value.
     * @return the opcode byte (0x00-0xFF)
     */
    public int getBaseByte() {
        return baseByte;
    }

    /**
     * Gets the instruction size in bytes.
     * @return instruction size (1, 2, 9, or 10)
     */
    public int getSize() {
        return size;
    }

    /**
     * Gets the instruction format.
     * @return the Format enum value
     */
    public Format getFormat() {
        return format;
    }

    /**
     * Gets the opcode byte as a hex string (e.g., "00", "10", "A0").
     * @return two-digit hex string
     */
    public String getBaseByteHex() {
        return String.format("%02X", baseByte);
    }

    /**
     * Instruction format types.
     */
    public enum Format {
        /** No operands (halt, nop, ret) */
        NONE,
        /** Register operand (pushq, popq) */
        R,
        /** Two register operands (rrmovq, addq, etc.) */
        RR,
        /** Immediate and register (irmovq) */
        IR,
        /** Register and memory (rmmovq) */
        RM,
        /** Memory and register (mrmovq) */
        MR,
        /** Destination address (jmp, call, etc.) */
        DEST
    }

    /**
     * Finds an opcode by its base byte value.
     * @param byteValue the opcode byte (0x00-0xFF)
     * @return the Opcode enum value
     * @throws IllegalArgumentException if the byte value is not recognized
     */
    public static Opcode fromByte(int byteValue) {
        for (Opcode opcode : values()) {
            if (opcode.baseByte == byteValue) {
                return opcode;
            }
        }
        throw new IllegalArgumentException("Unknown opcode byte: 0x" + String.format("%02X", byteValue));
    }

    /**
     * Finds an opcode by its assembly mnemonic.
     * @param mnemonic the instruction mnemonic (e.g., "halt", "addq")
     * @return the Opcode enum value
     * @throws IllegalArgumentException if the mnemonic is not recognized
     */
    public static Opcode fromMnemonic(String mnemonic) {
        if (mnemonic == null) {
            throw new IllegalArgumentException("Mnemonic cannot be null");
        }
        String upper = mnemonic.toUpperCase();
        for (Opcode opcode : values()) {
            if (opcode.name().equals(upper)) {
                return opcode;
            }
        }
        throw new IllegalArgumentException("Unknown mnemonic: " + mnemonic);
    }
}
