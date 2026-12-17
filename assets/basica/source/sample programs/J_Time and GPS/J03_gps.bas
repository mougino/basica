' GPS & Satellite Status Demo
' Demonstrates GPS.OPEN, GPS.LOCATION, GPS.STATUS, GPS.CLOSE,
' and inspecting the satellite bundle list.

PRINT "GPS test"

SUB seeSat(b)
  BUNDLE.GET b, "infix", i
  BUNDLE.GET b, "prn", p
  BUNDLE.GET b, "elevation", e
  BUNDLE.GET b, "azimuth", a
  BUNDLE.GET b, "snr", s
  IF i THEN i$ = "*" ELSE i$ = " "
  p$ = USING$("", "%3d", INT(p))
  e$ = USING$("", "%5.1f", e)
  a$ = USING$("", "%5.1f", a)
  s$ = USING$("", "%.2f", s)
  PRINT i$ + "|" + p$ + "|" + e$ + "|" + a$ + "|" + s$
END SUB

MaxPoll = 10
stopPoll = 0

GPS.OPEN OK, 0, 0, 0, 0       ' status, time, dist, useNET, useLAST
SLEEP 1000

IF NOT OK THEN
  PRINT "Could not open GPS"
  GOTO Quit
END IF

FOR poll = 1 TO MaxPoll
  IF stopPoll THEN EXIT FOR
  GOSUB Scan
  CLS
  GOSUB Output
  PRINT "Poll "; poll; "/"; MaxPoll; " > ";
  FOR d = 5 TO 1 STEP -1
    IF stopPoll THEN EXIT FOR
    PRINT d;
    SLEEP 1000
  NEXT d
  PRINT ""
NEXT poll

GOTO Finish

' ---------------------------------------------------------
Scan:
  GPS.LOCATION gtime, gprov$, gcount, gacc, glat, _
               glong, galt, gbear, gspeed
  GPS.STATUS stat$, infix, inview, satlist
RETURN

' ---------------------------------------------------------
Output:
  PRINT "GPS test      status: "; stat$
  PRINT "inView: "; inview, "inFix: "; infix
  PRINT "Provider  : "; gprov$
  PRINT "Time      : ";
  IF gtime THEN PRINT USING$(, "%tT", INT(gtime)) ELSE PRINT ""
  PRINT "Latitude  : "; USING$("", "%g°", glat)
  PRINT "Longitude : "; USING$("", "%g°", glong)
  PRINT "Accuracy  : "; USING$("", "%.1f m", gacc)
  PRINT "Altitude  : "; USING$("", "%.1f m", galt)
  PRINT "Bearing   : "; USING$("", "%g°", gbear)
  PRINT "Speed     : "; USING$("", "%.1f m/s", gspeed)
  PRINT "Sats used : "; gcount
  LIST.LEN satlist, z
  PRINT "list size : "; z
  PRINT "(Back key to quit)"
RETURN

' ---------------------------------------------------------
Finish:
  PRINT ""
  IF satlist < 1 THEN
    PRINT "No Sat list"
    GOTO Quit
  END IF
  LIST.LEN satlist, z
  IF z < 1 THEN
    PRINT "Empty Sat list"
    GOTO Quit
  END IF

  ' Dump satellite list
  PRINT "    B u prn   elv  azi   snr"
  FOR i = 1 TO z
    LIST.GET satlist, i, b
    i$ = USING$("", "%2d", INT(i))
    b$ = USING$("", "%2d", INT(b))
    PRINT i$ + ":" + b$ + ":";
    seeSat b
  NEXT i
  PRINT "Done"

Quit:
  GPS.CLOSE
END

' ---------------------------------------------------------
ON.BACKKEY:
  stopPoll = 1
BACKKEY.RESUME
