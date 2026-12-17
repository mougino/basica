' This file contains executable examples of
' variable scopes (GLOBAL, LOCAL, STATIC) and #DIM ALL.

#DIM ALL

' 1. Multiple inline declarations of mixed types (numeric, string, array)
GLOBAL gScore, gPlayer$, gBoard[5]

' Main-level LOCAL variables (not visible inside functions unless passed or GLOBAL)
LOCAL i, localOnly

gScore = 100
gPlayer$ = "Alice"
localOnly = 999

FOR i = 1 TO 5
  gBoard[i] = i * 10
NEXT i

' 2. Re-declaring an existing variable in the same scope preserves its value
GLOBAL gScore
PRINT "gScore after re-declare (expect 100): "; gScore

' 3. Function testing LOCAL vs STATIC vs GLOBAL
FUNCTION NextTurn(bonus)
  LOCAL turnMsg$
  STATIC turnCount
  turnCount = turnCount + 1
  gScore = gScore + bonus
  turnMsg$ = "Turn #" + STR$(turnCount) + " for " + gPlayer$
  PRINT turnMsg$; " -> gScore = "; gScore; " | gBoard[3] = "; gBoard[3]
  RETURN turnCount
END FUNCTION

PRINT "Returned turn: "; NextTurn(10)
PRINT "Returned turn: "; NextTurn(25)
PRINT "Returned turn: "; NextTurn(50)

' 4. Verify separate STATIC state per function
FUNCTION OtherCounter()
  STATIC turnCount
  turnCount = turnCount + 10
  RETURN turnCount
END FUNCTION

PRINT "OtherCounter (expect 10): "; OtherCounter()
PRINT "OtherCounter (expect 20): "; OtherCounter()
PRINT "NextTurn again (expect 4): "; NextTurn(0)

' 5. Uncomment the line below to verify #DIM ALL catches undeclared variables:
' undeclaredVar = 42

PRINT "Scope & #DIM ALL tests complete!"

END
