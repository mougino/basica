' Phone & Device Info Demo
' Demonstrates DEVICE, PHONE.RCV.INIT, and PHONE.INFO
' to inspect device properties and cellular network information.

DEVICE s$
PRINT s$

DEVICE db
BUNDLE.CONTAIN db, "PhoneType", response
IF response THEN BUNDLE.GET db, "PhoneType", type$
IF (type$ = "") OR (type$ = "None") THEN
  DIALOG.MESSAGE "Warning", "Your device is not a phone." + CHR$(10) + "Do you wish to continue?", reply, "YES", "NO"
  IF reply <> 1 THEN END
END IF

DIALOG.MESSAGE , "Do you want to try to get signal strength data?", reply, "YES", "NO"
IF reply = 1 THEN
  PHONE.RCV.INIT
  SLEEP 1000                  ' allow time for signal strength listener
END IF

rpt = 0 : xit = 0

' ---------------------------------------------------------
' Main refresh loop
DO
  PHONE.INFO pib

  BUNDLE.KEYS pib, keyList
  LIST.LEN keyList, nKeys

  FOR i = 1 TO nKeys
    LIST.GET keyList, i, key$
    PRINT USING$(, "%-12s:  ", key$);
    BUNDLE.TYPE pib, key$, type$
    IF type$ = "N" THEN
      BUNDLE.GET pib, key$, n
      PRINT n
    ELSE
      BUNDLE.GET pib, key$, s$
      PRINT s$
    END IF
  NEXT i

  PRINT ""
  PRINT "Tap any line to refresh"
  PRINT "or press the Back key to quit"
  PRINT ""

  DO
    SLEEP 500
  UNTIL rpt OR xit

  IF xit THEN EXIT DO
  rpt = 0
LOOP

END

' ---------------------------------------------------------
ON.CONSOLETOUCH:
  rpt = 1
CONSOLETOUCH.RESUME

ON.BACKKEY:
  xit = 1
BACKKEY.RESUME
