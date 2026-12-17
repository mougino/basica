' TCP Socket Client Demo (NIST Daytime Protocol)
' Connects to a NIST time server on port 13 and reads the current UTC time.
'
' Note: Do not query NIST time servers more often than once every 4 seconds.
' Other time servers can be found at: http://nist.gov

SOCKET.CLIENT.CONNECT "time.nist.gov", 13, 0

' Wait for connection or time out after 10 seconds
maxclock = CLOCK() + 10000
die = 0
DO
  SOCKET.CLIENT.STATUS cs
  IF cs = 2 THEN              ' still trying to connect
    IF CLOCK() > maxclock THEN
      PRINT "Connect time out"
      die = 1
    ELSE
      PRINT "Connecting..."
      SLEEP 500
    END IF
  END IF
UNTIL (cs <> 2) OR die

IF cs <> 3 THEN
  PRINT "Could not connect"
  die = 1
END IF
IF die THEN
  SOCKET.CLIENT.CLOSE
  END
END IF

' Wait for first line or time out after 10 seconds
maxclock = CLOCK() + 10000
DO
  SOCKET.CLIENT.READ.READY ready
  IF CLOCK() > maxclock THEN
    PRINT "Read time out"
    die = 1
  ELSEIF NOT ready THEN
    SLEEP 20
  END IF
UNTIL ready OR die

IF die THEN
  SOCKET.CLIENT.CLOSE
  END
END IF

' Read and print the blank line and the UTC timestamp line
SOCKET.CLIENT.READ.LINE line$
PRINT line$

SOCKET.CLIENT.READ.LINE line$
PRINT line$

' Close client connection
SOCKET.CLIENT.CLOSE

END
