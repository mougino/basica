' Notification Demo
' Demonstrates NOTIFY, NOTIFY.STATUS, and NOTIFY.CANCEL
' along with handling notification taps, dismissals, and Back key interrupts.

PRINT "Testing Notify"
PRINT "  Tap the notification"
PRINT "  to see if it succeeds,"
PRINT "  or press Back key to continue"
PRINT ""
PRINT "NOTIFY.STATUS gets last state:"
PRINT "0 = was not waiting"
PRINT "1 = continued (e.g. Back key)"
PRINT "2 = tapped notification"
PRINT "3 = dismissed notification"
PRINT "4 = cancelled (NOTIFY.CANCEL)"
PRINT ""

waitFlag = 1

PRINT "Waiting.."
NOTIFY "Title", "Sub-Title", "Alert String", waitFlag

PRINT "Back to program"
NOTIFY.STATUS last
PRINT "Last state = "; last

IF last = 1 THEN              ' notification continued
  GOSUB getTouch              ' wait for next action
  NOTIFY.STATUS last
  PRINT "Last state = "; last
END IF

END "End of program."

' ---------------------------------------------------------
getTouch:
  PRINT "Short tap a line to continue, or"
  PRINT "Long tap cancels notification"
  backKey = 0
  ctouched = 0
  DO
    SLEEP 100
  UNTIL ctouched OR backKey
RETURN

' ---------------------------------------------------------
ON.BACKKEY:
  PRINT "ON.BACKKEY"
  backKey = 1
BACKKEY.RESUME

ON.CONSOLETOUCH:
  CON.TAPPED line, col, wrd$, long
  IF long THEN
    NOTIFY.CANCEL
  ELSE
    ctouched = 1
  END IF
CONSOLETOUCH.RESUME
