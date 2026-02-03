package org.Y86.core.disasm;

/**
 * Represents an error encountered during disassembly.
 */
public class DisasmError {
    private final Long address;  // Optional: memory address where error occurred
    private final Integer offset;  // Optional: byte offset in input
    private final String message;

    public DisasmError(String message) {
        this.address = null;
        this.offset = null;
        this.message = message;
    }

    public DisasmError(Long address, String message) {
        this.address = address;
        this.offset = null;
        this.message = message;
    }

    public DisasmError(Integer offset, String message) {
        this.address = null;
        this.offset = offset;
        this.message = message;
    }

    public DisasmError(Long address, Integer offset, String message) {
        this.address = address;
        this.offset = offset;
        this.message = message;
    }

    public Long getAddress() {
        return address;
    }

    public Integer getOffset() {
        return offset;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        if (address != null && offset != null) {
            return String.format("Address 0x%x, Offset %d: %s", address, offset, message);
        } else if (address != null) {
            return String.format("Address 0x%x: %s", address, message);
        } else if (offset != null) {
            return String.format("Offset %d: %s", offset, message);
        } else {
            return message;
        }
    }
}
