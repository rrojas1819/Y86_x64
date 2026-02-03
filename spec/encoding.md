# Instruction Encoding Specification

This document defines the byte-level encoding for all Y86-64 instructions. This is the **single source of truth** for instruction encoding.

## Encoding Format

All instructions follow this general structure:

```
[opcode] [register byte] [immediate/memory/displacement bytes]
```

## A) Byte Ordering

All multi-byte values in Y86-64 use **little-endian** byte order:

- **Least significant byte (LSB) first**
- **Most significant byte (MSB) last**
- Applies to: immediates, displacements, addresses, .quad values

**Example**: The 64-bit value `0x1234567890ABCDEF` is encoded as:
```
Byte 0: EF (LSB)
Byte 1: CD
Byte 2: AB
Byte 3: 90
Byte 4: 78
Byte 5: 56
Byte 6: 34
Byte 7: 12 (MSB)
```

**Addresses:**
- All addresses are 8 bytes (64-bit)
- Stored in little-endian format
- Example: Address `0x0000000000000100` encoded as `00 01 00 00 00 00 00 00`

## C) Register ID Mapping

This is the **explicit, canonical** register encoding. This prevents register mapping bugs.

| ID | Register | Hex | Binary |
|----|----------|-----|--------|
| 0  | %rax     | 0x0 | 0000   |
| 1  | %rcx     | 0x1 | 0001   |
| 2  | %rdx     | 0x2 | 0010   |
| 3  | %rbx     | 0x3 | 0011   |
| 4  | %rsp     | 0x4 | 0100   |
| 5  | %rbp     | 0x5 | 0101   |
| 6  | %rsi     | 0x6 | 0110   |
| 7  | %rdi     | 0x7 | 0111   |
| 8  | %r8      | 0x8 | 1000   |
| 9  | %r9      | 0x9 | 1001   |
| 10 | %r10     | 0xA | 1010   |
| 11 | %r11     | 0xB | 1011   |
| 12 | %r12     | 0xC | 1100   |
| 13 | %r13     | 0xD | 1101   |
| 14 | %r14     | 0xE | 1110   |
| 15 | F        | 0xF | 1111   |

**Critical Rules:**
- %r8 = 8 (NOT 9)
- %r9 = 9 (NOT 10)
- F = 15 (used as "no register" in some contexts)
- Register IDs are 4-bit values (0-15)
- Register byte format: `(rA << 4) | rB` (high 4 bits = rA, low 4 bits = rB)

## B) Instruction Formats Table

This is the **complete truth table** for all Y86-64 instructions.

| Instruction | icode:ifun | Bytes | Encoding Fields | Notes |
|-------------|------------|-------|-----------------|-------|
| halt | 0x00 | 1 | `00` | No operands |
| nop | 0x10 | 1 | `10` | No operands |
| rrmovq rA,rB | 0x20 | 2 | `20 rA:rB` | Unconditional move |
| cmovle rA,rB | 0x21 | 2 | `21 rA:rB` | Move if ≤ (SF^OF \| ZF) |
| cmovl rA,rB | 0x22 | 2 | `22 rA:rB` | Move if < (SF^OF) |
| cmove rA,rB | 0x23 | 2 | `23 rA:rB` | Move if = (ZF) |
| cmovne rA,rB | 0x24 | 2 | `24 rA:rB` | Move if ≠ (~ZF) |
| cmovge rA,rB | 0x25 | 2 | `25 rA:rB` | Move if ≥ (~(SF^OF)) |
| cmovg rA,rB | 0x26 | 2 | `26 rA:rB` | Move if > (~(SF^OF) & ~ZF) |
| irmovq V,rB | 0x30 | 10 | `30 F:rB imm64` | F=0xF (no source reg) |
| rmmovq rA,D(rB) | 0x40 | 10 | `40 rA:rB disp64` | Store rA to memory |
| mrmovq D(rB),rA | 0x50 | 10 | `50 rA:rB disp64` | Load memory to rA |
| addq rA,rB | 0x60 | 2 | `60 rA:rB` | rB = rA + rB |
| subq rA,rB | 0x61 | 2 | `61 rA:rB` | rB = rB - rA |
| andq rA,rB | 0x62 | 2 | `62 rA:rB` | rB = rA & rB |
| orq rA,rB | 0x63 | 2 | `63 rA:rB` | rB = rA \| rB |
| jmp Dest | 0x70 | 9 | `70 dest64` | Unconditional jump |
| jle Dest | 0x71 | 9 | `71 dest64` | Jump if ≤ |
| jl Dest | 0x72 | 9 | `72 dest64` | Jump if < |
| je Dest | 0x73 | 9 | `73 dest64` | Jump if = |
| jne Dest | 0x74 | 9 | `74 dest64` | Jump if ≠ |
| jge Dest | 0x75 | 9 | `75 dest64` | Jump if ≥ |
| jg Dest | 0x76 | 9 | `76 dest64` | Jump if > |
| call Dest | 0x80 | 9 | `80 dest64` | Call function |
| ret | 0x90 | 1 | `90` | Return |
| pushq rA | 0xA0 | 2 | `A0 rA:F` | F=0xF (no dest reg) |
| popq rA | 0xB0 | 2 | `B0 rA:F` | F=0xF (no source reg) |

**Encoding Field Format:**
- `rA:rB` = register byte: `(rA << 4) | rB`
- `imm64` = 64-bit immediate (8 bytes, little-endian)
- `disp64` = 64-bit displacement (8 bytes, little-endian)
- `dest64` = 64-bit destination address (8 bytes, little-endian)
- `F` = register F (0xF), used as placeholder

## Instruction Encodings (Detailed)

### Format: NONE (1 byte)

No operands.

#### halt
- **Opcode**: `0x00`
- **Size**: 1 byte
- **Encoding**: `00`

#### nop
- **Opcode**: `0x10`
- **Size**: 1 byte
- **Encoding**: `10`

#### ret
- **Opcode**: `0x90`
- **Size**: 1 byte
- **Encoding**: `90`

### Format: R (2 bytes)

Single register operand.

#### pushq rA
- **Opcode**: `0xA0`
- **Size**: 2 bytes
- **Encoding**: `A0 [rA F]`
- **Byte 1**: `0xA0`
- **Byte 2**: `(rA << 4) | 0xF`

#### popq rA
- **Opcode**: `0xB0`
- **Size**: 2 bytes
- **Encoding**: `B0 [rA F]`
- **Byte 1**: `0xB0`
- **Byte 2**: `(rA << 4) | 0xF`

### Format: RR (2 bytes)

Two register operands.

#### rrmovq rA, rB
- **Opcode**: `0x20`
- **Size**: 2 bytes
- **Encoding**: `20 [rA rB]`
- **Byte 1**: `0x20`
- **Byte 2**: `(rA << 4) | rB`

#### cmovle rA, rB
- **Opcode**: `0x21`
- **Size**: 2 bytes
- **Encoding**: `21 [rA rB]`

#### cmovl rA, rB
- **Opcode**: `0x22`
- **Size**: 2 bytes
- **Encoding**: `22 [rA rB]`

#### cmove rA, rB
- **Opcode**: `0x23`
- **Size**: 2 bytes
- **Encoding**: `23 [rA rB]`

#### cmovne rA, rB
- **Opcode**: `0x24`
- **Size**: 2 bytes
- **Encoding**: `24 [rA rB]`

#### cmovge rA, rB
- **Opcode**: `0x25`
- **Size**: 2 bytes
- **Encoding**: `25 [rA rB]`

#### cmovg rA, rB
- **Opcode**: `0x26`
- **Size**: 2 bytes
- **Encoding**: `26 [rA rB]`

#### addq rA, rB
- **Opcode**: `0x60`
- **Size**: 2 bytes
- **Encoding**: `60 [rA rB]`

#### subq rA, rB
- **Opcode**: `0x61`
- **Size**: 2 bytes
- **Encoding**: `61 [rA rB]`

#### andq rA, rB
- **Opcode**: `0x62`
- **Size**: 2 bytes
- **Encoding**: `62 [rA rB]`

#### orq rA, rB
- **Opcode**: `0x63`
- **Size**: 2 bytes
- **Encoding**: `63 [rA rB]`

### Format: IR (10 bytes)

Immediate and register.

#### irmovq V, rB
- **Opcode**: `0x30`
- **Size**: 10 bytes
- **Encoding**: `30 [F rB] [V (8 bytes, little-endian)]`
- **Byte 1**: `0x30`
- **Byte 2**: `(0xF << 4) | rB`
- **Bytes 3-10**: 64-bit immediate value in little-endian format

**Example**: `irmovq $0x1234567890ABCDEF, %rax`
- `30 F0 EF CD AB 90 78 56 34 12`

### Format: RM (10 bytes)

Register and memory.

#### rmmovq rA, D(rB)
- **Opcode**: `0x40`
- **Size**: 10 bytes
- **Encoding**: `40 [rA rB] [D (8 bytes, little-endian)]`
- **Byte 1**: `0x40`
- **Byte 2**: `(rA << 4) | rB`
- **Bytes 3-10**: 64-bit displacement in little-endian format

**Example**: `rmmovq %rax, 0x100(%rsi)`
- `40 06 00 01 00 00 00 00 00 00`

### Format: MR (10 bytes)

Memory and register.

#### mrmovq D(rB), rA
- **Opcode**: `0x50`
- **Size**: 10 bytes
- **Encoding**: `50 [rA rB] [D (8 bytes, little-endian)]`
- **Byte 1**: `0x50`
- **Byte 2**: `(rA << 4) | rB`
- **Bytes 3-10**: 64-bit displacement in little-endian format

**Example**: `mrmovq 0x100(%rsi), %rax`
- `50 06 00 01 00 00 00 00 00 00`

### Format: DEST (9 bytes)

Destination address (for jumps and calls).

#### jmp Dest
- **Opcode**: `0x70`
- **Size**: 9 bytes
- **Encoding**: `70 [Dest (8 bytes, little-endian)]`
- **Byte 1**: `0x70`
- **Bytes 2-9**: 64-bit destination address in little-endian format

#### jle Dest
- **Opcode**: `0x71`
- **Size**: 9 bytes
- **Encoding**: `71 [Dest]`

#### jl Dest
- **Opcode**: `0x72`
- **Size**: 9 bytes
- **Encoding**: `72 [Dest]`

#### je Dest
- **Opcode**: `0x73`
- **Size**: 9 bytes
- **Encoding**: `73 [Dest]`

#### jne Dest
- **Opcode**: `0x74`
- **Size**: 9 bytes
- **Encoding**: `74 [Dest]`

#### jge Dest
- **Opcode**: `0x75`
- **Size**: 9 bytes
- **Encoding**: `75 [Dest]`

#### jg Dest
- **Opcode**: `0x76`
- **Size**: 9 bytes
- **Encoding**: `76 [Dest]`

#### call Dest
- **Opcode**: `0x80`
- **Size**: 9 bytes
- **Encoding**: `80 [Dest (8 bytes, little-endian)]`
- **Byte 1**: `0x80`
- **Bytes 2-9**: 64-bit destination address in little-endian format

## Byte Order (Endianness)

All multi-byte values (immediates, displacements, addresses) are stored in **little-endian** format:

- Least significant byte first
- Most significant byte last

**Example**: The 64-bit value `0x1234567890ABCDEF` is encoded as:
```
EF CD AB 90 78 56 34 12
```

## Instruction Size Summary

| Size | Instructions |
|------|--------------|
| 1 byte | halt, nop, ret |
| 2 bytes | rrmovq, cmovXX, addq, subq, andq, orq, pushq, popq |
| 9 bytes | jmp, jXX, call |
| 10 bytes | irmovq, rmmovq, mrmovq |

## D) Immediate Range Rules

### Signed vs Unsigned

**All immediates and addresses are treated as signed 64-bit integers:**
- Range: -2^63 to 2^63-1
- Two's complement representation
- Negative values are allowed

### Immediate Width by Context

**irmovq:**
- 64-bit immediate (imm64)
- Range: -2^63 to 2^63-1
- Error if value cannot be represented in 64 bits (assembler should validate)

**Memory Displacements (rmmovq, mrmovq):**
- 64-bit displacement (disp64)
- Range: -2^63 to 2^63-1
- Can be negative (e.g., `-8(%rsp)`)

**Jump/Call Addresses:**
- 64-bit address (dest64)
- Range: 0 to 2^64-1 (unsigned, but typically treated as signed for sign extension)
- Can be label reference or immediate

**.quad Directive:**
- 64-bit value
- Range: -2^63 to 2^63-1 (signed) or 0 to 2^64-1 (unsigned, implementation-dependent)
- Stored as 8 bytes little-endian

### Error Conditions

**Assembler errors if:**
- Immediate value cannot be parsed as a number
- Immediate value is outside representable range (implementation-dependent)
- For irmovq: value outside signed 64-bit range → Error
- For .quad: value outside 64-bit range → Error (implementation may allow unsigned)

## E) Condition Codes and Branch Logic

### Condition Code Flags

Y86-64 has three condition code flags:

- **ZF (Zero Flag)**: Set to 1 if the result of the last arithmetic/logical operation was zero
- **SF (Sign Flag)**: Set to 1 if the result was negative (MSB = 1)
- **OF (Overflow Flag)**: Set to 1 if the last operation caused signed overflow

**Note**: There is no carry flag (CF) in Y86-64.

### Setting Condition Codes

**OPq instructions set condition codes:**
- `addq rA, rB`: Sets ZF, SF, OF based on rB = rA + rB
- `subq rA, rB`: Sets ZF, SF, OF based on rB = rB - rA
- `andq rA, rB`: Sets ZF, SF based on rB = rA & rB (OF = 0)
- `orq rA, rB`: Sets ZF, SF based on rB = rA | rB (OF = 0)

**Other instructions:**
- `irmovq`, `rrmovq`, `cmovXX`: Do NOT set condition codes
- `mrmovq`, `rmmovq`: Do NOT set condition codes
- `pushq`, `popq`: Do NOT set condition codes

### Reading Condition Codes

**Conditional Moves (cmovXX):**
- `cmovle`: Move if (SF^OF) | ZF
- `cmovl`: Move if SF^OF
- `cmove`: Move if ZF
- `cmovne`: Move if ~ZF
- `cmovge`: Move if ~(SF^OF)
- `cmovg`: Move if ~(SF^OF) & ~ZF

**Conditional Jumps (jXX):**
- `jle`: Jump if (SF^OF) | ZF
- `jl`: Jump if SF^OF
- `je`: Jump if ZF
- `jne`: Jump if ~ZF
- `jge`: Jump if ~(SF^OF)
- `jg`: Jump if ~(SF^OF) & ~ZF

**Unconditional:**
- `jmp`: Always jumps (does not read condition codes)
- `rrmovq`: Always moves (does not read condition codes)

### Condition Code Behavior

**Initial State:**
- Condition codes are undefined at program start
- Must be set by an OPq instruction before use

**Preservation:**
- Condition codes persist until the next OPq instruction
- Non-OPq instructions do not modify condition codes

## Encoding Validation Rules

1. **Register IDs**: Must be 0-15 (4 bits)
2. **Opcode bytes**: Must match exactly (no variations)
3. **Byte alignment**: All instructions start at byte boundaries
4. **Little-endian**: All multi-byte values use little-endian
5. **Immediate range**: Must fit in specified width (64-bit for imm64, disp64, dest64)

## Special Cases

### irmovq Register Byte

The `irmovq` instruction uses `0xF` (register F) as the source register in byte 2:
- This is a Y86-64 convention (no source register for immediate)
- Always encoded as `(0xF << 4) | rB`

### pushq/popq Register Byte

The `pushq` and `popq` instructions use `0xF` as the second register:
- This is a Y86-64 convention
- Always encoded as `(rA << 4) | 0xF`
