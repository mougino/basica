' Towers of Hanoi Demo
' Solves the Tower of Hanoi puzzle recursively using SUBs,
' FUNCTIONs, and Graphics mode rendering.
'
' - All disks start on peg 1 and are moved to peg 3.
' - No larger disk may ever be placed on top of a smaller disk.

' ---------------------------------------------------------
' Calculate left X coordinate of a disk on a peg
FUNCTION dleft(disk, w, peg, margin)
  c = w / 4 - disk * margin
  q = c / 2
  p = peg * (w / 4)
  RETURN p - q
END FUNCTION

' Calculate right X coordinate of a disk on a peg
FUNCTION dright(disk, w, peg, margin)
  c = w / 4 - disk * margin
  q = c / 2
  p = peg * (w / 4)
  RETURN p + q
END FUNCTION

' Calculate top Y coordinate of a disk at a given level
FUNCTION dtop(level, height, space)
  b = height - (level * 2 * space)
  t = b - space
  RETURN t
END FUNCTION

' Calculate bottom Y coordinate of a disk at a given level
FUNCTION dbottom(level, height, space)
  b = level * 2 * space
  RETURN height - b
END FUNCTION

' ---------------------------------------------------------
' Draw the pegs and all disks
SUB draw_it(peg[], parms[])
  GR.CLS

  h = parms[1]
  w = parms[2]
  space = parms[3]
  margin = parms[4]

  ' Draw the three grey pegs
  GR.COLOR 255, 100, 100, 100, 1
  GR.LINE f, w / 4, h, w / 4, h / 2
  GR.LINE f, w / 2, h, w / 2, h / 2
  GR.LINE f, 3 * w / 4, h, 3 * w / 4, h / 2

  ' Draw all disks in blue
  GR.COLOR 255, 0, 0, 255, 1
  FOR thePeg = 1 TO 3
    theLevel = 1
    WHILE peg[thePeg, theLevel] <> 0
      disk = peg[thePeg, theLevel]
      left = dleft(disk, w, thePeg, margin)
      right = dright(disk, w, thePeg, margin)
      xtop = dtop(theLevel, h, space)
      bottom = dbottom(theLevel, h, space)

      GR.RECT f, left, xtop, right, bottom
      INCR theLevel
    WEND
  NEXT thePeg

  GR.RENDER
  SLEEP 500
END SUB

' ---------------------------------------------------------
' Move the top disk from one peg to another and redraw
SUB move(fromPeg, toPeg, peg[], parms[])
  ' Find the top disk on fromPeg
  i = 1
  WHILE peg[fromPeg, i] <> 0
    INCR i
  WEND
  DECR i

  disk = peg[fromPeg, i]
  peg[fromPeg, i] = 0

  ' Find the first empty slot on toPeg
  i = 1
  WHILE peg[toPeg, i] <> 0
    INCR i
  WEND
  peg[toPeg, i] = disk

  draw_it peg[], parms[]
END SUB

' ---------------------------------------------------------
' Recursive Towers of Hanoi solver
SUB hanoi(disk, dest, source, other, peg[], parms[])
  IF disk > 0 THEN
    hanoi disk - 1, other, source, dest, peg[], parms[]
    move source, dest, peg[], parms[]
    hanoi disk - 1, dest, other, source, peg[], parms[]
  END IF
END SUB

' =========================================================
' Main Program

disk_count = 4

' Dimension array with an extra sentinel slot (0) at the top of each peg
DIM peg[3, disk_count + 1]

' Fill peg 1 (disk 1 is the largest, at the bottom)
FOR i = 1 TO disk_count
  peg[1, i] = i
NEXT i

GR.OPEN 255, 255, 255, 255, 1, 1   ' A, R, G, B, barON, portrait
SLEEP 1000
GR.SCREEN width, height
GR.SET.STROKE 2

margin = 20
space = height / 20

DIM parms[4]
parms[1] = height
parms[2] = width
parms[3] = space
parms[4] = margin

' Draw initial state and solve
draw_it peg[], parms[]
hanoi disk_count, 3, 1, 2, peg[], parms[]

' Keep graphics screen visible until Back key is pressed
DO
  SLEEP 50
UNTIL 0

END

' ---------------------------------------------------------
ON.BACKKEY:
  END
BACKKEY.RESUME
