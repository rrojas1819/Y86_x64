# Directive Specification

This document defines the semantics of all assembler directives.

## A) .pos Directive

### Syntax

```
.pos ADDRESS
```

Where `ADDRESS` is a hex or decimal number (can be negative, but typically positive).

### Semantics

The `.pos` directive **sets the current assembly address to ADDRESS** and **starts a new segment**.

**Behavior:**
1. If a segment is currently being assembled, it is **finalized** (bytes are committed to a Segment object)
2. A **new segment is started** at the specified address
3. All subsequent instructions/directives are assembled at addresses starting from `ADDRESS`
4. The address counter advances from this point

**Segment Model (Recommended):**
- Each `.pos` directive creates a **new segment**
- Segments are stored as separate `Segment` objects in the `Program`
- **No zero-filling** between segments
- Memory gaps are **not represented** in the Program object
- The simulator/loader is responsible for placing segments at their addresses

**Example:**
```asm
.pos 0x0
    irmovq $1, %rax
    halt

.pos 0x100
    .quad 0xdeadbeef
```

**What this means:**
- **First segment** starts at 0x0, contains: `irmovq` (10 bytes) + `halt` (1 byte) = 11 bytes total
- **Second segment** starts at 0x100, contains: `.quad` (8 bytes)
- The gap from 0xB to 0xFF is **not represented** (no zero bytes)
- The Program object contains two Segment objects

### Multiple .pos Directives

- `.pos` can appear **multiple times** in a program
- Each occurrence starts a new segment
- Segments can be at **any address** (no ordering requirement)
- Segments can **overlap** in address space (simulator/loader must handle this)
- Segments are **independent** (no automatic linking between them)

### Address Format

- Hex: `.pos 0x100`
- Decimal: `.pos 256`
- Negative: `.pos -8` (allowed but unusual)
- Both hex and decimal are equivalent

### Default Address

If no `.pos` directive appears at the start of a program, assembly begins at address `0x0` by default.

## C) .quad Directive

### Syntax

```
.quad VALUE
```

Where `VALUE` is a hex or decimal number (can be negative).

### Semantics

The `.quad` directive **emits 8 bytes (64-bit value) little-endian** at the current assembly address.

**Behavior:**
1. The value is encoded as a 64-bit integer
2. Stored in **little-endian** byte order (LSB first)
3. The current address advances by **8 bytes**
4. Multiple `.quad` directives can appear sequentially

**Encoding:**
- Value is stored as 64-bit integer (signed or unsigned, implementation-dependent)
- Little-endian byte order: LSB at lowest address, MSB at highest address
- Example: `.quad 0x1234567890ABCDEF` emits: `EF CD AB 90 78 56 34 12`

**Example:**
```asm
.pos 0x100
array:
    .quad 0x1
    .quad 0x2
    .quad 0x3
```

**What this means:**
- Address 0x100-0x107: First quad (value 0x1)
- Address 0x108-0x10F: Second quad (value 0x2)
- Address 0x110-0x117: Third quad (value 0x3)
- Total: 24 bytes emitted

### Value Format

- Hex: `.quad 0x1234567890ABCDEF`
- Decimal: `.quad 42`
- Negative: `.quad -1` (stored as two's complement)
- Both hex and decimal are equivalent

### Value Range

- **Signed**: -2^63 to 2^63-1
- **Unsigned**: 0 to 2^64-1 (implementation-dependent)
- Error if value cannot be represented in 64 bits

### Use Cases

- Array initialization
- Stack setup
- Constant data
- Function pointers
- Global variables

## B) .align Directive

### Syntax

```
.align N
```

Where `N` is a positive integer (typically a power of 2: 1, 2, 4, 8, 16, etc.).

### Semantics

The `.align` directive **rounds the current address up to the next multiple of N**.

**Behavior:**
1. Calculate: `aligned_address = ((current_address + N - 1) / N) * N`
2. If `current_address` is already aligned, no change
3. If not aligned, insert zero bytes to reach the aligned address
4. The current address becomes the aligned address

**Error Conditions:**
- `N` must be a positive integer
- **Recommended**: Error if `N` is not a power of 2 (1, 2, 4, 8, 16, 32, 64)
- **Alternative**: Allow any positive integer (less strict)

**Example:**
```asm
.pos 0x5
    nop              # Address 0x5 (1 byte)
.align 8
    irmovq $1, %rax  # Address 0x8 (aligned to 8-byte boundary)
```

**What happens:**
- After `nop`, current address = 0x6
- `.align 8` rounds up to 0x8
- 2 zero bytes are inserted (addresses 0x6 and 0x7)
- `irmovq` starts at 0x8

**Use Cases:**
- Aligning data structures to cache line boundaries
- Ensuring proper alignment for SIMD operations
- Meeting ABI requirements

## D) Labels + Directives Interactions

### Can Labels Appear Before Directives?

**YES** - Labels can appear before directives.

**Example:**
```asm
data:
    .quad 5
```

**Semantics:**
- The label `data` refers to the **address where the directive's emitted data begins**
- In this case, `data` = address of the `.quad` directive's first byte
- The label is recorded at the current address (before the directive is processed)

### Label on Directive Line

**SUPPORTED** - Labels can appear on the same line as a directive.

**Example:**
```asm
data: .quad 5
```

**Semantics:**
- Same as above: `data` refers to the address of the `.quad`'s first byte
- Space after colon is required

### Label Before .pos

**Example:**
```asm
start:
    .pos 0x100
    halt
```

**Semantics:**
- The label `start` is recorded at address 0x100 (the address set by `.pos`)
- The label refers to the address **after** the `.pos` directive takes effect
- Labels are always recorded at the **current assembly address**

### Multiple Labels

**Example:**
```asm
label1:
label2:
    .quad 0x42
```

**Semantics:**
- Both `label1` and `label2` refer to the same address (where `.quad` begins)
- Duplicate labels are an error (see errors.md)

## Directive Processing

### Pass 1 (Address Calculation)

1. `.pos` directives update the current address counter
2. `.quad` directives advance the address by 8 bytes
3. Labels are recorded at the current address

### Pass 2 (Code Generation)

1. `.pos` directives finalize the previous segment and start a new one
2. `.quad` directives emit 8 bytes of data
3. Instructions are encoded at the current address

## Segment Model

The assembler uses a **segment-based memory model**:

- Each `.pos` directive creates a new `Segment` object
- Segments are stored in the `Program` object
- No zero-filling between segments
- Memory gaps are **not** represented in the Program

**Example:**
```asm
.pos 0
    halt

.pos 0x1000
    nop
```

This creates two segments:
- Segment 1: address 0x0, 1 byte (halt)
- Segment 2: address 0x1000, 1 byte (nop)

The gap from 0x1 to 0xFFF is **not** represented. The simulator/loader must handle address space layout.

## Error Conditions

### Invalid Address

- `.pos` with negative address → Error
- `.pos` with non-numeric value → Error

### Invalid Value

- `.quad` with value outside 64-bit range → Error (implementation-dependent)
- `.quad` with non-numeric value → Error

### Missing Directive

- Using undefined directive → Error (e.g., `.foo`)

## Implementation Notes

1. **Address Tracking**: The assembler maintains a `currentAddress` variable that is updated by directives and instructions
2. **Segment Finalization**: When a new `.pos` is encountered, the current segment's byte array is finalized and added to the Program
3. **Little-Endian**: All multi-byte values (including `.quad`) use little-endian encoding
4. **No Alignment**: Currently, no automatic alignment is performed (future: `.align` directive)
