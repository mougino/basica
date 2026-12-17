' INPUT.S / INPUT.N / INPUT.I / INPUT.P Demo
' Console Form Input using INPUT.* and CON.TAPPED

GLOBAL mline

FUNCTION center()             ' get horizontal center
  CON.SCREEN W, H             ' (depends on text size)
  RETURN CEIL(W / 2)
END FUNCTION

' ---------------------------------------------------------
SUB msg(s$)                   ' print a message on mline
  CON.FONT.SIZE 22
  CON.LINE.CLEAR mline             ' clear old msg
  PRINT.AT mline, center() - LEN(s$) / 2; s$
  CON.FONT.SIZE 20
END SUB

' ---------------------------------------------------------
' Setup screen & styles
MENU.SET ""                   ' hides menu
CON.TITLE "INPUT.STR/NUM/INT/PASS Demo", "white", "blue", "sans", 2
CON.SHOW.LINES 0
CON.FONT.SIZE 20
cen = center()
CLS
CON.COLORS "black", "vanilla", "vanilla"
blank$ = "                    "
mline = 8                     ' msg line

' ---------------------------------------------------------
' Load data count
last = 0
DO
  INCR last
  READ.NEXT find$
  READ.NEXT dat
  READ.NEXT dat$
  READ.NEXT dat$
UNTIL find$ = "END"
DECR last

' Allocate storage
DIM lab$[last], typ$[last], col[last]
DIM siz[last], val$[last]

READ.DATA _
  "Name", 15, "John", "S", _
  "Location", 15, "London", "S", _
  "Height (m)", 5, "1.75", "N", _
  "User Key", 6, "137631", "I", _
  "Password", 10, "secret", "P", _
  "END", 0, "", ""

' ---------------------------------------------------------
' Print labels & collect input columns
xoff = 1 : yoff = 1
READ.FROM 1
FOR i = 1 TO last
  READ.NEXT lab$[i]
  READ.NEXT siz[i]
  READ.NEXT val$[i]
  READ.NEXT typ$[i]
  col[i] = LEN(lab$[i]) + 2 + xoff
NEXT i
GOSUB pFields                 ' print fields

' ---------------------------------------------------------
msg "Tap a field to edit"
CON.COLORS "white", "peagreen", "vanilla"
GOSUB pExit                   ' print exit button

quit = 0
DO
  SLEEP 50
UNTIL quit

END

' =========================================================
pExit:                        ' print Exit
  PRINT.AT 1, center() * 2 - 6; " Exit "
  CON.COLORS "black", "vanilla", "vanilla"
RETURN

' ---------------------------------------------------------
pField:                       ' print field i
  PRINT.AT yoff + i, xoff + 1; lab$[i]; " "  ' label
  CON.COLORS fg$, bg$, "vanilla"
  v$ = val$[i]
  IF lab$[i] = "Password" THEN v$ = "*****"
  IF LEN(v$) < siz[i] THEN v$ += MID$(blank$, 1, siz[i] - LEN(v$))
  PRINT.AT yoff + i, col[i]; v$              ' input box
  CON.COLORS "black", "vanilla", "vanilla"   ' restore normal color
RETURN

' ---------------------------------------------------------
pFields:                      ' print all fields
  fg$ = "blue" : bg$ = "white"
  FOR i = 1 TO last
    GOSUB pField
  NEXT i
RETURN

' ---------------------------------------------------------
dimField:                     ' dim a field
  fg$ = "vanilla" : bg$ = "grey"
  i = edit
  GOSUB pField
RETURN

' ---------------------------------------------------------
detect:                       ' detect if field tapped
  edit = 0
  IF row <= yoff OR row > yoff + last THEN RETURN
  i = row - yoff
  IF col < col[i] OR col >= col[i] + siz[i] THEN RETURN
  edit = i                    ' field was tapped at this index
RETURN

' ---------------------------------------------------------
editField:                    ' get input for edit index
  s$ = val$[edit]             ' get old value
  prompt$ = "Enter your " + lab$[edit]
  IF typ$[edit] = "S" THEN    ' string
    INPUT.STR prompt$, s$, s$, BK
  ELSEIF typ$[edit] = "N" THEN ' number
    numVal = VAL(s$)
    INPUT.NUM prompt$, numVal, numVal, BK
    s$ = STR$(numVal)
  ELSEIF typ$[edit] = "I" THEN ' integer
    intVal = VAL(s$)
    INPUT.INT prompt$, intVal, intVal, BK
    s$ = STR$(intVal)
  ELSE                        ' password
    s$ = ""
    INPUT.PASS prompt$, s$, , BK
  END IF


  IF BK THEN
    msg "update cancelled"
  ELSEIF LEN(s$) > siz[edit] THEN
    msg "size too long! "
  ELSE
    val$[edit] = s$           ' save result
    msg "field updated "
  END IF

  GOSUB pFields
  SLEEP 1000
  msg ""
RETURN

' ---------------------------------------------------------
ON.CONSOLETOUCH:
  CON.TAPPED row, col, wrd$, isLong
  GOSUB detect
  IF edit THEN
    GOSUB dimField
    GOSUB editField
  ELSEIF wrd$ = "Exit" THEN
    CON.COLORS "vanilla", "grey", "vanilla"  ' dim exit
    GOSUB pExit
    GOTO done
  END IF
CONSOLETOUCH.RESUME

' ---------------------------------------------------------
ON.BACKKEY:
  DIALOG.MESSAGE "", "Quit Now ?", r, "Yes", "No"
  IF r = 1 THEN END
BACKKEY.RESUME

' ---------------------------------------------------------
done:
  CON.SPACING 0
  msg "_Record Dump_"
  FOR i = 1 TO last : PRINT lab$[i] : NEXT i
  FOR i = 1 TO last : PRINT.AT -last + i - 1, center(); val$[i] : NEXT i
END
