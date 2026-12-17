' This file contains executable examples of
' FOR - NEXT operations. Examine
' the code and run this program.

PRINT "Example 1 - FOR TO NEXT"
FOR i = 1 TO 3
  PRINT i, ""; ' no newline
NEXT i
PRINT i * 10 ' has newline

' will print 1, 2, 3, 40

PRINT "Example 2 - FOR TO STEP NEXT"
FOR j = 1 TO 6 STEP 2
  PRINT j, "";
NEXT j
PRINT j * 10

' will print 1, 3, 5, 70
'
' If STEP is not present, STEP 1
' is assumed.

PRINT "Example 3 - FOR with variables"
start = 1
stop = 6
FOR index = start TO stop STEP 2 ' load the FOR loop with variable values
  PRINT index, "";
  stop = 2 ' NOTE that this does not affect the loop
NEXT index
PRINT index * 10

' will print 1, 3, 5, 70
'
' The loop will repeat until
' index > stop.
'
' If the STEP value is negative,
' the loop will repeat until
' index < stop.

PRINT "Example 4 - FOR with negative STEP"
start = 3
stop = 1
FOR index = start TO stop STEP -2
  PRINT index, "";
NEXT index
PRINT index * 10

' will print 3, 1, -10
'
' FOR loops can be nested to any number of levels.

PRINT "Example 5 - Nested FOR loops"
FOR i = 1 TO 2
  FOR j = 1 TO 2
    FOR k = 1 TO 2
      PRINT i, j, k
    NEXT k
  NEXT j
NEXT i

' The index variable name
' after NEXT is not required nor
' is it checked. It is essentially
' a comment to help you keep track
' of your nesting.

PRINT "Example 6 - Variable names containing TO or STEP are handled normally in basica, unlike RFO-BASIC/hBasic"

bottom = 2
top = 3
FOR index = botTOm TO top STEP 2
  PRINT index
NEXT

END
