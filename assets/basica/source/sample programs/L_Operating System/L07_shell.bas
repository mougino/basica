' The program implements a
' terminal using INPUT and
' SYSTEM commands.
' (device does not have to be rooted)

CON.SET "SPACING 2"
CON.COLORS "black", "white"

PRINT "       Terminal Demo"
PRINT "'exit' to exit or BackKey"
PRINT "or [menu]-Stop"
PRINT " e.g cmd> pwd"

CON.COLORS "lightgrey", "blue", "blue"
CON.SHOW.LINES 0

' Open a shell
SYSTEM.OPEN

' Main loop
DO
  ' Get the command from the user
  INPUT "cmd> ", r$, "Enter Command", bkey

  ' If cmd is "exit" or BackKey pressed
  IF r$ = "exit" OR bkey THEN
    SYSTEM.CLOSE
    CON.COLORS "black", "white", "white"
    PRINT "Exited"
    IF bkey THEN PRINT "by BackKey"
    END
  ENDIF

  ' Write the command
  SYSTEM.WRITE r$ + " 2>&1" ' also capture errors

  ' Give system time to respond
  SLEEP 500
  SYSTEM.READ.READY ready

  ' Read responses if any
  WHILE ready
    SYSTEM.READ.LINE l$
    IF l$ <> "" THEN PRINT l$
    SYSTEM.READ.READY ready
  WEND
LOOP UNTIL 0

' Handle BackKey interrupt
ON.BACKKEY
  bkey = 1
BACKKEY.RESUME
