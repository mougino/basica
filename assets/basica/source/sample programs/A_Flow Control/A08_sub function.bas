' This file contains executable examples of
' SUB and FUNCTION procedures (by-value, by-reference,
' recursion, and array return values).

GLOBAL gCounter
gCounter = 100

SUB Banner(title$)
  PRINT "----------------------------"
  PRINT "  "; title$
  PRINT "----------------------------"
END SUB

SUB IncrementByRef(&x, amount)
  LOCAL temp
  temp = amount
  x += temp
END SUB

SUB TrackStatic()
  STATIC calls
  calls += 1
  gCounter += 1
  PRINT "TrackStatic call #"; calls; " | gCounter = "; gCounter
END SUB

FUNCTION AddNums(a, b)
  AddNums = a + b
END FUNCTION

FUNCTION Greet$(person$)
  IF person$ = "" THEN
    Greet$ = "Hello, Stranger!"
    EXIT FUNCTION
  END IF
  Greet$ = "Hello, " + person$ + "!"
END FUNCTION

FUNCTION Factorial(n)
  IF n <= 1 THEN
    Factorial = 1
  ELSE
    Factorial = n * Factorial(n - 1)
  END IF
END FUNCTION

FUNCTION MakeRange(startVal, count)[]
  DIM res[count]
  FOR i = 1 TO count
    res[i] = startVal + i - 1
  NEXT
  RETURN res[]
END FUNCTION

' --- Main Program ---
CLS
Banner "SUB & FUNCTION Test Suite"

PRINT "AddNums(15, 27) = "; AddNums(15, 27)
PRINT Greet$("Alice")
PRINT Greet$("")
PRINT

val = 10
PRINT "Before IncrementByRef: val = "; val
IncrementByRef(&val, 25)
PRINT "After IncrementByRef:  val = "; val
PRINT

TrackStatic()
TrackStatic()
TrackStatic()
PRINT

PRINT "Factorial(6) = "; Factorial(6)
PRINT

nums[] = MakeRange(10, 5)[]
ARRAY.LEN nums[], nLen
PRINT "MakeRange(10, 5)[] length = "; nLen; " -> ";
FOR i = 1 TO nLen
  PRINT nums[i]; " ";
NEXT
PRINT
PRINT
PRINT "SUB / FUNCTION tests completed!"
END
