' This file contains executable examples of
' the ARRAY.COPY command.

' Subroutine to print a numeric array
SUB array_print(a[], msg$)
  PRINT msg$
  ARRAY.LEN a[], l
  FOR i = 1 TO l
    PRINT a[i]
  NEXT i
  PRINT ""
END SUB

ARRAY.LOAD n1[], 1, 2, 3, 4, 5
array_print n1[], "Original array"

ARRAY.COPY n1[], n2[]
array_print n2[], "Straight copy"

ARRAY.COPY n1[], n3[2]
array_print n3[], "2 extras at end"

ARRAY.COPY n1[], n4[-2]
array_print n4[], "2 extras at front"

ARRAY.COPY n1[2, 3], n5[]
array_print n5[], "Trim to middle three"

ARRAY.COPY n1[1, 2], n6[-1]
array_print n6[], "Trim to first 2 and add 1 at start"

' ---------------------------------------------------------
' Subroutine to print a string array
SUB array_print_str(a$[], msg$)
  PRINT msg$
  ARRAY.LEN a$[], l
  FOR i = 1 TO l
    IF a$[i] = "" THEN PRINT "(empty)" ELSE PRINT a$[i]
  NEXT i
  PRINT ""
END SUB

ARRAY.LOAD str$[], "a", "b", "c", "d", "e"
array_print_str str$[], "Original array"

ARRAY.COPY str$[], n2$[]
array_print_str n2$[], "Straight copy"

ARRAY.COPY str$[], n3$[2]
array_print_str n3$[], "2 extras at end"

ARRAY.COPY str$[], n4$[-2]
array_print_str n4$[], "2 extras at front"

ARRAY.COPY str$[2, 3], n5$[]
array_print_str n5$[], "Trim to middle three"

ARRAY.COPY str$[1, 2], n6$[-1]
array_print_str n6$[], "Trim to first 2 and add 1 at start"

END
