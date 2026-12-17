' Polygons Demo
' Demonstrates the GR.POLY command by drawing several polygons
' with different numbers of sides, fills, and offsets.

' Set up the graphics screen (A, R, G, B, barOFF, landscape)
GR.OPEN 255, 255, 255, 255, 0, 0
SLEEP 1000
GR.SET.STROKE 4

' Scale from 800 x 480 virtual resolution to fit the device screen
GR.SCREEN w, h
dw = 800
dh = 480
sw = w / dw
sh = h / dh
GR.SCALE sw, sh

' ---------------------------------------------------------
' 1. Filled triangle, plus an unfilled copy offset by +200 X
ARRAY.LOAD a[], _
  60, 20, _
  180, 70, _
  30, 180

LIST.CREATE N, List1
LIST.ADD.ARRAY List1, a[]

GR.COLOR 255, 255, 0, 0, 1
GR.POLY pt, List1
GR.COLOR 255, 255, 0, 0, 0
GR.POLY pt, List1, 200, 0

' ---------------------------------------------------------
' 2. Four-sided parallelogram, plus an unfilled copy offset by +110 Y
ARRAY.LOAD b[], _
  500, 20, _
  700, 20, _
  550, 100, _
  350, 100

LIST.CREATE N, List2
LIST.ADD.ARRAY List2, b[]

GR.COLOR 255, 255, 0, 0, 1
GR.POLY pt, List2
GR.COLOR 255, 255, 0, 0, 0
GR.POLY pt, List2, 0, 110

' ---------------------------------------------------------
' 3. Self-intersecting polygon
ARRAY.LOAD c[], _
  50, 300, _
  250, 300, _
  80, 400, _
  220, 400

LIST.CREATE N, List3
LIST.ADD.ARRAY List3, c[]

GR.COLOR 255, 255, 0, 255, 1
GR.POLY pt, List3

' ---------------------------------------------------------
' 4. Irregular six-sided unfilled polygon
ARRAY.LOAD d[], _
  550, 260, _
  650, 260, _
  750, 320, _
  650, 420, _
  550, 420, _
  450, 320

LIST.CREATE N, List4
LIST.ADD.ARRAY List4, d[]

GR.COLOR 255, 0, 0, 255, 0
GR.POLY pt, List4

GR.RENDER

' Stay running to keep the graphics screen visible
DO
  SLEEP 50
UNTIL 0

ON.BACKKEY:
  END
BACKKEY.RESUME
