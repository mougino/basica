' Whetstone Benchmark Demo
' Adapted from QBasic Whetstone Single Precision Benchmark
' (Original authors: Brian Wichmann, Harold Curnow, Roy Longbottom).
'
' Measures relative floating-point, integer, array, conditional,
' trigonometric, and procedure-call performance using CLOCK().

FUNCTION xtime()
  RETURN CLOCK() / 1000
END FUNCTION

FUNCTION normalize(t)
  RETURN ROUND(t * 1000) / 1000
END FUNCTION

DIM ex[4]
DIM results[8]
DIM ztime[8]
DIM heading$[8]
DIM ops[8]
DIM flops[8]

icount = 10
calibrate = 0
ixtra = 1
ix100 = 1

' Number of passes to average
Passes = 10

CLS

PRINT ""
PRINT "Whetstone Benchmark for basica"
PRINT ""
PRINT "Performing "; Passes; " Passes"

mTimeUsed = 0
Check = 0
FOR Pass = 1 TO Passes
  GOSUB Whetstones
NEXT Pass

PRINT ""
PRINT "Average Pass Time: "; normalize(mTimeUsed) / Passes; " secs"
PRINT ""

IF Check = 0 THEN
  PRINT "Calculation Error Detected"
ELSE
  PRINT "Calculations Correct"
END IF

END

' ---------------------------------------------------------
Whetstones:
  ' Initialize constants
  t = 0.49999975
  t0 = t
  t1 = 0.50000025
  t2 = 2

  n1 = 12 * ix100
  n2 = 14 * ix100
  n3 = 345 * ix100
  n4 = 210 * ix100
  n5 = 32 * ix100
  n6 = 899 * ix100
  n7 = 616 * ix100
  n8 = 93 * ix100
  n1mult = 10

  PRINT ""
  PRINT "Pass: "; Pass; " of "; Passes
  PRINT ""

  ' MODULE 1 - ARRAY ELEMENTS (N1 * 16 floating point calculations)
  stime = xtime()
  ex[1] = 1
  ex[2] = -1
  ex[3] = -1
  ex[4] = -1
  FOR ix = 1 TO ixtra
    FOR i = 1 TO n1 * n1mult
      ex[1] = (ex[1] + ex[2] + ex[3] - ex[4]) * t
      ex[2] = (ex[1] + ex[2] - ex[3] + ex[3]) * t
      ex[3] = (ex[1] - ex[2] + ex[3] + ex[4]) * t
      ex[4] = (-ex[1] + ex[2] + ex[3] + ex[4]) * t
    NEXT i
    t = 1.0 - t
  NEXT ix
  t = t0
  checsum = ex[4]
  rtime = xtime() - stime
  smflops = n1 * 16
  title$ = "N1 floating point"
  atype = 1
  section = 1
  GOSUB Pout

  ' MODULE 2 - ARRAY AS PARAMETER (N2 * 96 floating point calculations)
  stime = xtime()
  FOR ix = 1 TO ixtra
    FOR i = 1 TO n2
      GOSUB PA
    NEXT i
    t = 1.0 - t
  NEXT ix
  t = t0
  checsum = ex[4]
  rtime = xtime() - stime
  smflops = n2 * 96
  title$ = "N2 floating point"
  atype = 1
  section = 2
  GOSUB Pout

  ' MODULE 3 - CONDITIONAL JUMPS (N3 * 3 IF THEN ELSE)
  stime = xtime()
  j = 1
  FOR ix = 1 TO ixtra
    FOR i = 1 TO n3
      IF j <> 1 THEN
        j = 3
      ELSE
        j = 2
      END IF
      IF j <= 2 THEN
        j = 1
      ELSE
        j = 0
      END IF
      IF j >= 1 THEN
        j = 0
      ELSE
        j = 1
      END IF
    NEXT i
  NEXT ix
  checsum = j
  rtime = xtime() - stime
  smflops = n3 * 3
  title$ = "N3 if then else"
  atype = 2
  section = 3
  GOSUB Pout

  ' MODULE 4 - INTEGER ARITHMETIC (N4 * 15 fixed point operations)
  stime = xtime()
  j = 1
  k = 2
  l = 3
  FOR ix = 1 TO ixtra
    FOR i = 1 TO n4
      j = j * (k - j) * (l - k)
      k = l * k - (l - j) * k
      l = (l - k) * (k + j)
      ex[l - 1] = j + k + l
      ex[k - 1] = j * k * l
    NEXT i
  NEXT ix
  checsum = ex[2] + ex[1]
  rtime = xtime() - stime
  smflops = n4 * 15
  title$ = "N4 fixed point"
  atype = 2
  section = 4
  GOSUB Pout

  ' MODULE 5 - TRIGONOMETRIC FUNCTIONS (N5 * 26 calls & ops)
  stime = xtime()
  X = 0.5
  Y = 0.5
  FOR ix = 1 TO ixtra
    FOR i = 1 TO n5
      X = t * ATAN(t2 * SIN(X) * COS(X) / (COS(X + Y) + COS(X - Y) - 1))
      Y = t * ATAN(t2 * SIN(Y) * COS(Y) / (COS(X + Y) + COS(X - Y) - 1))
    NEXT i
    t = 1.0 - t
  NEXT ix
  t = t0
  checsum = Y
  rtime = xtime() - stime
  smflops = n5 * 26
  title$ = "N5 sin,cos etc."
  atype = 2
  section = 5
  GOSUB Pout

  ' MODULE 6 - PROCEDURE CALLS (N6 * 6 floating point operations)
  stime = xtime()
  X = 1
  Y = 1
  Z = 1
  FOR ix = 1 TO ixtra
    FOR i = 1 TO n6
      GOSUB P3
    NEXT i
  NEXT ix
  checsum = Z
  rtime = xtime() - stime
  smflops = n6 * 6
  title$ = "N6 floating point"
  atype = 1
  section = 6
  GOSUB Pout

  ' MODULE 7 - ARRAY REFERENCES (N7 * 3 assignments)
  stime = xtime()
  j = 1
  k = 2
  l = 3
  ex[1] = 1
  ex[2] = 2
  ex[3] = 3
  FOR ix = 1 TO ixtra
    FOR i = 1 TO n7
      GOSUB PO
    NEXT i
  NEXT ix
  checsum = ex[3]
  rtime = xtime() - stime
  smflops = n7 * 3
  title$ = "N7 assigns"
  atype = 2
  section = 7
  GOSUB Pout

  ' MODULE 8 - STANDARD FUNCTIONS (N8 * 4 calls & ops)
  stime = xtime()
  X = 0.75
  FOR ix = 1 TO ixtra
    FOR i = 1 TO n8
      X = SQR(ABS(LOG(X)) / t1)
    NEXT i
  NEXT ix
  checsum = X
  rtime = xtime() - stime
  smflops = n8 * 4
  title$ = "N8 exp,sqrt etc."
  atype = 2
  section = 8
  GOSUB Pout
RETURN

' ---------------------------------------------------------
PA:
  j = 0
  DO
    ex[1] = (ex[1] + ex[2] + ex[3] - ex[4]) * t
    ex[2] = (ex[1] + ex[2] - ex[3] + ex[3]) * t
    ex[3] = (ex[1] - ex[2] + ex[3] + ex[4]) * t
    ex[4] = (-ex[1] + ex[2] + ex[3] + ex[4]) * t / 2
    INCR j
  UNTIL j = 6
RETURN

PO:
  ex[j] = ex[k]
  ex[k] = ex[l]
  ex[l] = ex[j]
RETURN

P3:
  X = Y
  Y = Z
  X = t * (X + Y)
  Y = t1 * (X + Y)
  Z = (X + Y) / t2
RETURN

Pout:
  Check = Check + checsum
  ztime[section] = rtime
  heading$[section] = title$
  mTimeUsed = mTimeUsed + rtime

  IF calibrate = 1 THEN
    results[section] = checsum
    PRINT "#";
  END IF

  IF calibrate = 0 THEN
    PRINT heading$[section]; "  "; normalize(ztime[section]); " sec"
  END IF
RETURN
