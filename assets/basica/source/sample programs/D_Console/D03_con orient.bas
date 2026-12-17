' Adapt to console orientation
' Demonstrates CON.ORIENTATION, ON.ORIENT, CON.BACKIMG, and PRINT.IMG.

' Hide title/status bars and set black window background
CON.HIDE_TITLE 1
CON.HIDE_STATUSBAR 1
CON.COLORS "yellow", "#00000000", "black"

' Set auto-rotate (-1 = sensor/auto)
CON.ORIENTATION -1

GOSUB doInit
oriChanged = 0

DO
  IF oriChanged THEN
    GOSUB doUpdate
    oriChanged = 0
  END IF
  SLEEP 100
UNTIL 0

END

' ---------------------------------------------------------
doInit:
  ' Set up console styling and initial screen dimensions
  CON.SCREEN w, h
  CON.FONT.SIZE 20
  CON.COLORS "yellow", "#00000000", "black"
  CON.SHOW.LINES 0
  CON.SET "wrap off"

  f$ = "sky.jpg"
  fit = 0

  PRINT.IMG 1, 1, "tag", "cartman.png", -2, 3
  CON.BACKIMG f$, fit
  PRINT.AT 1, 0; " Cartman says"
  PRINT "        Rotate the phone"
  CON.COLORS "blue", "#00000000", "black"
  GOSUB doUpdate
RETURN

' ---------------------------------------------------------
doUpdate:
  ' Reload wallpaper
  CON.BACKIMG f$, fit

  ' Clear lines 3 and 4
  CLR 3 : CLR 4

  ' Query current orientation ("Portrait" or "Landscape")
  orient$ = DEVICE$("orient_simple")

  ' Print orientation centered on line 3
  CON.COLORS "blue", "white.150", "black"
  col = MAX(1, INT(w / 2 - LEN(orient$) / 2))
  PRINT.AT 3, col; " "; orient$; " "

  ' Restore transparent text background and print quit hint
  CON.COLORS "blue", "#00000000", "black"
  PRINT.AT 4, MAX(1, w - 15); "BackKey to quit"
RETURN

' ---------------------------------------------------------
ON.ORIENT:
  CON.SCREEN w, h
  oriChanged = 1
ORIENT.RESUME

ON.BACKKEY:
  END
BACKKEY.RESUME
