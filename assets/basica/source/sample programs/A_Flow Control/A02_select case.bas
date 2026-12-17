' This file contains executable examples of
' SELECT CASE, CASE, CASE IS, CASE ELSE, and END SELECT.
' Examine the code and run this program to compare
' expected vs. actual results.

' ---------------------------------------------------------
PRINT "=== Example 1: Numeric Values & Comma Lists ==="
PRINT "Expected: One, Two-or-Three, Two-or-Three, Other(99)"
PRINT "Actual  : ";

FOR n = 1 TO 4
  v = n
  IF n = 4 THEN v = 99
  SELECT CASE v
    CASE 1
      PRINT "One, ";
    CASE 2, 3
      PRINT "Two-or-Three, ";
    CASE ELSE
      PRINT "Other("; v; ")"
  END SELECT
NEXT n

' ---------------------------------------------------------
PRINT ""
PRINT "=== Example 2: Relational Comparisons (CASE <, >, CASE IS) ==="
PRINT "Expected: Negative | Zero | Small(1..9) | Big(>=10)"
PRINT "Actual  : ";

FOR i = 1 TO 4
  IF i = 1 THEN score = -5
  IF i = 2 THEN score = 0
  IF i = 3 THEN score = 7
  IF i = 4 THEN score = 25

  SELECT CASE score
    CASE < 0
      PRINT "Negative | ";
    CASE 0
      PRINT "Zero | ";
    CASE IS < 10
      PRINT "Small(1..9) | ";
    CASE ELSE
      PRINT "Big(>=10)"
  END SELECT
NEXT i

' ---------------------------------------------------------
PRINT ""
PRINT "=== Example 3: String Matching & Non-Fallthrough ==="
PRINT "Expected: Fruit | Citrus | Unknown"
PRINT "Actual  : ";

FOR i = 1 TO 3
  IF i = 1 THEN item$ = "apple"
  IF i = 2 THEN item$ = "lemon"
  IF i = 3 THEN item$ = "carrot"

  SELECT CASE item$
    CASE "apple", "pear", "banana"
      PRINT "Fruit | ";
    CASE "lemon", "orange"
      PRINT "Citrus | ";
    CASE ELSE
      PRINT "Unknown"
  END SELECT
NEXT i

' ---------------------------------------------------------
PRINT ""
PRINT "=== Example 4: Nested SELECT CASE ==="
PRINT "Expected: Admin-ReadWrite"
PRINT "Actual  : ";

role$ = "admin"
accessLevel = 2

SELECT CASE role$
  CASE "guest"
    PRINT "Guest-ReadOnly"
  CASE "admin"
    SELECT CASE accessLevel
      CASE 1
        PRINT "Admin-ReadOnly"
      CASE 2
        PRINT "Admin-ReadWrite"
      CASE ELSE
        PRINT "Admin-Other"
    END SELECT
  CASE ELSE
    PRINT "NoAccess"
END SELECT

END
