' This file contains executable examples of
' ITERATE (FOR, WHILE, DO) and EXIT (FOR, WHILE, DO).
' Examine the code and run this program to compare
' expected vs. actual results.

' ---------------------------------------------------------
PRINT "=== Example 1: ITERATE FOR & EXIT FOR ==="
PRINT "Expected: 1, 2, 4, 5 (skips 3, stops at 6)"
PRINT "Actual  : ";

first = 1
FOR i = 1 TO 10
  IF i = 3 THEN ITERATE FOR ' skip 3 and jump to NEXT i
  IF i = 6 THEN EXIT FOR    ' abort loop completely at 6
  IF NOT first THEN PRINT ", ";
  PRINT i;
  first = 0
NEXT i
PRINT ""

' ---------------------------------------------------------
PRINT ""
PRINT "=== Example 2: ITERATE WHILE & EXIT WHILE ==="
PRINT "Expected: 10, 20, 40, 50 (skips 30, stops at 60)"
PRINT "Actual  : ";

n = 0
first = 1
WHILE n < 100
  INCR n, 10
  IF n = 30 THEN ITERATE WHILE ' jump back to WHILE condition
  IF n = 60 THEN EXIT WHILE    ' jump past WEND
  IF NOT first THEN PRINT ", ";
  PRINT n;
  first = 0
WEND
PRINT ""

' ---------------------------------------------------------
PRINT ""
PRINT "=== Example 3: ITERATE DO & EXIT DO ==="
PRINT "Expected: 2, 4, 8 (skips 6, exits at 10)"
PRINT "Actual  : ";

x = 0
first = 1
DO
  INCR x, 2
  IF x = 6 THEN ITERATE DO ' jump to LOOP UNTIL test
  IF x = 10 THEN EXIT DO   ' exit DO loop immediately
  IF NOT first THEN PRINT ", ";
  PRINT x;
  first = 0
LOOP UNTIL x >= 20
PRINT ""

' ---------------------------------------------------------
PRINT ""
PRINT "=== Example 4: Nested Loops (Inner EXIT / Outer ITERATE) ==="
PRINT "Expected: [1:1] [1:2] [3:1] [3:2]"
PRINT "Actual  : ";

FOR outer = 1 TO 3
  IF outer = 2 THEN ITERATE FOR ' skip entire outer=2 pass
  FOR inner = 1 TO 5
    IF inner = 3 THEN EXIT FOR   ' exit only the inner FOR loop
    PRINT "["; outer; ":"; inner; "] ";
  NEXT inner
NEXT outer
PRINT ""

END
