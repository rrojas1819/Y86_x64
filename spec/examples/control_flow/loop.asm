# Simple loop example

.pos 0
    irmovq $0x10, %rax    # Initialize counter
    irmovq $0x1, %rbx     # Decrement value

loop:
    subq %rbx, %rax       # Decrement counter
    jne loop              # Loop if not zero
    halt
