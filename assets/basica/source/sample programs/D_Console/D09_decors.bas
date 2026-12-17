' Decors demo.
' Demonstrates hiding the action bar and configuring
' status/navigation bar decors across Console, Graphics, and HTML.

' Hide console title bar and set lightgrey background
CON.HIDE_TITLE 1
CON.COLORS "black", "lightgrey", "lightgrey"
CON.STATUSBAR.DARK 1     ' dark status bar icons (API 23+)
CON.NAVBAR.DARK 1        ' dark nav bar icons (API 26+)
CON.FONT.SIZE 20
CON.FONT.TYPE "sans-serif"

PRINT "Console> tap BackKey to graphics"
FOR i = 1 TO 50 : PRINT i : NEXT i
CON.GOTO 1

bk = 0
DO
  SLEEP 100
UNTIL bk

' ---------------------------------------------------------
' Decors bitmask for Graphics & Web (dark text, no action bar)
sta = 1 : act = 0 : nav = 1
ndark = 1 : sdark = 1 : imm = 0

' Set bits (nav inverted: 4 = hide nav bar)
decors = sta * 1 + act * 2 + (NOT nav) * 4 _
       + sdark * 8 + ndark * 16 + imm * 32

winBG$ = "lightgrey"

' ---------------------------------------------------------
' Graphics screen with decors
GR.OPEN "white", decors, 1, winBG$
GR.SCREEN w, h, d
th = 20 * (d / 160)
GR.TITLE "Graphics Title", "red", "lightblue.100"
GR.TEXT.SIZE th
GR.COLOR "black"
GR.SET.STROKE 2
GR.TEXT.DRAW oT, " Graphics> tap BackKey to web", 0, th * 1.2
GR.LINE oL, 0, 0, w, h
GR.RENDER

bk = 0
DO
  SLEEP 100
UNTIL bk
GR.CLOSE

' ---------------------------------------------------------
' Web/HTML screen with decors
CLS
PRINT "Please Wait.."
HTML.OPEN decors, 1, winBG$
HTML.TITLE "HTML Title", "blue", "lightgreen.100"
s$ = "<big>Web> tap BackKey to End</big>"
FOR i = 1 TO 50
  s$ += "<br>" + STR$(i)
NEXT i
HTML.LOAD.STRING s$

DO
  HTML.GET.DATALINK data$
  SLEEP 50
UNTIL LEFT$(data$, 4) = "BAK:"
HTML.CLOSE

CLS
PRINT "Console> done."
END

' ---------------------------------------------------------
ON.BACKKEY:
  bk = 1
BACKKEY.RESUME
