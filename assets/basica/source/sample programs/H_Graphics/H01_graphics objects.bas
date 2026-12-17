' Graphics Objects Demo
' Draws a Circle, Oval, Rectangle, and Filled Arc,
' then demonstrates hiding and showing each object.
' Press the Back key to exit back to the text console.

' Open graphics screen with white background (A, R, G, B, barOFF, portrait)
GR.OPEN 255, 255, 255, 255, 0, 1
SLEEP 1000
GR.SCREEN w, h

whalf = w / 2
hhalf = h / 2
wqtr = w / 4
hqtr = h / 4
factor = 0.1

' ---------------------------------------------------------
' Draw divider lines (black, unfilled)
a = 255
r = 0
g = 0
b = 0
fill = 0
GR.COLOR a, r, g, b, fill

GR.LINE n, 0, hhalf, w, hhalf
GR.LINE n, whalf, 0, whalf, h

' ---------------------------------------------------------
' Draw unfilled red circle
r = 255
g = 0
b = 0
GR.COLOR a, r, g, b, fill

cx = wqtr
cy = hqtr
radius = wqtr - factor * wqtr

GR.CIRCLE nc, cx, cy, radius

' Label the circle
GR.COLOR 255, 0, 0, 0, 1
GR.TEXT.SIZE w / 20
GR.TEXT.ALIGN 2
GR.TEXT.DRAW pt, "Circle", cx, cy

' ---------------------------------------------------------
' Draw a filled red oval
fill = 1
GR.COLOR a, r, g, b, fill

left = whalf + factor * wqtr
top = factor * hqtr
right = w - factor * wqtr
bottom = hhalf - factor * hqtr

GR.OVAL no, left, top, right, bottom

' Label the oval
GR.COLOR 255, 0, 0, 0, 1
GR.TEXT.DRAW pt, "Oval", whalf + wqtr, hqtr

' ---------------------------------------------------------
' Draw a blue filled rectangle
r = 0
g = 0
b = 255
GR.COLOR a, r, g, b, fill

left = factor * wqtr
top = factor * hqtr + hhalf
right = whalf - factor * wqtr
bottom = h - factor * hqtr

GR.RECT nr, left, top, right, bottom

' Label the rectangle
GR.COLOR 255, 0, 0, 0, 1
GR.TEXT.DRAW pt, "Rectangle", wqtr, 3 * hqtr

' ---------------------------------------------------------
' Draw a filled yellow arc as a pie chart
r = 255
g = 255
b = 0
GR.COLOR a, r, g, b, fill

left = 2 * wqtr + factor * wqtr
top = 3 * hqtr - wqtr + factor * wqtr
right = 4 * wqtr - factor * wqtr
bottom = 3 * hqtr + wqtr - factor * wqtr
sa = 0
ea = 240
cf = 1

GR.ARC na, left, top, right, bottom, sa, ea, cf

' Label the pie chart
GR.COLOR 255, 0, 0, 0, 1
GR.TEXT.DRAW pt, "Filled Arc", 3 * wqtr, 3 * hqtr

' Render everything
GR.RENDER

' ---------------------------------------------------------
' Hide and show each object in sequence
SLEEP 2000
t = 950

GR.HIDE nc
GR.RENDER
SLEEP t
GR.SHOW nc
GR.RENDER
SLEEP t

GR.HIDE no
GR.RENDER
SLEEP t
GR.SHOW no
GR.RENDER
SLEEP t

GR.HIDE nr
GR.RENDER
SLEEP t
GR.SHOW nr
GR.RENDER
SLEEP t

GR.HIDE na
GR.RENDER
SLEEP t
GR.SHOW na
GR.RENDER
SLEEP t

' Stay running to keep the graphics screen visible
DO
  SLEEP 50
UNTIL 0

ON.BACKKEY:
  END
BACKKEY.RESUME
