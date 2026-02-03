# Expected Output Fixtures

This directory contains known-good outputs for test fixtures.

## Structure

Each test fixture should have:
- Input file (assembly source or bytecode)
- Expected output file (assembly result or disassembly)

## Naming Convention

- `test_NAME_input.asm` - Assembly source input
- `test_NAME_expected.hex` - Expected hex output
- `test_NAME_input.hex` - Bytecode input
- `test_NAME_expected.asm` - Expected disassembly output

## Usage

These fixtures serve as:
1. **Golden tests** - Compare actual output to expected
2. **Regression tests** - Ensure behavior doesn't change
3. **Documentation** - Show what correct output looks like

## Adding Fixtures

When adding a new fixture:
1. Create input file
2. Run assembler/disassembler
3. Save output as expected file
4. Document in this README
