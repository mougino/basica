' Bouncing Ball Physics Demo
' Demonstrates acceleration (gravity) using GR.TWEEN.PUSH
' and angle reflection using GR.ADD.

GR.OPEN "black", 1, 1         ' color, bar, portrait
GR.COLOR "white"
GR.SCREEN sw, sh
m = MIN(sw, sh)
radius = m / 10
startx = radius : starty = sh / 2

DO
  damp = 0.9                  ' damping: 1 = none, 0 = max
  pixPerM = m                 ' pixels per meter
  acc = 9.8 * pixPerM         ' gravity acceleration

  GR.TWEEN.CLR                ' clear active tweens
  IF oC = 0 THEN GR.CIRCLE oC, startx, starty, radius
  GR.MODIFY oC, "x", startx, "y", starty
  GR.MODIFY oC, "dir", 0      ' launch right (0 deg)
  GR.MODIFY oC, "speed", m * 1.3

  GOSUB release               ' prompt user to tap
  GR.TWEEN.PUSH oC, 90, acc, -1  ' apply downward gravity indefinitely

  GR.RENDER
  GR.MOTION.MARK              ' initialize motion timing

  WHILE 1
    GR.RENDER
    GR.MOTION                 ' update motion & tweens

    GR.GET.VALUE oC, "speed", speed, _
                     "dir", angle, _
                     "y", y

    ' Bounce off floor
    IF y + radius > sh THEN
      speed *= damp           ' lose energy on bounce
      IF speed < radius THEN EXIT WHILE
      GR.MODIFY oC, "speed", speed
      GR.ADD oC, "dir", -2 * angle
      GR.MODIFY oC, "y", sh - radius
    END IF

    ' Bounce off left/right walls
    GR.GET.VALUE oC, "x", x
    IF x + radius > sw OR x < radius THEN
      GR.GET.VALUE oC, "dir", angle
      GR.ADD oC, "dir", 180 - 2 * angle
      IF x < radius THEN x = radius
      IF x > sw - radius THEN x = sw - radius
      GR.MODIFY oC, "x", x
    END IF
  WEND

  GR.RENDER
  SLEEP 1000
LOOP

END

' ---------------------------------------------------------
release:
  IF oT = 0 THEN
    GR.TEXT.SIZE radius / 1.5
    GR.TEXT.DRAW oT, "Tap to Drop", 0, 0
  END IF
  GR.MODIFY oT, "x", sw / 2, "y", starty - radius * 2
  GR.TWEEN.ADD oT, "x", sw, 500
  GR.RENDER
  DO
    GR.TOUCH tch, x, y
    SLEEP 10
  UNTIL tch
  DO
    GR.TOUCH tch, x, y
    SLEEP 10
  UNTIL NOT tch
RETURN

' ---------------------------------------------------------
ON.BACKKEY:
  GR.CLOSE
  END
BACKKEY.RESUME
