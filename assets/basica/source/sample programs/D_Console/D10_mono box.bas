' IBM Box Drawing Demo
' Demonstrates console loading of a monospaced fixed-width font
' covering CP437 and Unicode block U+2500-U+257F for box drawing.

FUNCTION drawFrame(l, t, w, h, s$)
  r = l + w - 1 : b = t + h - 1
  IF l >= r OR t >= b - 1 THEN RETURN -1

  FOR row = t TO b          ' clear area
    FOR col = l TO r
      PRINT.AT row, col; " "
    NEXT col
  NEXT row

  tl$ = MID$(s$, 1, 1) : tr$ = MID$(s$, 2, 1)
  bl$ = MID$(s$, 3, 1) : br$ = MID$(s$, 4, 1)
  ht$ = MID$(s$, 5, 1) : hb$ = MID$(s$, 6, 1)
  vl$ = MID$(s$, 7, 1) : vr$ = MID$(s$, 8, 1)

  PRINT.AT t, l; tl$        ' corners
  PRINT.AT t, r; tr$
  PRINT.AT b, l; bl$
  PRINT.AT b, r; br$

  FOR i = l + 1 TO r - 1    ' horizontals
    PRINT.AT t, i; ht$
    PRINT.AT b, i; hb$
  NEXT i

  FOR i = t + 1 TO b - 1    ' verticals
    PRINT.AT i, l; vl$
    PRINT.AT i, r; vr$
  NEXT i

  RETURN 0
END FUNCTION

' ---------------------------------------------------------
' Main Program
CON.TITLE "IBM Box Drawing", , , , 2
GOSUB init

x = 2 : y = 3 : w = 10 : h = 5

res = drawFrame(x, y, w, h, "┌┐└┘──││")
PRINT.AT y + 2, x + 2; "Single"

x += w + 2
res = drawFrame(x, y, w, h, "╔╗╚╝══║║")
PRINT.AT y + 2, x + 2; "Double"

x -= w + 2 : y += h + 1
res = drawFrame(x, y, w, h, "┏┓┗┛━━┃┃")
PRINT.AT y + 2, x + 2; "Heavy"

x += w + 2
res = drawFrame(x, y, w, h, "▄▄▀▀▄▀██")
PRINT.AT y + 2, x + 2; "Blocks"

x -= w + 2 : y += h + 1
res = drawFrame(x, y, w, h, "┌╖╘╝─═│║")
PRINT.AT y + 2, x + 2; "Shadow"

x += w + 2
res = drawFrame(x, y, w, h, "╔╕╙┘═─║│")
PRINT.AT y + 2, x + 2; "Reverse"

END

' ---------------------------------------------------------
init:
  CON.WRAP 0
  CON.SPACING 0
  CON.SHOW.LINES 0

  FONT.LOAD fptr, "boxblue.ttf"
  IF NOT fptr THEN GOTO LOAD_ERROR

  PRINT "Loaded Font: "; fptr
  CON.FONT.SET fptr
RETURN

' ---------------------------------------------------------
LOAD_ERROR:
  PRINT "Could not load font: boxblue.ttf"
END
