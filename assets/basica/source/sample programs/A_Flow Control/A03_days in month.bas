' This program demonstrates SELECT CASE
' with an interactive month-days calculator.

PRINT "How many days in a given month?"
PRINT ""
INPUT "Enter Month Name: ", aname$
name$ = LCASE$(TRIM$(aname$))
num_days = 0

SELECT CASE name$
  CASE "january", "march", "may", "july", "august", "october", "december"
    num_days = 31

  CASE "april", "june", "september", "november"
    num_days = 30

  CASE "february"
    TIME Year$, Month$, Day$, Hour$, Minute$, Second$
    year = VAL(Year$)

    IF ((MOD(year, 4) = 0) AND (MOD(year, 100) <> 0)) OR (MOD(year, 400) = 0) THEN
      num_days = 29
    ELSE
      num_days = 28
    END IF

  CASE ELSE
    PRINT "Invalid month"
END SELECT

IF num_days <> 0 THEN
  PRINT "The number of days in "; aname$; " is: "; num_days
END IF

END
