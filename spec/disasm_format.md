# Disassembler Output Format Specification

This document defines the exact format of disassembler output. This ensures consistent, deterministic output suitable for golden tests and debugging.

## Output Structure

Disassembler output consists of lines of text, where each line represents:
- A label definition
- An instruction
- A directive
- Empty lines (for readability)

## A) Label Policy

### Which Addresses Become Labels?

**Jump Targets:**
- All addresses referenced by `jmp`, `jle`, `jl`, `je`, `jne`, `jge`, `jg` instructions
- The destination address (8 bytes following opcode) becomes a label

**Call Targets:**
- All addresses referenced by `call` instructions
- The destination address becomes a label

**Label Naming Scheme:**
- Format: `L` + 16-digit zero-padded uppercase hex address
- Always exactly 16 hex digits (covers full 64-bit address space)
- Always uppercase letters (A-F)
- Always zero-padded on the left

**Examples:**
- Address `0x30` → `L0000000000000030`
- Address `0x100` → `L0000000000000100`
- Address `0x0` → `L0000000000000000`
- Address `0xFFFFFFFFFFFFFFFF` → `LFFFFFFFFFFFFFFFF`

**Rules:**
1. Same address always produces the same label (deterministic)
2. Labels are generated **on-demand** (when a jump/call target is encountered)
3. Labels are **not** generated for every address, only for referenced targets
4. No random elements in label generation
5. Labels are case-sensitive (uppercase L, uppercase hex)

### Label Definitions

Labels appear on their own line, followed by a colon:

```
L0000000000000030:
    irmovq $0x100, %rax
```

**Format**: `LABEL_NAME:`

**Spacing**: No spaces before the colon, label appears on its own line (or same line as instruction with space after colon)

### Label Definitions

Labels appear on their own line, followed by a colon:

```
L0000000000000030:
    irmovq $0x100, %rax
```

**Format**: `LABEL_NAME:`

**Spacing**: No spaces before the colon, one space after (before next instruction if on same line, but typically on separate line)

## B) Instruction Formatting Policy

### General Format

```
[LABEL:] MNEMONIC [OPERANDS]
```

### Spacing Rules

**Mnemonic:**
- **Lowercase** (e.g., `irmovq`, not `IRMOVQ` or `Irmovq`)
- **Exactly one space** after mnemonic before first operand (if operands present)
- No trailing space if no operands (e.g., `halt` not `halt `)

**Operands:**
- **Comma and space** between operands: `, ` (comma + exactly one space)
- No space before comma
- No trailing space after last operand
- Example: `addq %rax, %rbx` (not `addq %rax,%rbx` or `addq %rax , %rbx`)

**Label:**
- On **separate line** (preferred) or same line with space after colon
- If on same line: `label: instruction` (space after colon required)

### Register Format

Registers are printed exactly as in assembly syntax:
- `%rax`, `%rcx`, `%rdx`, `%rbx`, `%rsp`, `%rbp`, `%rsi`, `%rdi`
- `%r8`, `%r9`, `%r10`, `%r11`, `%r12`, `%r13`, `%r14`
- `F` (no % prefix)

### Immediate Format

Immediates are printed with `$` prefix and hex format:
- `$0x100` (not `$256`)
- `$0x0` (not `$0`)
- Always uppercase hex letters

### Memory Format

Memory operands use the **canonical form** `D(rB)`:

**With Displacement:**
- Format: `0xHEX(%register)` - hex displacement
- Format: `DECIMAL(%register)` - decimal displacement (if small)
- **Canonical**: Always use hex with `0x` prefix for consistency
- Example: `0x100(%rsi)`, `0x8(%rsp)`

**Zero Displacement:**
- Format: `(%register)` - parentheses required even for zero
- Example: `(%rax)`, `(%rsp)`

**Negative Displacement:**
- Format: `-DECIMAL(%register)` or `-0xHEX(%register)`
- Example: `-8(%rsp)`, `-0x10(%rbp)`

**Canonical Choice:**
- **Always use hex format with `0x` prefix** for displacements
- Decimal is acceptable but hex is preferred for consistency
- Zero displacement: `(%register)` (no `0x0` shown)

### Label References

Label references use the generated label name:
- `call L0000000000000030`
- `jmp L0000000000000100`

## C) .pos Emission Policy

### When .pos is Emitted

**At Segment Boundaries:**
- `.pos` is emitted when the disassembler detects a **segment boundary**
- A segment boundary occurs when:
  1. The address jumps (not sequential continuation)
  2. A gap larger than expected instruction size is detected
  3. The disassembler starts processing a new segment

**Format:**
- `.pos` + space + hex address (uppercase, with `0x` prefix)
- Example: `.pos 0x100`

**When Gaps Occur:**
- If there's a gap in the bytecode (e.g., address 0x10 to 0x100), `.pos` is emitted
- The disassembler assumes this indicates a new segment
- No zero-filling is shown (gaps are not represented)

**Example:**
```
.pos 0
    irmovq $0x100, %rax
    halt

.pos 0x300
stack:
    .quad 0x0
```

This shows two segments separated by a `.pos` directive.

### .quad Directive

Data values are disassembled as `.quad` directives:

```
.quad 0x1234567890ABCDEF
```

**Format**: `.quad` + space + hex value (uppercase, with `0x` prefix)

## Complete Output Example

```
.pos 0
    irmovq stack, %rsp
    call L0000000000000010
    halt

L0000000000000010:
    irmovq $0x42, %rax
    addq %rax, %rbx
    ret

.pos 0x300
stack:
    .quad 0x0
```

## Special Cases

### Start Sequence

If the disassembler detects a standard startup sequence:
```
.pos ADDRESS
    irmovq stack, %rsp
    call main
    halt
```

It may format it specially (implementation-dependent).

### Arrays

Arrays (sequences of `.quad` directives) may be grouped:

```
array:
    .quad 0x1
    .quad 0x2
    .quad 0x3
```

### Stack Declaration

Stack segments are typically labeled:

```
.pos 0x300
stack:
```

## D) Numeric Formatting Policy

### Canonical Choice: Always Hex with 0x

**All numeric values use hex format with `0x` prefix:**
- Addresses: `0x100` (not `256` or `0x0100`)
- Immediates: `$0x42` (not `$66`)
- Displacements: `0x100(%rsi)` (not `256(%rsi)`)
- .quad values: `0x1234567890ABCDEF` (not decimal)

### Hex Formatting Rules

1. **Uppercase**: All hex digits use A-F (not a-f)
   - Example: `0xABCD` not `0xabcd`

2. **Prefix**: Always use `0x` prefix (not `0X` or `x`)

3. **Padding**: 
   - Labels: Zero-padded to 16 digits: `L0000000000000030`
   - Other values: No unnecessary leading zeros: `0x100` not `0x0100`

4. **Consistency**: Same value always formatted the same way

### When Decimal is Acceptable

- **Small values** (0-9) may be shown as decimal for readability
- **Preferred**: Always use hex for consistency
- **Error messages**: May use decimal for small values

### Examples

**Good (Canonical):**
- `irmovq $0x100, %rax`
- `rmmovq %rax, 0x8(%rsp)`
- `.quad 0x42`

**Acceptable (but not preferred):**
- `irmovq $256, %rax` (decimal)
- `rmmovq %rax, 8(%rsp)` (decimal displacement)

**Bad:**
- `irmovq $0xabcd, %rax` (lowercase hex)
- `irmovq $ABCD, %rax` (no 0x prefix)

## Determinism Guarantees

### Label Generation

- Same address → same label name
- No random elements
- Order-independent (address-based)

### Output Order

- Instructions appear in address order
- Labels appear before the instruction at that address
- Segments appear in the order they were encountered

### Stability

- Identical bytecode → identical disassembly
- Run-to-run consistency
- No time-dependent or random elements

## Error Output

When disassembly encounters an error, it should output:

```
Program failed to understand instruction?: XX
```

Where `XX` is the hex byte that couldn't be decoded.

## Implementation Notes

1. **Label Generation**: Labels are generated on-demand when a jump/call target is encountered
2. **Address Calculation**: Disassembler tracks current address based on instruction sizes
3. **Segment Detection**: `.pos` directives are emitted when address jumps (segment boundaries)
4. **Format Consistency**: All output follows these rules exactly for testability
