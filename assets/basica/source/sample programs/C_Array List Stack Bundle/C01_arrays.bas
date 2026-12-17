' This file contains executable examples of
' Array operations. Examine the code
' and run this program.
'
' Arrays must be dimensioned (DIMed) before
' they can be used. DIM tells the program
' how many dimensions and elements you want.

DIM array_1[10]
DIM array_2[10, 5], array_3[10, 5, 3]

' The following example fills a
' numeric array with successive numbers
' and then prints the array.

PRINT "Example 1"

DIM able[2, 3, 4]
p = 0
FOR i = 1 TO 2
  FOR j = 1 TO 3
    FOR k = 1 TO 4
      able[i, j, k] = p
      INCR p
    NEXT k
  NEXT j
NEXT i

PRINT "Array able[] loaded"

buffer$ = ""
FOR i = 1 TO 2
  FOR j = 1 TO 3
    FOR k = 1 TO 4
      buffer$ = buffer$ + ", " + STR$(able[i, j, k])
    NEXT k
    PRINT i, j, buffer$
    buffer$ = ""
  NEXT j
NEXT i

' The following example fills a
' string array with successive values
' and then prints the array.

PRINT ""
PRINT "Example 2"

DIM able$[2, 3, 4]
p = 1
FOR i = 1 TO 2
  FOR j = 1 TO 3
    FOR k = 1 TO 4
      able$[i, j, k] = STR$(p)
      INCR p
    NEXT k
  NEXT j
NEXT i

PRINT "Array able$[] loaded"

buffer$ = ""
FOR i = 1 TO 2
  FOR j = 1 TO 3
    FOR k = 1 TO 4
      buffer$ = buffer$ + ", " + able$[i, j, k]
    NEXT k
    PRINT i, j, buffer$
    buffer$ = ""
  NEXT j
NEXT i

' ---------------------------------------------------------
' ARRAY.* Commands - Numeric Arrays

PRINT ""
ARRAY.LOAD x[], 3, 5, 6, 9, 1, _
                4, 2, 7, 8, 5, 4, 7, 4, 5, 6
title$ = "Original load"
GOSUB ShowNumbers

ARRAY.SORT x[]
title$ = "Sorted"
GOSUB ShowNumbers

ARRAY.REVERSE x[]
title$ = "Reversed"
GOSUB ShowNumbers

ARRAY.SHUFFLE x[]
title$ = "Shuffled"
GOSUB ShowNumbers

GOTO skip

ShowNumbers:
  PRINT title$
  ARRAY.LEN x[], length
  FOR i = 1 TO length
    PRINT x[i]; ", ";
  NEXT i
  PRINT ""
RETURN

skip:

' ---------------------------------------------------------
' Numeric array information extraction commands
' (Note: Input array comes first, output variable last)

PRINT ""
ARRAY.SUM x[], sum
PRINT "Sum = "; sum

ARRAY.AVERAGE x[], avg
PRINT "Average = "; avg

ARRAY.VARIANCE x[], var
PRINT "Variance = "; var

ARRAY.STD_DEV x[], sd
PRINT "Standard Deviation = "; sd

ARRAY.MIN x[], min
PRINT "Min = "; min

ARRAY.MAX x[], max
PRINT "Max = "; max

' ---------------------------------------------------------
' String array demos

PRINT ""
ARRAY.LOAD z$[], "abc", "def", "ghi", "jkl", _
                 "mno", "pqr", "stu", "vwx", "yz*"

PRINT "Loaded string array"

ARRAY.LEN z$[], length
FOR i = 1 TO length
  PRINT z$[i]; " ";
NEXT i
PRINT ""

PRINT "Reversed string array"
ARRAY.REVERSE z$[]

ARRAY.LEN z$[], length
FOR i = 1 TO length
  PRINT z$[i]; " ";
NEXT i
PRINT ""

END
