# Fixture Cases

This directory contains canonical test fixtures for the Y86-64 assembler and disassembler.

## Structure

Each fixture case is in its own directory:

```
001_case_name/
  input.ys          # Assembly source input
  expected.hex      # Expected hex byte output (space-separated)
  expected.dis.ys   # Expected disassembly output
```

## Fixture Naming

- Format: `###_descriptive_name`
- Numbers are sequential (001, 002, 003, ...)
- Names describe what the fixture tests

## Current Fixtures

### 001_nop_halt
- **Purpose**: Minimal smoke test
- **Tests**: Basic nop and halt instructions
- **Size**: 2 bytes

### 002_registers
- **Purpose**: Register encoding verification
- **Tests**: All 15 registers (rax through r14) with irmovq
- **Size**: 151 bytes (15 × 10-byte irmovq + 1-byte halt)

### 003_pos_quad
- **Purpose**: Directives and labels
- **Tests**: .pos directive, .quad directive, labels, multiple segments
- **Size**: 2 segments (code + data)

## Generating Expected Outputs

Expected outputs should be generated using the current stable assembler/disassembler:

1. **Assemble input.ys**:
   ```bash
   # Use your assembler to generate hex output
   # Save as expected.hex
   ```

2. **Disassemble expected.hex**:
   ```bash
   # Use your disassembler to generate assembly
   # Save as expected.dis.ys
   ```

3. **Verify determinism**:
   - Run disassembler twice on same input
   - Output should be identical
   - Labels should be deterministic

## Adding New Fixtures

When adding a new fixture:

1. Create directory: `###_descriptive_name/`
2. Add `input.ys` with assembly source
3. Generate `expected.hex` using assembler
4. Generate `expected.dis.ys` using disassembler
5. Verify outputs are deterministic
6. Update this README

## Verification

These fixtures serve as:
- **Golden tests**: Compare actual output to expected
- **Regression tests**: Ensure behavior doesn't change
- **Documentation**: Show what correct output looks like
- **CI foundation**: Can be used by automated tests later
