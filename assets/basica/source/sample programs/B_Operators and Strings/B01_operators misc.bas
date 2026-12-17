' This file contains executable examples of
' line continuation (_), leading-dot decimals (.5),
' integer division (\), DECR, and core helper functions.

PRINT "=== 1. Line Continuation (_) ==="
total_ = 10
sum = total_ + _ ' underscore at end of line continues onto next line
      20 + _
      .5        ' leading-dot decimal (.5 = 0.5)
PRINT "Expected: 30.5 | Actual: "; sum

PRINT "=== 2. Integer Division (\) & DECR ==="
PRINT "Expected: 3, -3 | Actual: "; 7 \ 2; ", "; -7 \ 2
x = 10
DECR x
DECR x, 3
PRINT "Expected: 6 | Actual: "; x

PRINT "=== 3. String Case & Timer Functions (LCASE$, UCASE$, TIMER) ==="
t0 = TIMER()
SLEEP 50
dt = TIMER() - t0
PRINT "Expected: basica, BASICA | Actual: "; LCASE$("BaSiCa"); ", "; UCASE$("BaSiCa")
PRINT "Elapsed ms (>= 50): "; dt

END
