# Fixtures Directory

This directory contains canonical test fixtures and expected outputs.

## Structure

```
fixtures/
  cases/              # Individual test cases
    001_nop_halt/
    002_registers/
    003_pos_quad/
    ...
  expected/           # Legacy expected outputs (if any)
  README.md          # This file
```

## Purpose

Fixtures are **canonical truth** - they represent known-good inputs and expected outputs. Unlike examples (which are for human browsing), fixtures must be:

- **Stable**: Outputs don't change run-to-run
- **Deterministic**: Same input always produces same output
- **Complete**: Include both input and expected output
- **Verified**: Manually or automatically checked

## Fixture Format

Each fixture case contains:

- `input.ys` - Assembly source code (Y86-64 syntax)
- `expected.hex` - Expected hex byte output (space-separated)
- `expected.dis.ys` - Expected disassembly output

## Usage

### Manual Verification

1. Assemble `input.ys` → compare to `expected.hex`
2. Disassemble `expected.hex` → compare to `expected.dis.ys`

### Automated Verification (Future)

A verification script can:
1. Read `input.ys`
2. Run assembler → compare to `expected.hex`
3. Run disassembler on `expected.hex` → compare to `expected.dis.ys`
4. Report any differences

## Relationship to Examples

- **Examples** (`spec/examples/`): Human-readable, casual demos, can include non-canonical stuff
- **Fixtures** (`spec/fixtures/`): Canonical truth, must be stable, used by tests

Both serve different purposes and can coexist.
