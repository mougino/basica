' Remote Camera Demo (Server & Viewer)
' Demonstrates capturing photos remotely over TCP/IP sockets
' using GR.CAMERA.AUTOSHOOT, SOCKET.SERVER.WRITE.FILE, and SOCKET.CLIENT.READ.FILE.
'
' - Run this program on two different Android devices.
' - See K03_tcp ip sockets.bas for details on LAN vs. WAN port forwarding.
' - The Viewer saves the received image to data/rimage.jpg and displays it.

CON.ORIENT 1

ARRAY.LOAD type$[], "Camera Server", "Camera Viewer"
DIALOG.SELECT type, type$[], "Select Remote Type"
IF type = 0 THEN
  PRINT "Thanks for playing"
  END
ELSEIF type = 2 THEN
  GOTO xdoViewer
END IF

' =========================================================
' Camera Server Demo

SOCKET.MYIP ip$[], n
IF n = 0 THEN GOTO Server_NoIP
IF n > 1 THEN
  DIALOG.SELECT rc, ip$[], "Select This Device LAN IP"
  IF rc = 0 THEN GOTO Server_NoIP
  ip$ = ip$[rc]
ELSE
  ip$ = ip$[1]
END IF

INPUT.NUM "Enter the port number", port, 1080

PRINT "LAN IP: "; ip$
GRABURL wanIp$, "http://icanhazip.com"
wanIp$ = TRIM$(wanIp$)
PRINT "WAN IP: "; wanIp$
PRINT "Port  : "; port
PRINT "(Tap Back key to stop)"

SOCKET.SERVER.CREATE port

newConnection:
PRINT ""
PRINT "Waiting for Viewer Client.."
SOCKET.SERVER.CONNECT 0
DO
  SOCKET.SERVER.STATUS st
  IF st <> 3 THEN SLEEP 20
UNTIL st = 3

SOCKET.SERVER.CLIENT.IP clientIp$
PRINT "Connected to "; clientIp$
PRINT "Waiting for command.."

' Wait for client command or time out after 30 seconds
maxclock = CLOCK() + 30000
breakout = 0
DO
  SOCKET.SERVER.READ.READY flag
  IF CLOCK() > maxclock THEN
    breakout = 1
    PRINT "Read time out"
    EXIT DO
  END IF
  IF NOT flag THEN SLEEP 20
UNTIL flag

IF breakout THEN GOTO New_Server

SOCKET.SERVER.READ.LINE msg$
PRINT "Viewer command = "; msg$

' Open Graphics in landscape for camera capture
GR.OPEN 255, 0, 0, 0, 0, 0

SELECT CASE msg$
  CASE "0"                    ' 0 = Quit
    PRINT "Viewer says to shutdown"
    GOTO QUIT

  CASE "1"                    ' Automatic mode with auto flash
    GR.CAMERA.AUTOSHOOT bm_ptr, 0

  CASE "2"                    ' Automatic mode without flash
    GR.CAMERA.AUTOSHOOT bm_ptr, 2

  CASE "3"                    ' Automatic mode with flash
    GR.CAMERA.AUTOSHOOT bm_ptr, 1

  CASE "4"                    ' Re-Connect
    GR.CLOSE
    GOTO New_Server

  CASE ELSE
    PRINT "Server Error > Invalid msg: "; msg$
    GR.CLOSE
    GOTO QUIT
END SELECT

IF bm_ptr < 1 THEN
  PRINT "No bitmap captured"
ELSE
  GR.BITMAP.DELETE bm_ptr
END IF

GR.CLOSE

IF bm_ptr < 1 THEN GOTO ServerFailed

' Send captured image file (image.png or image.jpg) to the client
IF FILE.EXISTS("image.png") THEN
  imgFile$ = "image.png"
ELSEIF FILE.EXISTS("image.jpg") THEN
  imgFile$ = "image.jpg"
ELSE
  PRINT "Cannot find captured image"
  GOTO ServerFailed
END IF

OPEN imgFile$ FOR BINARY READ AS #fr
IF NOT fr THEN
  PRINT "Cannot open captured image"
  GOTO ServerFailed
END IF

PRINT "Sending image.."
SOCKET.SERVER.WRITE.FILE #fr
CLOSE #fr
PRINT "Image sent."

SOCKET.SERVER.DISCONNECT
PRINT "Disconnected from viewer"
GOTO newConnection

ServerFailed:
  DIALOG.MESSAGE , "Capture Failed", again, "Try Again", "Quit"
  IF again <> 1 THEN GOTO QUIT

New_Server:
  PRINT "Disconnecting Client"
  SOCKET.SERVER.DISCONNECT
  PRINT "Closing Server"
  SOCKET.SERVER.CLOSE
  PRINT "Creating new Server"
  SOCKET.SERVER.CREATE port
GOTO newConnection

' =========================================================
' Camera Viewer (Client) Demo

xdoViewer:
  ARRAY.LOAD method$[], "Quit", _
    "Capture with auto flash", "Capture without flash", "Capture with flash", _
    "Re-Connect", "Shut down remote camera"

  msg$ = "Connected. Select A Capture Mode"

  INPUT.LINE "Enter the connect-to IP", ip$
  INPUT.NUM "Enter the port number", port, 1080

viewerAgain:
  PRINT "Connecting to "; ip$
  SOCKET.CLIENT.CONNECT ip$, port
  SOCKET.CLIENT.STATUS rc
  IF rc = 3 THEN GOTO viewerSelect

viewerFailed:
  DIALOG.MESSAGE , "Connect Failed", again, "Try Again", "Quit"
  IF again = 1 THEN GOTO viewerAgain ELSE GOTO QUIT

viewerSelect:
  PRINT "Connected."
  SELECT mode, method$[], msg$

  SELECT CASE mode
    CASE 0, 1                 ' Back Key or Quit
      PRINT "Done taking pictures"
      GOTO QUIT

    CASE 2                    ' Capture with auto flash
      SOCKET.CLIENT.WRITE.LINE "1"

    CASE 3                    ' Automatic mode without flash
      SOCKET.CLIENT.WRITE.LINE "2"

    CASE 4                    ' Automatic mode with flash
      SOCKET.CLIENT.WRITE.LINE "3"

    CASE 5                    ' Re-Connect
      SOCKET.CLIENT.WRITE.LINE "4"
      SLEEP 1000              ' give server time to restart
      GOTO viewerAgain

    CASE 6                    ' Shut down remote camera
      SOCKET.CLIENT.WRITE.LINE "0"
      PRINT "Done taking pictures"
      GOTO QUIT
  END SELECT

  ' Wait for server to send image or time out after 20 seconds
  PRINT "Waiting for image..."
  maxclock = CLOCK() + 20000
  DO
    SOCKET.CLIENT.READ.READY flag
    IF CLOCK() > maxclock THEN
      PRINT "Read time out"
      GOTO viewerFailed
    END IF
    IF NOT flag THEN SLEEP 20
  UNTIL flag

  PRINT "Receiving image.."
  OPEN "rimage.jpg" FOR BINARY WRITE AS #fw
  SOCKET.CLIENT.READ.FILE #fw
  CLOSE #fw
  PRINT "Image received"

  SOCKET.CLIENT.CLOSE
  PRINT "Disconnected from server"

  ' Open Graphics and display received image
  GR.OPEN 255, 0, 0, 0, 0, 0
  GR.BITMAP.LOAD bm_ptr, "rimage.jpg"

  GR.BITMAP.SIZE bm_ptr, bw, bh
  ar = bw / bh
  IF bh > bw THEN
    GR.ORIENTATION 1
    SLEEP 1000
    GR.SCREEN sw, sh
    GR.BITMAP.SCALE scaled_bm, bm_ptr, sw, sw / ar
  ELSE
    GR.SCREEN sw, sh
    GR.BITMAP.SCALE scaled_bm, bm_ptr, sh * ar, sh
  END IF

  GR.BITMAP.DRAW obj_ptr, scaled_bm, 0, 0

  GR.TEXT.SIZE sw / 25
  GR.TEXT.ALIGN 1
  xleft = sw / 12
  xtop = sh - 2 * (sw / 25)
  GR.COLOR 255, 255, 255, 255, 1
  GR.TEXT.DRAW P, "Tap screen to take another picture.", xleft, xtop
  GR.RENDER

  ' Wait for tap and release
  flag = 0
  DO
    GR.TOUCH flag, xx, yy
    SLEEP 50
  UNTIL flag
  DO
    GR.TOUCH flag, xx, yy
    SLEEP 50
  UNTIL NOT flag

  GR.BITMAP.DELETE bm_ptr
  GR.BITMAP.DELETE scaled_bm
  GR.CLOSE

  GOTO viewerAgain

' ---------------------------------------------------------
Server_NoIP:
  PRINT "Could not get My IP"
END

' ---------------------------------------------------------
ON.BACKKEY:
  GOTO QUIT
BACKKEY.RESUME

QUIT:
  IF type <> 1 THEN
    PRINT "Shutting down Client"
    SOCKET.CLIENT.CLOSE
  ELSE
    PRINT "Shutting down Server"
    SOCKET.SERVER.DISCONNECT
    SOCKET.SERVER.CLOSE
  END IF
  PRINT "Done"
END
