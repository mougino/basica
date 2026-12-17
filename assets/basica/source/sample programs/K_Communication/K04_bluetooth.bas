' Bluetooth Chat Demo
' Demonstrates BT.OPEN, BT.CONNECT, BT.STATUS, BT.READ.READY,
' BT.READ.BYTES, BT.WRITE, BT.DISCONNECT, and BT.CLOSE.
'
' IMPORTANT:
' 1. Before running this program, enable Bluetooth in Android Settings
'    and pair the two devices.
' 2. Connection can be initiated by either device—but not both:
'    select "Connect to other device" on ONE device, and "Just listen"
'    on the other. Once connected, both devices can send and receive text.

BT.OPEN

ARRAY.LOAD type$[], "Connect to other device", "Just listen", "Quit"
title$ = "Select Initial Mode"

ARRAY.LOAD menu$[], "Send", "Disconnect", "Quit"
quitFlag = 0

' ---------------------------------------------------------
new_connection:
PRINT "New connection"
xdomenu = 0

SELECT type, type$[], title$

IF (type = 0) OR (type = 3) OR quitFlag THEN GOTO Quit
IF type = 2 THEN GOTO listen_loop

' Connect to a paired device via system chooser
BT.CONNECT rc, 1
IF rc < 1 THEN
  IF rc < 0 THEN t$ = "Cancelled"
  IF rc = 0 THEN t$ = "Error"
  DIALOG.MESSAGE t$, ERROR$(), again, "Try Again", "Quit"
  IF again = 1 THEN GOTO new_connection
  GOTO Quit
END IF

PRINT "Waiting for connection..."
DO
  SLEEP 100
  BT.STATUS s
UNTIL (s = 3) OR quitFlag
IF quitFlag THEN GOTO Quit

last = 0
BT.DEVICE.NAME n$
PRINT "Connected to "; n$

' ---------------------------------------------------------
' Listening Loop - wait for incoming messages or screen tap
listen_loop:
DO
  IF quitFlag THEN GOTO Quit
  IF xdomenu THEN EXIT DO        ' user tapped screen for menu

  IF (s = 1) AND (s <> last) THEN
    PRINT "Listening..."
  ELSEIF (s = 2) AND (s <> last) THEN
    PRINT "Connecting..."
  ELSEIF (s = 3) AND (s <> last) THEN
    BT.DEVICE.NAME device$
    CLS
    PRINT "Connected to "; device$
    PRINT "Tap any text line to send, disconnect, or quit."
  ELSEIF s = -1 THEN
    PRINT "No Bluetooth"
    GOTO Quit
  END IF
  last = s

  BT.READ.READY rr
  IF rr THEN GOSUB readMsg
  SLEEP 500
  BT.STATUS s
UNTIL 0

' ---------------------------------------------------------
' Action Menu (Send, Disconnect, Quit, or Resume listening)
xdomenu = 0
SELECT menu, menu$[], "Do what?"
IF (menu = 3) OR quitFlag THEN GOTO Quit
IF menu = 1 THEN
  GOSUB xdoSend
  menu = 0
END IF
IF menu = 0 THEN GOTO listen_loop

BT.DISCONNECT
GOTO new_connection

' ---------------------------------------------------------
' Read all queued incoming bytes
readMsg:
  DO
    BT.READ.READY rr
    IF NOT rr THEN EXIT DO
    BT.READ.BYTES rmsg$
    PRINT device$; ": "; rmsg$
  LOOP
RETURN

' ---------------------------------------------------------
' Prompt for text and send over Bluetooth
xdoSend:
  INPUT.LINE "Text to send", wmsg$
  BT.WRITE wmsg$;
  PRINT "Me: "; wmsg$
RETURN

' ---------------------------------------------------------
Quit:
  BT.CLOSE
  PRINT "Quit > Thanks for playing"
END

' ---------------------------------------------------------
ON.CONSOLETOUCH:
  xdomenu = 1
CONSOLETOUCH.RESUME

ON.BACKKEY:
  quitFlag = 1
BACKKEY.RESUME

ON.ERROR:
  PRINT ERROR$()
END
