' This file contains executable examples of
' STACK operations (Last-In, First-Out).

' Create a numeric stack
STACK.CREATE N, nStack

' Push some numbers onto the numeric stack
FOR i = 1 TO 5
  STACK.PUSH nStack, i
  PRINT "Push "; i
NEXT i

' Pop numbers from stack until empty
STACK.ISEMPTY nStack, empty
WHILE NOT empty
  STACK.POP nStack, value
  PRINT "Pop, top value = "; value
  STACK.ISEMPTY nStack, empty
WEND

PRINT "Stack is empty"
PRINT ""

' Create a string stack
STACK.CREATE S, sStack

' Push some strings onto the string stack
s$ = "Last"
GOSUB sPush
s$ = "In"
GOSUB sPush
s$ = "First"
GOSUB sPush
s$ = "Out"
GOSUB sPush

STACK.ISEMPTY sStack, empty
WHILE NOT empty
  STACK.POP sStack, value$
  PRINT "Pop, top value = "; value$
  STACK.ISEMPTY sStack, empty
WEND

PRINT "Stack is empty"
END

sPush:
  PRINT "Push "; s$
  STACK.PUSH sStack, s$
RETURN
