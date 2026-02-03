# Array initialization example

.pos 0
    irmovq array, %rsi    # Load array address
    mrmovq 0(%rsi), %rax  # Load first element
    mrmovq 8(%rsi), %rbx  # Load second element
    addq %rbx, %rax       # Sum elements
    halt

.pos 0x100
array:
    .quad 0x1
    .quad 0x2
    .quad 0x3
