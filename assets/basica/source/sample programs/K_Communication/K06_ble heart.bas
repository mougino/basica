' Heart Rate Sensor (BLE) Demo
' Scans for a BLE Heart Rate service teaser (UUID 0x180D),
' connects, subscribes to notifications for 5 readings,
' and performs a one-shot GATT write and read test.
'
' Tip: To simulate a Heart Rate peripheral, run the nRF Connect app on
' another device, configure a GATT server with a Heart Rate service,
' and advertise Service UUID 180D.

' Heart Rate Official Registered GATT UUIDs
svdata$  = "0000180d-0000-1000-8000-00805f9b34fb"  ' Heart Rate Service
chnoti$  = "00002a37-0000-1000-8000-00805f9b34fb"  ' Heart Rate Measurement
chread$  = "00002a38-0000-1000-8000-00805f9b34fb"  ' Body Sensor Location
chwrite$ = "00002a39-0000-1000-8000-00805f9b34fb"  ' Heart Rate Control Point

CON.SCREEN scrW, scrH

' Check that Location service is enabled (required by Android for BLE scans)
DEVICE devInfo
BUNDLE.GET devInfo, "location", loc$
IF loc$ = "Off" THEN
  PRINT "Please turn on Location"
  END
END IF

BLE.OPEN
IF ERROR$() <> "" THEN GOTO doError

BLE.SCAN 1
tout = 20 : poll$ = "-\|/"
poll = 0 : last = 1
found = 0 : quitFlag = 0
PRINT "Scanning devices.."

DO
  IF quitFlag THEN GOTO doQuit
  BLE.DEVICES dl$[]
  ARRAY.LEN dl$[], dlen
  IF dlen > 0 THEN
    IF dl$[1] = "" THEN dlen = 0
  END IF

  p$ = MID$(poll$, 1 + MOD(poll, 4), 1)
  INCR poll
  PRINT.AT 1, scrW - 5; USING$(, "%3d", INT(dlen)); " "; p$

  FOR i = last TO dlen
    dev$ = dl$[i]
    IF dev$ = "" THEN ITERATE FOR
    BLE.RSSI dev$, rssi
    BLE.NAME dev$, name$
    BLE.TEASERS dev$, t$[]
    ARRAY.LEN t$[], tlen
    FOR j = 1 TO tlen
      IF t$[j] = svdata$ THEN
        PRINT "Found Heart Rate teaser"
        PRINT name$; CHR$(10); dev$; " rssi="; rssi
        found = 1
        EXIT FOR
      END IF
    NEXT j
    IF found THEN EXIT FOR
  NEXT i

  IF found THEN EXIT DO
  last = dlen + 1
  SLEEP 1000

  DECR tout
  IF tout < 0 THEN
    PRINT "Timed Out"
    PRINT "No Heart Rate teasers found."
    BLE.SCAN 0
    BLE.CLOSE
    END
  END IF
UNTIL 0

BLE.SCAN 0

' ---------------------------------------------------------
' Connect to device
tout = 20
st$ = "Disconnected"
DO
  IF quitFlag THEN GOTO doQuit
  IF st$ = "Disconnected" THEN
    BLE.CONNECT dev$
    IF ERROR$() <> "" THEN GOTO doError
  END IF

  DECR tout
  IF tout < 0 THEN
    PRINT "Stop. Timed out."
    BLE.CLOSE
    END
  END IF
  SLEEP 500

  BLE.STATUS st$
  IF st$ <> last$ THEN
    last$ = st$
    PRINT st$
  END IF
UNTIL st$ = "Connected"

' ---------------------------------------------------------
' Enable continuous notifications and poll 5 readings
BLE.NOTIFY chnoti$, 1
IF ERROR$() <> "" THEN GOTO doError
SLEEP 1000                    ' allow 1-2s for notifications to start
PRINT "Notify On"

FOR i = 1 TO 5
  IF quitFlag THEN EXIT FOR
  SLEEP 1000
  BLE.READ data$
  IF data$ <> "" THEN
    rate = ASCII(data$, 2)
    PRINT "  data="; rate
  ELSE
    PRINT "  <empty>"
  END IF
NEXT i

BLE.NOTIFY chnoti$, 0         ' stop notifications
PRINT "Notify Off"
IF quitFlag THEN GOTO doQuit

' ---------------------------------------------------------
' One-time write (reset energy expended counter)
PRINT "Write > energy counter reset"
byte = 1
BLE.WRITE chwrite$, CHR$(byte)
IF ERROR$() <> "" THEN GOTO doError

' ---------------------------------------------------------
' One-time read (body sensor location)
PRINT "Read Request > body sensor pos"
BLE.READ.REQUEST chread$
IF ERROR$() <> "" THEN GOTO doError

BLE.READ v$
PRINT "Read > ";
v = ASCII(v$)                 ' empty string returns 256
IF v = 256 THEN PRINT "(empty)" ELSE PRINT v
GOTO doQuit

' ---------------------------------------------------------
doError:
  PRINT "Error> "; ERROR$()

doQuit:
  BLE.NOTIFY chnoti$, 0
  BLE.CLOSE
END

' ---------------------------------------------------------
ON.BACKKEY:
  quitFlag = 1
BACKKEY.RESUME
