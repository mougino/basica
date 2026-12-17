' Display List Z-Order Demo
' Demonstrates GR.NEWDL to reorder the display list (Z-order)
' alongside ARRAY.REVERSE, ARRAY.SHUFFLE, and ARRAY.SORT.

GR.OPEN 255, 255, 255, 255, 0, 0   ' alpha, R, G, B, statusbar, landscape
SLEEP 1000
GR.SCREEN width, height
count = 8
delay = 1000

s = (width / count) / 4
center = height / 2
top = center - 5 * s

GR.COLOR 255, 0, 0, 0, 2
GR.TEXT.SIZE s * 2
GR.TEXT.DRAW otext, "Hello", 3 * s, height - 2 * s

DIM objs[count + 1]
objs[count + 1] = otext

' Draw 'count' rectangles (4*s high, 4*s wide, overlapping by 1*s)
' each with a random color
left = 3 * s

FOR i = 1 TO count
  rr = RND() * 255
  gg = RND() * 255
  bb = RND() * 255
  GR.COLOR 240, rr, gg, bb, 1
  GR.RECT objs[i], left, top, left + 4 * s, top + 4 * s
  left = left + 3 * s
  top = top + s
NEXT i

' ---------------------------------------------------------
' Display loop
DO
  ' Draw in original Z-order
  GR.MODIFY otext, "text", "Original"
  GR.RENDER
  SLEEP delay

  ' Draw in reverse Z-order
  ARRAY.REVERSE objs[]
  GR.NEWDL objs[]
  GR.MODIFY otext, "text", "Reversed"
  GR.RENDER
  SLEEP delay

  ' Do four cycles with random shuffling
  FOR j = 1 TO 4
    ARRAY.SHUFFLE objs[]
    GR.NEWDL objs[]
    GR.MODIFY otext, "text", "Shuffle " + STR$(j)
    GR.RENDER
    SLEEP delay
  NEXT j

  ' Restore original order
  ARRAY.SORT objs[]
  GR.NEWDL objs[]
UNTIL 0

END

' ---------------------------------------------------------
ON.BACKKEY:
  END
BACKKEY.RESUME
