# Error Specification

This document defines all error conditions, error messages, and when errors should be reported. This ensures consistent error handling across implementations.

## Error Code System

All errors have a unique error code for consistency and future tooling support.

### Error Code Format

- Format: `E###` where ### is a 3-digit number
- Assembly errors: E001-E099
- Disassembly errors: E100-E199
- General errors: E200-E299

### Error Structure

**Assembly Errors (AsmError):**
- **Error Code**: E### (e.g., E001)
- **Line Number**: 1-based line number in source file
- **Column Number**: 1-based column number (0 if not applicable)
- **Message**: Human-readable error message

**Disassembly Errors (DisasmError):**
- **Error Code**: E### (e.g., E101)
- **Address**: Memory address where error occurred (optional)
- **Offset**: Byte offset in input (optional)
- **Message**: Human-readable error message

## Error Types

## Assembly Error Codes

### E001: Unknown Opcode/Instruction

**What triggers it**: Mnemonic is not a recognized Y86-64 instruction

**Sample input**: `movq %rax, %rbx`

**Sample message**: `"E001: Unknown instruction: movq"`

**Line**: Line number of the instruction

**Column**: Column where mnemonic starts (if available)

### E002: Bad Register Name

**What triggers it**: Register name is not recognized or invalid format

**Sample input**: `irmovq $0x10, %r15` or `addq %rax, %RAX`

**Sample message**: `"E002: Invalid register: %r15"` or `"E002: Invalid register: %RAX"`

**Line**: Line number of the instruction

**Column**: Column where register appears

### E003: Immediate Parse Error

**What triggers it**: Immediate value cannot be parsed as a number

**Sample input**: `irmovq $0xGG, %rax` or `irmovq $abc, %rax`

**Sample message**: `"E003: Invalid immediate: 0xGG"` or `"E003: Invalid immediate: abc"`

**Line**: Line number of the instruction

**Column**: Column where immediate starts

### E004: Immediate Out of Range

**What triggers it**: Immediate value is outside the representable range

**Sample input**: `irmovq $0x80000000000000000, %rax` (too large)

**Sample message**: `"E004: Immediate value out of range: 0x80000000000000000 (must fit in 64 bits)"`

**Line**: Line number of the instruction

**Column**: Column where immediate starts

### E005: Duplicate Label

**What triggers it**: Label is defined more than once

**Sample input**: 
```asm
main:
    halt
main:
    ret
```

**Sample message**: `"E005: Duplicate label: main (first defined at line 1)"`

**Line**: Line number of the duplicate definition

**Column**: Column where label starts

### E006: Undefined Label

**What triggers it**: Label is referenced but never defined

**Sample input**: `jmp loop` (where `loop` is never defined)

**Sample message**: `"E006: Undefined label: loop"`

**Line**: Line number where label is referenced

**Column**: Column where label reference appears

### E007: Invalid Directive

**What triggers it**: Directive is not recognized

**Sample input**: `.data 0x100` or `.foo`

**Sample message**: `"E007: Unknown directive: .data"` or `"E007: Unknown directive: .foo"`

**Line**: Line number of the directive

**Column**: Column where directive starts

### E008: Bad Memory Operand Syntax

**What triggers it**: Memory operand format is invalid

**Sample input**: `mrmovq %rax, %rbx` (should be `mrmovq D(rB), rA`)

**Sample message**: `"E008: Invalid memory operand format: %rax (expected D(rB) format)"`

**Line**: Line number of the instruction

**Column**: Column where memory operand appears

### E009: Misaligned Address (if enforced)

**What triggers it**: Address does not meet alignment requirements (if alignment is enforced)

**Sample input**: `.pos 0x5` followed by `.align 8` requirement

**Sample message**: `"E009: Address 0x5 is not aligned to 8-byte boundary"`

**Line**: Line number of the directive/instruction

**Column**: 0 (not applicable)

### E010: Trailing Junk Tokens

**What triggers it**: Extra tokens after a complete instruction/directive

**Sample input**: `halt extra_token` or `irmovq $0x10, %rax junk`

**Sample message**: `"E010: Unexpected token after instruction: extra_token"`

**Line**: Line number of the instruction

**Column**: Column where unexpected token starts

## Disassembly Error Codes

### E101: Unknown Opcode

**What triggers it**: Byte value does not correspond to any known Y86-64 opcode

**Sample input**: Byte `0xFF` at address 0x10

**Sample message**: `"E101: Unknown opcode: 0xFF at address 0x10"`

**Address**: Address where unknown byte occurs

**Offset**: Byte offset in input (if address not available)

### E102: Invalid Instruction Format

**What triggers it**: Instruction format is invalid (e.g., missing bytes, invalid register byte)

**Sample input**: Byte sequence `0x30` (irmovq opcode) followed by only 1 byte (should be 9 more)

**Sample message**: `"E102: Invalid instruction format: irmovq requires 10 bytes, found only 2 at address 0x10"`

**Address**: Address where error occurs

**Offset**: Byte offset in input

### E103: Invalid Register Byte

**What triggers it**: Register byte contains invalid register ID (> 15)

**Sample input**: Byte `0x30` followed by `0xFF` (invalid register byte)

**Sample message**: `"E103: Invalid register byte: 0xFF (register ID must be 0-15) at address 0x11"`

**Address**: Address of the register byte

**Offset**: Byte offset in input

### E200: Empty Source Code

**What triggers it**: Source code is empty or null

**Sample input**: Empty file or null string

**Sample message**: `"E200: Empty source code"`

**Line**: 0

**Column**: 0

### E201: Assembly Failed

**What triggers it**: Unexpected exception during assembly

**Sample input**: Any input that causes an unhandled exception

**Sample message**: `"E201: Assembly failed: NullPointerException at line 5"`

**Line**: 0 or line where error occurred

**Column**: 0

### E202: Empty Bytecode

**What triggers it**: Input bytecode is empty or null

**Sample input**: Empty byte array

**Sample message**: `"E202: Empty bytecode"`

**Address**: 0

**Offset**: 0

### E203: Disassembly Failed

**What triggers it**: Unexpected exception during disassembly

**Sample input**: Any bytecode that causes an unhandled exception

**Sample message**: `"E203: Disassembly failed: ArrayIndexOutOfBoundsException at offset 10"`

**Address**: 0 or address where error occurred

**Offset**: 0 or offset where error occurred

## Error Reporting Rules

### When to Report

1. **Assembly**: Errors are collected during both passes, but pass 2 errors (undefined labels) are only detected after pass 1 completes
2. **Disassembly**: Errors are reported immediately when encountered
3. **Fatal vs Non-Fatal**: 
   - Syntax errors are fatal (assembly fails)
   - Some errors may be warnings (implementation-dependent)

### Error Collection

- **Assembly**: All errors are collected and returned in `AssemblyResult.errors`
- **Disassembly**: All errors are collected and returned in `DisassemblyResult.errors`
- **Multiple Errors**: Multiple errors can be reported for a single source file

### Error Order

- Errors are reported in the order they are encountered
- For assembly, pass 1 errors come before pass 2 errors
- Line numbers determine order for same-pass errors

## Error Message Format

### Consistency Rules

1. **Error Code**: Always prefix with error code: `"E###: Message"`
2. **Capitalization**: First letter capitalized, rest lowercase (except proper nouns, hex values)
3. **Punctuation**: Period at end of message
4. **Quotes**: Use quotes around user-provided values (e.g., `"E001: Unknown instruction: movq"`)
5. **Hex Format**: Use `0x` prefix, uppercase letters (e.g., `0xFF`)
6. **Line Numbers**: Include line number when available: `"at line N"`
7. **Context**: Include relevant context (address, column, previous definition)

### Message Format Template

```
E###: [Error description]: [user value] [context information]
```

**Examples:**
- `"E001: Unknown instruction: movq at line 5"`
- `"E005: Duplicate label: main (first defined at line 1) at line 10"`
- `"E101: Unknown opcode: 0xFF at address 0x10"`

### Examples

**Good:**
- `"E001: Unknown instruction: movq at line 5"`
- `"E005: Duplicate label: main (first defined at line 1) at line 10"`
- `"E002: Invalid register: %r15 at line 3, column 15"`
- `"E101: Unknown opcode: 0xFF at address 0x10"`

**Bad:**
- `"unknown instruction movq"` (no error code, no quotes, wrong capitalization)
- `"E005: Duplicate Label: main"` (wrong capitalization)
- `"E002: Invalid register %r15"` (missing quotes, no context)
- `"E101: Unknown opcode: 0xff"` (lowercase hex)

## Implementation Notes

1. **Error Objects**: Use `AsmError` and `DisasmError` classes
2. **Line Numbers**: Always 1-based (first line is 1)
3. **Column Numbers**: Use 0 if column information is not available
4. **Error Recovery**: Implementation-dependent (stop on first error vs. collect all errors)

## Future Error Types

### Warnings (Not Currently Implemented)

Potential warnings that could be added:
- Unused labels
- Labels defined but never referenced
- Address space gaps
- Alignment issues

These would be separate from errors and not cause assembly to fail.
