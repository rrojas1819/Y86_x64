# Assembly Syntax Specification

This document defines the grammar and syntax rules for Y86-64 assembly language.

## Lexical Structure

### A) Whitespace Behavior

**Spaces and Tabs:**
- Spaces and tabs are treated identically as whitespace
- Multiple consecutive spaces/tabs are collapsed to a single separator
- Leading whitespace at the start of a line is ignored
- Trailing whitespace at the end of a line is ignored
- Whitespace is required to separate tokens (e.g., `irmovq$0x10` is invalid)

**Newlines:**
- Newlines (`\n` or `\r\n`) separate statements
- Empty lines (lines containing only whitespace) are allowed and ignored
- A line can contain multiple statements if separated by semicolons (NOT SUPPORTED - each line is one statement)

### B) Case Sensitivity Rules

- **Instructions**: Case-insensitive (`halt`, `HALT`, `Halt`, `HaLt` all valid)
- **Registers**: Case-sensitive, lowercase required (`%rax` valid, `%RAX` invalid, `%Rax` invalid)
- **Labels**: Case-sensitive (`main:` and `Main:` are different labels)
- **Directives**: Case-sensitive, lowercase required (`.pos` valid, `.POS` invalid, `.Pos` invalid)
- **Hex digits**: Case-insensitive in hex numbers (`0xABCD` and `0xabcd` are equivalent)

### C) Allowed Numeric Formats

**Hex Numbers:**
- Format: `0x` or `0X` followed by hex digits
- Examples: `0x10`, `0XFF`, `0x1234567890ABCDEF`
- Case-insensitive: `0xABCD` = `0xabcd`
- Must start with `0x` or `0X` (not just `x`)

**Decimal Numbers:**
- Format: Optional `+` or `-` followed by digits
- Examples: `16`, `+42`, `-8`, `0`
- Leading zeros allowed: `00016` = `16`

**Negative Values:**
- Supported for immediates and addresses
- Format: `-` followed by number (decimal or hex)
- Examples: `-8`, `-0x10`
- Negative values are represented as two's complement 64-bit integers

**Not Supported:**
- Binary numbers (e.g., `0b1010`)
- Octal numbers (e.g., `0777`)
- Floating point numbers
- Scientific notation

### D) Register Spelling

**Standard Registers (with % prefix):**
- `%rax`, `%rcx`, `%rdx`, `%rbx`
- `%rsp`, `%rbp`, `%rsi`, `%rdi`
- `%r8`, `%r9`, `%r10`, `%r11`, `%r12`, `%r13`, `%r14`

**Special Register (no % prefix):**
- `F` (condition code register, encoded as 0xF)

**Rules:**
- Must be lowercase
- `%` prefix required for all except `F`
- No spaces: `% rax` is invalid
- Exact spelling required: `%rax` valid, `%RAX` invalid, `%r15` invalid

## B) Line Forms

A line can be one of the following forms:

### Empty Line
- Contains only whitespace
- Ignored during assembly
- Example: (blank line)

### Comment-Only Line
- Starts with `#` (after optional leading whitespace)
- Entire line is ignored
- Example: `# This is a comment`

### Label Definition
- Format: `identifier:`
- Colon is required
- Can appear on its own line or on the same line as an instruction
- Example: `main:` or `loop: irmovq $1, %rax`

**Label + Instruction on Same Line:**
- **SUPPORTED**: A label can appear on the same line as an instruction
- Format: `label: instruction`
- Must have space after colon
- Example: `loop: addq %rax, %rbx`
- The label refers to the address of the instruction

### Instruction Line
- Format: `mnemonic [operands]`
- Operands separated by commas
- Example: `irmovq $0x100, %rax`

### Directive Line
- Format: `.directive [arguments]`
- Starts with `.`
- Examples: `.pos 0x100`, `.quad 0x42`

### Combined Forms
- `label: instruction` - Label and instruction on same line (SUPPORTED)
- `label: directive` - Label and directive on same line (SUPPORTED)
- `# comment` - Comment-only line
- `label: # comment` - Label with comment (label is recorded, comment ignored)

**Not Supported:**
- Multiple instructions on one line (no semicolon separator)
- Multiple labels on one line
- Instructions without operands when operands are required

## Grammar

### Program Structure

```
program ::= (line)*
line ::= (label_def ':')? (instruction | directive | empty_or_comment)
```

### Label Definitions

```
label_def ::= identifier ':'
identifier ::= [a-zA-Z_][a-zA-Z0-9_]*
```

**Examples:**
- `main:`
- `loop:`
- `L123:`

**Rules:**
- Colon is required
- Label must start with letter or underscore
- Labels can contain letters, digits, underscores
- Labels are case-sensitive

### Instructions

```
instruction ::= mnemonic (operand_list)?
operand_list ::= operand (',' operand)*
operand ::= register | immediate | memory | label_ref
```

#### Registers

```
register ::= '%' register_name
register_name ::= 'rax' | 'rcx' | 'rdx' | 'rbx' | 'rsp' | 'rbp' | 'rsi' | 'rdi' | 'r8' | 'r9' | 'r10' | 'r11' | 'r12' | 'r13' | 'r14' | 'F'
```

**Examples:**
- `%rax`
- `%r8`
- `F` (special register, no % prefix)

#### Immediates

```
immediate ::= '$'? (hex_number | decimal_number | negative_number)
hex_number ::= '0x' [0-9A-Fa-f]+
decimal_number ::= [0-9]+
negative_number ::= '-' (hex_number | decimal_number)
```

**Examples:**
- `$0x100` - Hex immediate with $ prefix
- `$256` - Decimal immediate with $ prefix
- `$0x100` - Preferred format (always use $ prefix)
- `0x100` - Without $ is accepted in some contexts (label references)

**Rules:**
- `$` prefix is **recommended** and **preferred** for immediates
- `$` prefix is **optional** in some contexts (for backward compatibility)
- Negative values: `$-8`, `$-0x10`
- Value range: Signed 64-bit (-2^63 to 2^63-1)

**Not Supported:**
- Immediates without numeric value (e.g., `$label` - use label name directly)
- Floating point values
- Character literals (e.g., `$'A'`)

#### Memory Operands

```
memory ::= displacement? '(' register ')'
displacement ::= hex_number | decimal_number | negative_number
```

**Examples:**
- `0x100(%rsi)` - Address = 0x100 + %rsi (hex displacement)
- `(%rax)` - Address = %rax (zero displacement, parentheses required)
- `10(%rbp)` - Address = 10 + %rbp (decimal displacement)
- `-8(%rsp)` - Address = %rsp - 8 (negative displacement)

**Rules:**
- Parentheses are **required** even for zero displacement: `(%rax)` not `%rax`
- Displacement is optional: `(%rax)` means displacement = 0
- Displacement can be negative: `-8(%rsp)`
- Displacement range: Signed 64-bit
- Register must be a valid register name

**Not Supported:**
- Indexed addressing: `(%rax,%rbx)` - NOT SUPPORTED
- Scale factors: `(%rax,%rbx,4)` - NOT SUPPORTED
- Memory without register: `0x100` (use immediate or label)
- Multiple registers: `(%rax,%rbx)` - NOT SUPPORTED

#### Label References

```
label_ref ::= identifier
```

**Examples:**
- `jmp main` - Jump to label `main`
- `call loop` - Call label `loop`
- `irmovq main, %rax` - Load address of `main` into %rax

**Rules:**
- Label name must match exactly (case-sensitive)
- Label must be defined elsewhere in the program (forward references allowed)
- Label can be used as immediate value in `irmovq` (address of label)
- No `$` prefix needed for label references

**Not Supported:**
- Label arithmetic: `main+4` - NOT SUPPORTED
- Label offsets: `main.offset` - NOT SUPPORTED
- External labels: `extern main` - NOT SUPPORTED
- Label expressions: `main+loop` - NOT SUPPORTED

### Directives

#### .pos Directive

```
directive_pos ::= '.pos' address
address ::= hex_number | decimal_number
```

**Examples:**
- `.pos 0`
- `.pos 0x100`

**Semantics:**
- Sets the current assembly address
- Starts a new memory segment
- Subsequent instructions are assembled at this address
- Can appear multiple times in a program

#### .quad Directive

```
directive_quad ::= '.quad' value
value ::= hex_number | decimal_number
```

**Examples:**
- `.quad 0x1234567890ABCDEF`
- `.quad 42`

**Semantics:**
- Emits an 8-byte (64-bit) value
- Value is stored in little-endian format
- Address advances by 8 bytes

## Instruction Syntax by Format

### No Operands

```
halt
nop
ret
```

### Single Register

```
pushq register
popq register
```

### Two Registers

```
rrmovq register ',' register
cmovXX register ',' register
addq register ',' register
subq register ',' register
andq register ',' register
orq register ',' register
```

### Immediate and Register

```
irmovq immediate ',' register
```

### Register and Memory

```
rmmovq register ',' memory
```

### Memory and Register

```
mrmovq memory ',' register
```

### Destination (Label or Immediate)

```
jmp destination
jXX destination
call destination
```

Where `destination` can be:
- A label name (e.g., `main`)
- An immediate address (e.g., `$0x100`)

## Complete Examples

### Simple Program

```asm
.pos 0
main:
    irmovq $0x100, %rax
    addq %rax, %rbx
    halt
```

### With Labels

```asm
.pos 0
    irmovq stack, %rsp
    call main
    halt

main:
    irmovq $42, %rax
    ret
```

### With Memory

```asm
.pos 0
    mrmovq 0x100(%rsi), %rax
    rmmovq %rbx, 0x200(%rdi)
    halt
```

### Multiple Segments

```asm
.pos 0
    call main
    halt

main:
    ret

.pos 0x300
stack:
    .quad 0x0
```

## Syntax Errors

The following are syntax errors:

- Missing colon in label definition
- Invalid register name
- Missing comma between operands
- Invalid immediate format
- Invalid memory operand format
- Undefined label reference (caught in pass 2)
