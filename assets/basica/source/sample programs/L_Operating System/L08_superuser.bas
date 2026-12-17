' The program implements a
' Superuser terminal.
'
' Your device must be rooted
' to successfully run this
' program.

' Get Superuser permission
SU.OPEN

' Main loop
DO
  ' Get the command from the user
  INPUT "cmd: ", r$

  ' If cmd is "exit"
  IF r$ = "exit" THEN
    SU.CLOSE
    PRINT "Exited"
    END
  ENDIF

  ' Write the command
  SU.WRITE r$

  ' Give system time to respond
  SLEEP 500

  ' Check for a response
  SU.READ.READY ready

  ' If no input, do next command
  IF NOT ready THEN ITERATE DO

  ' Read responses
  DO
    SU.READ.LINE l$
    PRINT l$
    SU.READ.READY ready
  LOOP UNTIL NOT ready
LOOP UNTIL 0
