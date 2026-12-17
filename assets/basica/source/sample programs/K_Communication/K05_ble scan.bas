' Bluetooth Low Energy (BLE) Scanner Demo
' Scans for nearby BLE devices with live updates and pagination.
' Tap a device to connect and list its GATT services and characteristics.

CON.ORIENT 1
CON.FONT.SIZE 18
CON.WRAP 0
CON.FONT.TYPE "monospace"
CON.SCREEN scrW, scrH

cen = CEIL(scrW / 2)          ' screen horizontal center
nrows = 6 : last = nrows + 1 : offset = 0
poll$ = "-\|/"
quitFlag = 0

' Check that Location service is enabled (required by Android for BLE scans)
DEVICE devInfo
BUNDLE.GET devInfo, "location", loc$
IF loc$ = "Off" THEN
  PRINT "Please turn on Location"
  END
END IF

BLE.OPEN
IF ERROR$() <> "" THEN GOTO doError

PRINT "Scanning.."
PRINT.AT 1, scrW - 11; "found:"
BLE.SCAN 1                    ' start BLE scan

PRINT.AT last + 1, cen - 2; "Next"
PRINT.AT last + 2, cen - 2; "Prev"
PRINT.AT last + 3, cen - 2; "Quit"

' ---------------------------------------------------------
' Main scan & pagination loop
DO
  touched = 0 : poll = 0 : tout = 20
  DO
    SLEEP 100
    INCR t
    IF quitFlag THEN GOTO doQuit
    IF (t < 10) OR touched THEN ITERATE DO

    GOSUB scan                ' refresh list every 1000 ms

    DECR tout
    IF (tout < 0) AND (dlen = 0) THEN
      PRINT "Timed Out. No devices found."
      BLE.SCAN 0
      BLE.CLOSE
      END
    END IF

    p$ = MID$(poll$, 1 + MOD(poll, 4), 1)
    INCR poll
    t = 0
  UNTIL touched

  t = 10
  SELECT CASE line
    CASE last + 1             ' Next Page
      offset += nrows
      IF offset > dlen - 1 THEN offset = 0

    CASE last + 2             ' Prev Page
      offset -= nrows
      IF (offset < 0) AND (offset > nrows * -1) THEN offset = 0
      IF offset < 0 THEN offset = dlen + offset

    CASE last + 3             ' Quit
      PRINT.CLR 1
      PRINT.AT 1, 1; "Quit"
      BLE.SCAN 0
      BLE.CLOSE
      END

    CASE ELSE                 ' Device tapped
      i = offset + line - 1
      IF (i >= 1) AND (i <= dlen) THEN
        dev$ = dl$[i]
        IF dev$ <> "" THEN
          BLE.SCAN 0
          GOSUB connect
          GOSUB show
          ' CON.SAVE "dump.txt"
          BLE.CLOSE
          END
        END IF
      END IF
  END SELECT
LOOP

' ---------------------------------------------------------
scan:
  BLE.DEVICES dl$[]
  ARRAY.LEN dl$[], dlen
  IF dlen > 0 THEN
    IF dl$[1] = "" THEN dlen = 0
  END IF
  PRINT.AT 1, scrW - 5; USING$(, "%3d", INT(dlen)); " "; p$

  FOR row = 1 TO nrows
    i = offset + row
    IF i > dlen THEN d$ = "" ELSE d$ = dl$[i]
    IF d$ <> "" THEN
      BLE.RSSI d$, rssi
      BLE.NAME d$, n$
      r$ = USING$(, "%4d", INT(rssi))
      i$ = USING$(, "%-4d", INT(i))
    ELSE
      i$ = "" : r$ = "" : n$ = ""
    END IF
    PRINT.CLR row + 1
    PRINT.AT row + 1, 1; i$; n$; CHR$(10); "    "; d$; " "; r$
  NEXT row
RETURN

' ---------------------------------------------------------
connect:
  tout = 20
  st$ = "Disconnected"
  BLE.NAME dev$, n$
  PRINT n$; CHR$(10); dev$; " rssi="; rssi
  DO
    IF quitFlag THEN GOTO doQuit
    IF st$ = "Disconnected" THEN
      BLE.CONNECT dev$
      IF ERROR$() <> "" THEN GOTO doError
    END IF

    DECR tout
    IF tout < 0 THEN
      PRINT CHR$(10); "Stop. Timed out."
      BLE.CLOSE
      END
    END IF
    SLEEP 500

    BLE.STATUS st$
    IF st$ <> last$ THEN
      PRINT ""
      last$ = st$
      PRINT st$; " ";
    ELSE
      PRINT ".";
    END IF
  UNTIL st$ = "Connected"
  PRINT ""
RETURN

' ---------------------------------------------------------
show:
  CON.FONT.SIZE 16
  CON.FONT.TYPE "serif"
  BLE.SERVICES sv$[]
  ARRAY.LEN sv$[], svlen
  FOR i = 1 TO svlen
    PRINT "sv "; sv$[i];

    BLE.CHARACTERISTICS sv$[i], ch$[]
    ARRAY.LEN ch$[], chlen
    FOR j = 1 TO chlen
      PRINT CHR$(10); "  ch "; ch$[j];
    NEXT j
    PRINT ""
  NEXT i
  CON.FONT.SIZE 18
  CON.FONT.TYPE "monospace"
RETURN

' ---------------------------------------------------------
ON.CONSOLETOUCH:
  CON.TAPPED line, col, wrd$, isLong
  CON.LINE.TEXT line, lin$
  IF line > 1 THEN
    ' Blink tapped line
    CON.COLORS "white", "black", "white"
    PRINT.CLR line
    PRINT.AT line, 1; lin$
    SLEEP 130
    CON.COLORS "black", "white", "white"
    PRINT.CLR line
    PRINT.AT line, 1; lin$
    touched = 1
  END IF
CONSOLETOUCH.RESUME

' ---------------------------------------------------------
doError:
  PRINT "Error> "; ERROR$()
doQuit:
  BLE.CLOSE
END

ON.BACKKEY:
  quitFlag = 1
BACKKEY.RESUME
