' This file contains executable examples of
' IF - THEN - ELSEIF - ELSE operations.
' Examine the code and run this program.

' The code will print numbers
' 1 through 13 in sequence.

PRINT "Example 1 - Single-line IF"

IF 1 < 2 THEN PRINT 1 ELSE PRINT 1000
IF 1 > 2 THEN PRINT 2000 ELSE PRINT 2

PRINT "Example 2 - Block IF ... THEN ... END IF"

IF 1 THEN
  PRINT 3
  PRINT 4
END IF

PRINT "Example 3 - Block IF ... THEN ... ELSE ... END IF"

IF 0 THEN
  PRINT 3000
  PRINT 4000
ELSE
  PRINT 5
END IF

' Block IF (optional THEN)
' Note: In a multi-line IF ... END IF block,
' THEN is optional at the end of the IF / ELSEIF line.

PRINT "Example 4 - Block IF (optional THEN) and logical operators"

IF 0
  PRINT 4000
  PRINT 4001
ELSE
  PRINT 6
END IF
PRINT 7

IF 1 OR 0 THEN
  PRINT 8
  PRINT 9
ELSE
  PRINT 5000
  PRINT 5001
END IF
PRINT 10

IF 1 AND 0 THEN
  PRINT 6000
  PRINT 6001
ELSE
  PRINT 11
  PRINT 12
END IF
PRINT 13

PRINT "Example 5 - Nested IF blocks"

IF 1 = 1 THEN
  PRINT 1
  IF 1 = 2 THEN
    PRINT 1000
  ELSE
    PRINT 2
  END IF
  PRINT 3
END IF

IF 3 <> 3 THEN
  PRINT 2000
  IF 1 = 2 THEN
    PRINT 1000
  ELSE
    PRINT 2000
  END IF
  PRINT 3000
ELSE
  PRINT 4
  PRINT 5
END IF

IF 1 AND 1
  PRINT 6
  IF 1 THEN
    PRINT 7
    IF 2 THEN
      PRINT 8
      PRINT 9
    ELSE
      PRINT 9000
    END IF
    PRINT 10
  END IF
  PRINT 11
END IF

' ELSEIF (or ELSE IF) chains a sequence of exclusive conditions.
' Only the first matching branch is executed.
' Note that THEN is optional.

PRINT "Example 6 - ELSEIF"

x = 1
IF x = 3
  PRINT 3
ELSEIF x = 2 THEN
  PRINT 2
ELSEIF x = 1
  PRINT 12
ELSEIF x = 4 THEN
  PRINT 4
ELSEIF x = 3
  PRINT 3000
END IF

' ELSEIF may be followed by a final ELSE;
' any ELSEIF placed after ELSE will never be reached.

PRINT "Example 7 - ELSEIF with final ELSE"

x = 1
IF x = 3
  PRINT 3
ELSEIF x = 4
  PRINT 4
ELSE
  PRINT 13
ELSEIF x = 1
  PRINT 1
END IF

END
