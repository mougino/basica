' Compass Demo
' Demonstrates pseudo-sensor -3 (Orientation, derived from Accelerometer
' and Magnetic Field hardware sensors) and GR.ROTATE.START object rotation.
'
' Note: Device must have both Acceleration and Magnetic Field sensors.

' Set your local magnetic declination (positive for East, negative for West)
' to display True North instead of Magnetic North.
declination = 0

' Open the graphics screen with a white background (A, R, G, B, barOFF, portrait)
GR.OPEN 255, 255, 255, 255, 0, 1
SLEEP 1000
GR.SCREEN w, h

cx = w / 2
cy = h / 2
th = h / 24                   ' text height

IF w < h THEN r = w / 2 ELSE r = h / 2
r *= 0.7                      ' compass radius

' Initialize text parameters
GR.COLOR 255, 0, 0, 0, 1
GR.TEXT.SIZE th * 0.7
GR.TEXT.ALIGN 2

' Draw Azimuth, Pitch, and Roll value labels
z = TORADIANS(45)
x = COS(z) * r + cx
y = SIN(z) * r + cy
GR.TEXT.DRAW ta, "A000", x, y

z = TORADIANS(135)
x = COS(z) * r + cx
y = SIN(z) * r + cy
GR.TEXT.DRAW tp, "P000", x, y

z = TORADIANS(225)
x = COS(z) * r + cx
y = SIN(z) * r + cy
GR.TEXT.DRAW tr, "R000", x, y

' Draw cardinal direction labels and compass ring
GR.COLOR 255, 0, 0, 255, 1
GR.TEXT.SIZE th
GR.TEXT.DRAW k, "N", cx, cy - r - th / 2
GR.TEXT.DRAW k, "E", cx + r + th, cy
GR.TEXT.DRAW k, "W", cx - r - th, cy
GR.TEXT.DRAW k, "S", cx, cy + r + th * 1.5

GR.COLOR 255, 0, 0, 255, 0    ' unfilled ring
GR.SET.STROKE 4
GR.CIRCLE k, cx, cy, r
GR.RENDER

' Draw compass needle (Red = North, Silver = South) inside a rotatable group
GR.COLOR 255, 255, 0, 0, 1
GR.ROTATE.START 0, cx, cy, compassobject
  GR.LINE ignored, cx,     cy, cx, cy - r
  GR.LINE ignored, cx - 4, cy, cx, cy - r
  GR.LINE ignored, cx + 4, cy, cx, cy - r
  GR.COLOR 255, 192, 192, 192
  GR.LINE ignored, cx,     cy, cx, cy + r
  GR.LINE ignored, cx - 4, cy, cx, cy + r
  GR.LINE ignored, cx + 4, cy, cx, cy + r
GR.ROTATE.END

' Open sensors 1 (Accelerometer) and 2 (Magnetic Field) for pseudo-sensor -3
SENSORS.OPEN 1:1, 2:1
quitFlag = 0

' ---------------------------------------------------------
' Main sensor polling & needle update loop
DO
  IF quitFlag THEN EXIT DO

  SENSORS.READ -3, az0, pitch, roll

  ' Prevent wrap-around jump between 359 deg and 1 deg
  IF az0 - az < -180 THEN az0 += 360
  IF az0 - az >  180 THEN az0 -= 360

  ' Smooth reading (90% old + 10% new) and apply declination
  az = 0.9 * az + 0.1 * az0 + declination

  ' Keep azimuth within 0..360 and convert to clockwise North heading
  IF az > 360 THEN az -= 360
  IF az < 0   THEN az += 360
  N = 360 - az

  ' Update text readouts and needle rotation angle
  az$    = FORMAT$("A%%%", N)
  pitch$ = FORMAT$("P%%%", pitch)
  roll$  = FORMAT$("R%%%", roll)
  GR.MODIFY ta, "text", az$
  GR.MODIFY tp, "text", pitch$
  GR.MODIFY tr, "text", roll$
  GR.MODIFY compassobject, "angle", N
  GR.RENDER
  SLEEP 10
LOOP

SENSORS.CLOSE
GR.CLOSE
END

' ---------------------------------------------------------
ON.BACKKEY:
  quitFlag = 1
BACKKEY.RESUME
