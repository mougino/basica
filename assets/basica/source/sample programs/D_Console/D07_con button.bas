' Buttons Demo
' Demonstrates clickable console buttons using CON.TAPPED and ON.CONSOLETOUCH.

GLOBAL mline

FUNCTION center()
  CON.SCREEN scrW, scrH       ' for current text size
  RETURN CEIL(scrW / 2)       ' screen center
END FUNCTION

' ---------------------------------------------------------
SUB msg(s$)
  CON.FONT.SIZE 24
  CON.LINE.CLEAR mline             ' clear old msg
  PRINT.AT mline, center() - LEN(s$) / 2; s$
  CON.FONT.SIZE 20
END SUB

' ---------------------------------------------------------
MENU.SET ""                   ' hides menu
CON.TITLE "Button Demo", "white", "blue", "sans", 2
CON.SHOW.LINES 0
CON.FONT.SIZE 20
cen20 = center()
CLS

' Print blank lines with default styling
CON.COLORS "black", "vanilla", "vanilla"
FOR k = 1 TO 9 : PRINT : NEXT k
CON.LINE.COUNT mline

' ---------------------------------------------------------
' Load & print buttons
DIM button$[11]
CON.COLORS "white", "blue", "vanilla"     ' button style
FOR i = 1 TO 8
  button$[i] = " Button" + STR$(i) + " "
  GOSUB stamp
NEXT i

CON.COLORS "black", "peagreen", "vanilla" ' exit button style
button$[9]  = ""
button$[10] = ""
button$[11] = " Exit "
i = 11
GOSUB stamp

CON.COLORS "black", "vanilla", "vanilla"  ' normal style

msg "Tap a button"
quit = 0
DO
  SLEEP 50
UNTIL quit

END

' =========================================================
stamp:                        ' print button i
  row = 2 + FLOOR((i + 1) / 2)
  IF MOD(i, 2) = 1 THEN col = cen20 - 9 ELSE col = cen20 + 2
  PRINT.AT row, col; button$[i]
RETURN

' ---------------------------------------------------------
flash:                        ' flash button i
  CON.COLORS "blue", "white", "vanilla"
  GOSUB stamp
  SLEEP 200
  IF i < 9 THEN
    CON.COLORS "white", "blue", "vanilla"
  ELSE
    CON.COLORS "black", "peagreen", "vanilla"
  END IF
  GOSUB stamp
  CON.COLORS "black", "vanilla", "vanilla"
RETURN

' ---------------------------------------------------------
ON.CONSOLETOUCH:
  CON.TAPPED row, col, wrd$, isLong
  IF LEFT$(wrd$, 6) = "Button" THEN
    i = VAL(RIGHT$(wrd$, 1))
    GOSUB flash
    msg "You pressed " + STR$(i)
  END IF
  IF wrd$ = "Exit" THEN
    i = 11
    GOSUB flash
    msg "End of Demo"
    quit = 1
  END IF
CONSOLETOUCH.RESUME
