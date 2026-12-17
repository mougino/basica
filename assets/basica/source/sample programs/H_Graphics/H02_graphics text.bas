' Graphics Text Demo
' Demonstrates alignment, sizes, bold, fill, underline,
' strikethrough, and skew effects for graphical text.

' Open graphics screen with a white background (A, R, G, B, barOFF, portrait)
GR.OPEN 255, 255, 255, 255, 0, 1
SLEEP 1000
GR.SCREEN w, h

xleft = w / 4
block = h / 9
bc = 1  ' block level

' Draw a black text alignment reference line
GR.COLOR 255, 0, 0, 0, 1
GR.LINE n, xleft, 0, xleft, h

' Set text color to red, filled
GR.COLOR 255, 255, 0, 0, 1

' Set text size to 1/25th screen width
tsize = w / 25
GR.TEXT.SIZE tsize

' Alignment 1 = Left
GR.TEXT.ALIGN 1
GR.TEXT.DRAW P, "Left Aligned", xleft, block / 2

' Alignment 2 = Center
GR.TEXT.ALIGN 2
GR.TEXT.DRAW P, "Center Aligned", xleft, block / 2 + tsize * 1.3

' Alignment 3 = Right
GR.TEXT.ALIGN 3
GR.TEXT.DRAW P, "Right Aligned", xleft, block / 2 + tsize * 2.6

' ---------------------------------------------------------
' Demonstrate text sizes and styles (centered, blue, unfilled)
xleft = w / 2
GR.TEXT.ALIGN 2
GR.COLOR 255, 0, 0, 255, 0

INCR bc
GR.TEXT.SIZE block
GR.TEXT.DRAW blink_ptr, "Bigger", xleft, bc * block

INCR bc
GR.TEXT.SIZE block / 4
GR.TEXT.DRAW P, "Tiny Text", xleft, bc * block

INCR bc
hblock = block / 2
GR.TEXT.SIZE hblock
GR.TEXT.BOLD 1
GR.TEXT.DRAW BTP, "Bold, unfilled", xleft, bc * block

' Bold, filled text (fill = 1)
INCR bc
GR.COLOR 255, 0, 0, 255, 1
GR.TEXT.DRAW P, "Bold, filled", xleft, bc * block

' Underlined text
INCR bc
GR.TEXT.BOLD 0
GR.TEXT.UNDERLINE 1
GR.TEXT.DRAW P, "Underlined", xleft, bc * block

' Strikethrough text
INCR bc
GR.TEXT.UNDERLINE 0
GR.TEXT.STRIKE 1
GR.TEXT.DRAW P, "Strike through", xleft, bc * block

' Skewed text
INCR bc
GR.TEXT.STRIKE 0
GR.TEXT.SKEW -0.25
GR.TEXT.DRAW P, "Skewed text", xleft, bc * block

' Render everything
GR.RENDER

' After a 1-second pause, blink the large text
SLEEP 1000

DO
  GR.HIDE blink_ptr
  GR.RENDER
  SLEEP 500
  GR.SHOW blink_ptr
  GR.RENDER
  SLEEP 750
UNTIL 0

ON.BACKKEY:
  END
BACKKEY.RESUME
