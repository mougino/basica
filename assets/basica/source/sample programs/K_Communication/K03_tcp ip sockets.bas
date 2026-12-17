' TCP/IP Sockets Demo (Server & Client)
' Demonstrates SOCKET.SERVER.* and SOCKET.CLIENT.* commands
' between two Android devices over LAN or WAN.
'
' - Select "Server" on one device and "Client" on another.
' - On the same WiFi (LAN), connect using the Server's LAN IP.
' - Across the Internet (WAN), forward the chosen port on the
'   Server's router and connect using the Server's WAN IP.

DIALOG.MESSAGE , "Select TCP/IP socket type", type, "Server", "Client"

IF type = 0 THEN
  PRINT "Thanks for playing"
  END
ELSEIF type = 2 THEN
  GOTO doClient
END IF

' =========================================================
' Server Demo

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
PRINT ""
PRINT "(Tap Back key to stop)"

' Create the server on the specified port
SOCKET.SERVER.CREATE port

DO
  PRINT "Waiting for client connect..."
  SOCKET.SERVER.CONNECT 0
  DO
    SOCKET.SERVER.STATUS st
    IF st <> 3 THEN SLEEP 20
  UNTIL st = 3

  SOCKET.SERVER.CLIENT.IP clientIp$
  PRINT "Connected to "; clientIp$

  ' Wait for client message or time out after 10 seconds
  maxclock = CLOCK() + 10000
  DO
    SOCKET.SERVER.READ.READY flag
    IF CLOCK() > maxclock THEN
      PRINT "Read time out"
      SOCKET.SERVER.DISCONNECT
      SOCKET.SERVER.CLOSE
      END
    END IF
    IF NOT flag THEN SLEEP 20
  UNTIL flag

  ' Read and print the message from the client
  SOCKET.SERVER.READ.LINE line$
  PRINT line$

  ' Send response back to client
  SOCKET.SERVER.WRITE.LINE "Server to client message"
  SLEEP 1000                  ' allow time for client to receive message

  ' Disconnect this client and wait for the next one
  SOCKET.SERVER.DISCONNECT
  PRINT "Disconnected from client"
LOOP

' =========================================================
' Client Demo

doClient:
  INPUT.LINE "Enter the connect-to IP", ip$
  INPUT.N "Enter the port number", port, 1080

  PRINT "Connect to IP: "; ip$
  PRINT "Port: "; port
  PRINT ""
  PRINT "(Tap Back key to stop)"

  DO
    SOCKET.CLIENT.CONNECT ip$, port
    PRINT "Connected"

    ' Send message to the server
    SOCKET.CLIENT.WRITE.LINE "Client to server message"

    ' Wait for server response or time out after 10 seconds
    maxclock = CLOCK() + 10000
    DO
      SOCKET.CLIENT.READ.READY flag
      IF CLOCK() > maxclock THEN
        PRINT "Read time out"
        SOCKET.CLIENT.CLOSE
        END
      END IF
      IF NOT flag THEN SLEEP 20
    UNTIL flag

    ' Read and print server response
    SOCKET.CLIENT.READ.LINE line$
    PRINT line$

    ' Close client connection
    SOCKET.CLIENT.CLOSE
    PRINT "Disconnected from server"

    DIALOG.MESSAGE , "Connect again?", again, "YES", "NO"
  UNTIL again <> 1

END

' ---------------------------------------------------------
Server_NoIP:
  PRINT "Could not get Server IP"
END

' ---------------------------------------------------------
ON.BACKKEY:
  END
BACKKEY.RESUME
