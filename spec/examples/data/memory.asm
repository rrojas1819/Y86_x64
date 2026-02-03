# Memory operations example

.pos 0
    irmovq $0x100, %rsi   # Base address
    irmovq $0x42, %rax    # Value to store
    rmmovq %rax, 0(%rsi)  # Store value
    mrmovq 0(%rsi), %rbx  # Load value back
    halt
