' Sprite Animation & Motion Demo
' Demonstrates GR.MOTION, GR.ANIM, GR.SPRITE, GR.ROTATE,
' and AUDIO commands using built-in sprite physics and frame animation.

' Open graphics screen & get size (color, barOFF, portrait)
GR.OPEN "white", 0, 1
GR.SCREEN w, h

' Set draw color to filled red
GR.COLOR "red", 1

' Draw rotated text
GR.TEXT.ALIGN 1             ' align left
GR.TEXT.SIZE h / 17
tx = w
t$ = "Cartman loves BASIC!"
GR.TEXT.WIDTH tw, t$        ' calculate offscreen X
xOffScr = tw + tx * (1 - COS(TORADIANS(-45)))
GR.ROTATE.START -45, tx, 180
  GR.TEXT.DRAW o_txt, t$, tx, 180
GR.ROTATE.END

' Give the rotated text a direction (left) and speed (pixels/sec)
GR.MODIFY o_txt, "dir", 180
GR.MODIFY o_txt, "speed", 100

' General positions
bleft = w / 4 : btop = h - 55   ' box position
floor   = btop - 48             ' standing on box
ceiling = btop - 148            ' top of a jump

' Draw a red box (68 x 55 pixels) for Cartman to land on
GR.RECT q, bleft, btop, bleft + 68, h

' Cartman's sprite is 48 x 48 pixels with 9 animation frames (0..8)
cw = 48 : ch = 48
frames = 9 : lastFrame = frames - 1

' Load standing image and create sprite on top of the box
GR.BITMAP.LOAD p_bmp, "Cartman.png"
GR.SPRITE.DRAW spr, bleft + 10, floor, p_bmp

' Create an empty 9-frame animation and a temporary offscreen bitmap
GR.ANIM.LOAD ani, "", cw, ch, frames
GR.BITMAP.CREATE bmp, cw, ch

' Draw and load each rotated animation frame
frame = 0
FOR angle = 0 TO 360 STEP 45
  GR.BITMAP.DRAWINTO.START bmp
    GR.ROTATE.START angle, 24, 24
    GR.BITMAP.DRAW o, p_bmp, 0, 0
    GR.ROTATE.END
  GR.BITMAP.DRAWINTO.END

  GR.ANIM.PUTF ani, frame, bmp
  INCR frame
  GR.BITMAP.CLR bmp
NEXT angle

' Configure sprite: start without animation, 9 fps, single play (no loop)
GR.MODIFY spr, "anim", 0
GR.MODIFY spr, "arate", frames
GR.MODIFY spr, "aloop", 0

' Load sound effects
AUDIO.LOAD whee, "whee.mp3"
AUDIO.LOAD boing, "boing.mp3"

GR.MOTION.MARK              ' initialize motion timer

' ---------------------------------------------------------
' Main animation loop
DO
  ' Phase 1: Wait 1 second while Cartman stands on the box
  t = CLOCK()
  DO
    GR.RENDER
    GR.MOTION
    GR.GET.VALUE o_txt, "x", x
    IF x < -xOffScr THEN GR.MODIFY o_txt, "x", tx
    SLEEP 16
  UNTIL CLOCK() > t + 1000

  ' Phase 2: Jump up
  GR.MODIFY spr, "speed", 500, "dir", -90
  AUDIO.STOP
  AUDIO.PLAY whee, 1
  DO
    GR.RENDER
    GR.MOTION
    GR.GET.VALUE spr, "y", y
    SLEEP 16
  UNTIL y < ceiling
  GR.MODIFY spr, "y", ceiling, "speed", 0

  ' Phase 3: Spin in mid-air using sprite animation
  GR.MODIFY spr, "anim", ani, "aframe", 0
  DO
    GR.RENDER
    GR.MOTION
    GR.GET.VALUE spr, "aframe", f
    SLEEP 16
  UNTIL f >= lastFrame

  ' Phase 4: Detach animation and float back down to the box
  GR.MODIFY spr, "anim", 0
  GR.MODIFY spr, "speed", 100, "dir", 90
  DO
    GR.RENDER
    GR.MOTION
    GR.GET.VALUE spr, "y", y
    SLEEP 16
  UNTIL y >= floor
  GR.MODIFY spr, "y", floor, "speed", 0

  ' Landed on the box: play bounce sound
  AUDIO.STOP
  AUDIO.PLAY boing, 1
LOOP

END

' ---------------------------------------------------------
ON.BACKKEY:
  AUDIO.STOP
  END
BACKKEY.RESUME
