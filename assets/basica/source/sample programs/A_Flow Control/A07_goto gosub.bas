' This file contains executable examples of
' GOTO and GOSUB operations. Examine
' the code and run this program.

' ---------------------------------------------------------
' GOTO Example (prints 1, 2)
PRINT "GOTO Example"

PRINT 1
GOTO skip
PRINT 1000
skip:
PRINT 2

' ---------------------------------------------------------
' GOSUB / RETURN Example (prints 1, 2, 3, 4, 5, done)
PRINT ""
PRINT "GOSUB Example"

PRINT 1
GOSUB subroutine
PRINT 4
PRINT 5
GOTO done

subroutine:
  PRINT 2
  PRINT 3
RETURN

done:
PRINT "done"

' ---------------------------------------------------------
' Computed GOTO / GOSUB Example (prints Second, Third)
PRINT ""
PRINT "Computed GOTO / GOSUB Example"

choice = 2
GOSUB choice, sub1, sub2, sub3
GOTO endDemo

sub1:
  PRINT "First"
RETURN

sub2:
  PRINT "Second"
RETURN

sub3:
  PRINT "Third"
RETURN

endDemo:
END
