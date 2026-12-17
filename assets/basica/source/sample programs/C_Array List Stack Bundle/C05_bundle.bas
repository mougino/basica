' This file contains executable examples of
' the BUNDLE commands (key-value dictionaries).

' Subroutine to print any Bundle
SUB bprint(bundle, msg$)
  PRINT msg$

  ' Get the list of keys in this bundle and count them
  BUNDLE.KEYS bundle, list
  LIST.LEN list, size
  IF size = 0 THEN
    PRINT "Empty bundle"
    PRINT ""
    EXIT SUB
  END IF

  ' For each key, get its type and retrieve its value
  FOR i = 1 TO size
    LIST.GET list, i, key$
    BUNDLE.TYPE bundle, key$, type$
    IF type$ = "S" THEN
      BUNDLE.GET bundle, key$, value$
      PRINT key$, value$
    ELSE
      BUNDLE.GET bundle, key$, value
      PRINT key$, value
    END IF
  NEXT i

  PRINT ""
END SUB

' Create a bundle and print it
BUNDLE.CREATE b1
bprint b1, "A new, empty bundle"

' Put some keys and values
BUNDLE.PUT b1, "First_Name", "Frank"
BUNDLE.PUT b1, "Last_Name", "Smith"
BUNDLE.PUT b1, "Age", 44
BUNDLE.PUT b1, "Employee_Number", 163
bprint b1, "B1 with keys and values"

' Change the value of the Age key
BUNDLE.PUT b1, "Age", 45
bprint b1, "B1 with Age value changed"

' Check if a key exists, then remove it
BUNDLE.CONTAIN b1, "Age", hasAge
PRINT "Contains 'Age' before remove: "; hasAge

BUNDLE.REMOVE b1, "Age"
BUNDLE.CONTAIN b1, "Age", hasAge
PRINT "Contains 'Age' after remove:  "; hasAge
PRINT ""

bprint b1, "B1 with Age removed"

END
