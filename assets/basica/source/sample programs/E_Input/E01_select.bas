' Demonstrates the SELECT and DIALOG.SELECT commands

' Load an array with the names of the months
ARRAY.LOAD months$[], "January", "February", _
  "March", "April", "May", "June", "July", "August", _
  "September", "October", "November", "December"

DIALOG.MESSAGE , "Use SELECT or DIALOG.SELECT?", b, "DIALOG.SELECT", "SELECT"

' Set the popup message
msg$ = "Select the month of your birth."

' Show the list and wait for the user to make a selection
IF b = 2 THEN  ' user chose SELECT
  SELECT month, months$[], msg$
ELSE           ' user chose DIALOG.SELECT or dismissed
  DIALOG.SELECT month, months$[], msg$
END IF

' If the selection was zero, the user pressed the Back key
IF month = 0 THEN
  PRINT "You are unborn"
ELSE
  PRINT "You were born in ";
  PRINT months$[month]
END IF

END
