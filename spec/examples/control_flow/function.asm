# Function call example

.pos 0
    irmovq stack, %rsp    # Initialize stack pointer
    call main             # Call main function
    halt

main:
    irmovq $0x42, %rax    # Return value
    ret                   # Return

.pos 0x300
stack:
    .quad 0x0
