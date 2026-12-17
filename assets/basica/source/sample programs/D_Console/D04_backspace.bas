' This file contains an executable example of
' a twiddle cursor using the BACKSPACE command.

PRINT "BACKSPACE Demo"
PRINT
PRINT "Processing,"
PRINT "Please wait.. "

ARRAY.LOAD twiddle$[], "-", "\", "|", "/"
busy = 1
i = 1

WHILE busy
  BACKSPACE
  PRINT twiddle$[i]
  INCR i
  IF i > 4 THEN i = 1

  GOSUB myJob
WEND

BACKSPACE  ' clear twiddle
PRINT "Job done."
END

myJob:
  SLEEP 1000  ' pretend to do something
  INCR busy
  IF busy > 10 THEN busy = 0
RETURN
