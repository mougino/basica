' Animations Demo
' Demonstrates GR.ROTATE.START/END, GR.MODIFY, GR.BITMAP,
' and AUDIO commands in a graphics animation loop.

' Open the Graphics screen with a white background (A, R, G, B, barOFF, portrait)
GR.OPEN 255, 255, 255, 255, 0, 1
SLEEP 1000
GR.SCREEN w, h

' Set draw color to filled red
GR.COLOR 255, 255, 0, 0, 1

' Draw rotated text
GR.TEXT.ALIGN 1             ' align left
GR.TEXT.SIZE h / 17
text_down_x = w - w / 5     ' moving text start x

GR.ROTATE.START -45, text_down_x, 180
GR.TEXT.DRAW p_down_text, "Cartman loves BASIC!", text_down_x, 180
GR.ROTATE.END

GR.RENDER

' ---------------------------------------------------------
' Draw a box for Cartman to land on
bleft = w / 4
btop = h - 55
GR.RECT q, bleft, btop, bleft + 68, h

' Load Cartman bitmap (48 x 48 pixels)
GR.BITMAP.LOAD p_bm_obj, "Cartman.png"

DIM p_bitmap[10]            ' 10 animation frames

' Frame 1: Cartman standing on the box
index = 1
GR.BITMAP.DRAW p_bitmap[index], p_bm_obj, bleft + 10, btop - 48
GR.RENDER
SLEEP 500
GR.HIDE p_bitmap[index]

' Frames 2..10: Cartman rotating through 9 positions
index = 2
FOR angle = 0 TO 360 STEP 45
  GR.ROTATE.START angle, bleft + 10 + 24, btop - 124
  GR.BITMAP.DRAW p_bitmap[index], p_bm_obj, bleft + 10, btop - 148
  GR.ROTATE.END
  GR.RENDER
  SLEEP 100
  GR.HIDE p_bitmap[index]
  INCR index
NEXT angle

GR.SHOW p_bitmap[1]         ' leave Cartman standing on box

AUDIO.LOAD whee, "whee.mp3"
AUDIO.LOAD boing, "boing.mp3"

' ---------------------------------------------------------
' Main animation loop
DO
  FOR index = 1 TO 10
    GR.SHOW p_bitmap[index]

    ' Play jump sound when Cartman leaves the box
    IF index = 2 THEN AUDIO.PLAY whee

    GOSUB Move_Text

    ' When Cartman lands on the box, play bounce sound and keep scrolling text
    IF index = 1 THEN
      AUDIO.STOP
      AUDIO.PLAY boing
      FOR p = 1 TO 10
        GOSUB Move_Text
        SLEEP 80
      NEXT p
      AUDIO.STOP
    END IF

    SLEEP 100
    GR.HIDE p_bitmap[index]
  NEXT index

  AUDIO.STOP
LOOP

END

' ---------------------------------------------------------
Move_Text:
  GR.MODIFY p_down_text, "x", text_down_x
  text_down_x = text_down_x - 10
  IF text_down_x < -w THEN text_down_x = w - w / 5
  GR.RENDER
RETURN

' ---------------------------------------------------------
ON.BACKKEY:
  AUDIO.STOP
  END
BACKKEY.RESUME
