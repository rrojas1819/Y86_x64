# Y86-64 Assembler/Disassembler Specification

This directory contains the complete specification for the Y86-64 assembler and disassembler. This spec serves as the **single source of truth** for behavior, ensuring consistency across implementations, tests, and future features (simulator, debugger, pipeline).

## Purpose

Someone should be able to implement the assembler/disassembler from scratch using only these documents and achieve identical behavior. This prevents accidental behavior changes during refactoring and enables:

- **Golden tests**: Expected outputs are documented
- **Simulator correctness**: Decoding rules are explicit
- **Pipeline simulation**: Instruction formats, sizes, and encoding are locked
- **Debugging UX**: Label/symbol conventions are consistent

## Specification Documents

### Core Specifications

- **[asm_syntax.md](asm_syntax.md)** - Assembly language grammar and syntax rules
- **[encoding.md](encoding.md)** - Byte-level instruction encoding (the real heart)
- **[directives.md](directives.md)** - Directive semantics (.pos, .align, .quad)
- **[disasm_format.md](disasm_format.md)** - Disassembler output format and conventions
- **[errors.md](errors.md)** - Error codes, messages, and when to error

### Examples and Fixtures

- **[examples/](examples/)** - Human-readable sample programs organized by category
- **[fixtures/expected/](fixtures/expected/)** - Known-good outputs for test fixtures

## Quick Reference

### Supported Instructions

**Control:**
- `halt` - Stop execution
- `nop` - No operation
- `ret` - Return from function

**Data Movement:**
- `rrmovq rA, rB` - Register to register move
- `irmovq V, rB` - Immediate to register
- `rmmovq rA, D(rB)` - Register to memory
- `mrmovq D(rB), rA` - Memory to register

**Conditional Moves:**
- `cmovle rA, rB` - Move if less or equal
- `cmovl rA, rB` - Move if less
- `cmove rA, rB` - Move if equal
- `cmovne rA, rB` - Move if not equal
- `cmovge rA, rB` - Move if greater or equal
- `cmovg rA, rB` - Move if greater

**Arithmetic/Logical:**
- `addq rA, rB` - Add
- `subq rA, rB` - Subtract
- `andq rA, rB` - Bitwise AND
- `orq rA, rB` - Bitwise OR

**Control Flow:**
- `jmp Dest` - Unconditional jump
- `jle Dest` - Jump if less or equal
- `jl Dest` - Jump if less
- `je Dest` - Jump if equal
- `jne Dest` - Jump if not equal
- `jge Dest` - Jump if greater or equal
- `jg Dest` - Jump if greater
- `call Dest` - Call function

**Stack:**
- `pushq rA` - Push register
- `popq rA` - Pop register

### Supported Directives

- `.pos ADDRESS` - Set current assembly address (creates new segment)
- `.quad VALUE` - Emit 8-byte value
- `.align N` - Align to N-byte boundary (if supported)

### Syntax Elements

- **Comments**: `#` to end of line
- **Labels**: `label:` (colon required)
- **Registers**: `%rax`, `%rcx`, `%rdx`, `%rbx`, `%rsp`, `%rbp`, `%rsi`, `%rdi`, `%r8` through `%r14`, `F`
- **Immediates**: `$0x123` or `$123` (decimal)
- **Memory**: `0x100(%rsi)` or `(%rax)` (displacement optional)

## Program Model

The assembler uses a **segment-based model**:

- Each `.pos` directive starts a new memory segment
- Segments are contiguous blocks of bytes starting at the specified address
- No zero-filling between segments (gaps are not represented)
- The `Program` object contains a list of `Segment` objects
- Each segment has a `startAddress` and `byte[]` data

This model is explicit: memory gaps are **not** represented. The simulator/loader is responsible for placing segments at their specified addresses.

## Determinism Guarantees

### Disassembler Labels

- Labels are **deterministic** and based on target address
- Format: `L` + 16-digit zero-padded hex address (e.g., `L0000000000000030`)
- Same address always produces the same label name
- Labels are generated on-demand during disassembly

### Symbol Tables

- Symbol tables preserve **source order** (as encountered in pass 1)
- Labels are recorded at the address where they are defined
- No sorting is applied (order matches source file)

### Output Stability

- Assembly output is **stable** run-to-run for identical input
- Disassembly output is **stable** run-to-run for identical bytecode
- No random elements in output generation
- Hex formatting is consistent (uppercase, zero-padded)

## Version

This specification applies to the current implementation. When behavior changes, this spec must be updated first.
