' Accelerometer & Gravity Vector Demo
' Demonstrates SENSORS.OPEN, SENSORS.READ, and SENSORS.CLOSE.
'
' - Displays X and Y accelerometer components as Red and Green lines.
' - Combines both vectors into a Blue gravity line pointing toward Earth.
' - Hold the device horizontally for the three vectors to shrink to zero.

' Open the accelerometer sensor
SENSORS.OPEN 1

' Open Graphics (A, R, G, B, barOFF, landscape)
GR.OPEN 255, 0, 0, 0, 0, 0
SLEEP 1000

' Get screen size parameters and calculate center
GR.SCREEN w, h
GR.SET.STROKE h / 50
cx = w / 2
cy = h / 2
quitFlag = 0

' ---------------------------------------------------------
' Main sensor polling & render loop
DO
  IF quitFlag THEN EXIT DO

  ' Read the accelerometer
  SENSORS.READ 1, y, x, z

  ' Amplify the magnitudes
  x = x * (cy / 12)
  y = y * (cy / 12)

  ' Draw the X Axis in Red
  GR.COLOR 255, 255, 0, 0, 1
  GR.LINE q, cx, cy, cx, cy + y

  ' Draw the Y Axis in Green
  GR.COLOR 255, 0, 255, 0, 1
  GR.LINE r, cx, cy, cx + x, cy

  ' Calculate the combined gravity vector
  m = SQR(x * x + y * y)
  IF m = 0 THEN m = 0.0001
  angle = TODEGREES(ACOS(x / m))
  IF y < 0 THEN angle = -angle

  ' Draw the gravity vector in Blue
  GR.COLOR 255, 0, 0, 255, 1
  GR.ROTATE.START angle, cx, cy
    GR.LINE s, cx, cy, cx + m, cy
  GR.ROTATE.END

  GR.RENDER
  SLEEP 10
  GR.CLS
LOOP

SENSORS.CLOSE
GR.CLOSE
END

' ---------------------------------------------------------
ON.BACKKEY:
  quitFlag = 1
BACKKEY.RESUME
