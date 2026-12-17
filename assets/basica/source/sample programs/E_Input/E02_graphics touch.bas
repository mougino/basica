' Demonstrates GR.TOUCH, GR.TOUCH2, GR.BITMAP, and ON.KEYPRESS
' in the context of an interactive graphics application.

PRINT "Touch the screen. A small star will appear."
PRINT "Pressing Volume UP makes the next star bigger."
PRINT "Pressing Volume DOWN makes the next star smaller."
PRINT "A Two-Finger touch will toggle between a Star"
PRINT "or a Galaxy."
PRINT
PRINT "When done, press the BACK key to close the graphics screen."
PRINT "Press the BACK key again to exit the text console."
PRINT
PRINT "When ready, tap the screen."

' Wait for the screen to be tapped
Tapped = 0
DO
  SLEEP 50
UNTIL Tapped
GOTO Start

ON.CONSOLETOUCH:
  Tapped = 1
  CLS
  PRINT "Press the BACK key again to exit the text console."
CONSOLETOUCH.RESUME

Start:
VOLKEYS.OFF                 ' disable passing volume key events to Android
star = 1                    ' 1 = star, 0 = galaxy
r = 1                       ' set the start radius to 1

' Open the Graphics Screen (A, R, G, B, barOFF, portrait)
GR.OPEN 255, 0, 0, 0, 0, 1
SLEEP 1000
GR.SCREEN sw, sh

' Load the bitmap object
GR.BITMAP.LOAD BM_ptr, "galaxy.png"

' Set the color and draw status text
GR.COLOR 255, 255, 255, 255, 1
th = sh / 30
GR.TEXT.SIZE th
msg$ = "Star"
GR.TEXT.DRAW otext, msg$, 10, th * 1.3
GR.TEXT.DRAW otext2, "size: " + STR$(r), sw / 2, th * 1.3
GR.RENDER

' Main loop testing for single and two-finger touches
' Volume key presses are handled by ON.KEYPRESS
DO
  GR.TOUCH flag, x, y       ' test for single touch
  IF flag THEN
    SLEEP 30                ' wait a bit for 2nd finger
    GR.TOUCH2 flag, x2, y2  ' test for two-finger touch
    IF flag THEN
      star = NOT star
      IF star THEN
        msg$ = "Star"
        GR.SHOW otext2
      ELSE
        msg$ = "Galaxy"
        GR.HIDE otext2
      END IF
      GR.MODIFY otext, "text", msg$
      GR.RENDER
    ELSE                    ' single-finger touch
      IF star THEN
        GR.CIRCLE n, x, y, r
      ELSE
        IF BM_ptr THEN GR.BITMAP.DRAW n, BM_ptr, x, y
      END IF
      GR.RENDER
      flag = 1
    END IF
  END IF

  IF flag THEN
    DO
      SLEEP 20
      GR.TOUCH flag, x, y   ' wait until fingers are lifted
    UNTIL NOT flag
  END IF

  SLEEP 20
UNTIL 0

END

ON.KEYPRESS:
  INKEY$ key$
  IF key$ = "key 24" THEN INCR r
  IF key$ = "key 25" THEN DECR r
  IF r < 1 THEN r = 1
  GR.MODIFY otext2, "text", "size: " + STR$(r)
  GR.RENDER
KEY.RESUME
