' TIME & TIMEZONE.GET Demo
' Demonstrates retrieving date, time, weekday, Daylight Saving Time,
' and local time zone information.
'
' TIME Year$, Month$, Day$, Hour$, Minute$, Second$, WeekDay, isDST
'   Year$    : 4-digit year
'   Month$   : 2-digit month (01 to 12)
'   Day$     : 2-digit day of the month (01 to 31)
'   Hour$    : 2-digit hour (00 to 23)
'   Minute$  : 2-digit minute (00 to 59)
'   Second$  : 2-digit second (00 to 59)
'   WeekDay  : Day of the week (1 = Sunday .. 7 = Saturday)
'   isDST    : 1 if in Daylight Saving Time, 0 otherwise

ARRAY.LOAD m$[], "January", "February", "March", "April", _
                 "May", "June", "July", "August", _
                 "September", "October", "November", "December"

ARRAY.LOAD d$[], "Sunday", "Monday", "Tuesday", _
                 "Wednesday", "Thursday", "Friday", "Saturday"

TIME Year$, Month$, Day$, Hour$, Minute$, Second$, WeekDay, isDST
TIMEZONE.GET tz$

PRINT "Today is: "; d$[WeekDay]
PRINT m$[VAL(Month$)]; " "; Day$; ", "; Year$
PRINT ""

AMPM$ = " AM"
Hour = VAL(Hour$)
IF Hour = 0 THEN
  Hour = 12
ELSEIF Hour >= 12 THEN
  AMPM$ = " PM"
  IF Hour > 12 THEN Hour = Hour - 12
END IF

PRINT "The Time Is:"
PRINT FORMAT$("##", Hour); ":"; Minute$; AMPM$
IF isDST THEN
  PRINT "Daylight Saving";
ELSE
  PRINT "Standard Time";
END IF
PRINT " in "; tz$

END "Have a nice day!"
