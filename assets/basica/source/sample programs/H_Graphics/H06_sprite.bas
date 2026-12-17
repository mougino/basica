' Sprite Movement & Shared Animation Demo
' Demonstrates GR.SPRITE, GR.ANIM (sprite sheets with frame offset),
' and GR.MOTION. Two sprites share the same animation: while touched,
' both animate and the top sprite patrols; when released, one shows
' its standing bitmap while the other freezes on its current frame.

gWID = 600 : gHGT = 1200      ' development size

GR.OPEN "white", 1, 1         ' color, bar, portrait
GR.SCREEN rWID, rHGT          ' real WxH
scale = rWID / gWID           ' scale to width
GR.SCALE scale, scale         ' scale to device

' Load standing bitmap (scale factor 3x, no smoothing)
GR.BITMAP.LOAD sb, "h-stand.png"
GR.BITMAP.SCAF sb, 3

' Load left & right animations from a sprite sheet (2nd starts at frame 16)
GR.ANIM.LOAD al, "h-anim.png", 32, 33, 16
GR.ANIM.LOAD ar, "h-anim.png", 32, 33, 16, 16
GR.ANIM.SCAF al, 3
GR.ANIM.SCAF ar, 3

' Create 2 sprites
GR.SPRITE.DRAW s1, 100, 120, sb
GR.SPRITE.DRAW s2, 250, 300, sb
speed = 120                   ' movement speed (pixels/sec)
arate = 16                    ' animation rate (frames/sec)

GR.MODIFY s1, "dir", 0        ' 0 degrees = east
GR.MODIFY s1, "speed", speed
GR.MODIFY s1, "arate", arate
GR.MODIFY s1, "anim", 0       ' 0 = standing bitmap

GR.MODIFY s2, "dir", 0
GR.MODIFY s2, "speed", 0      ' 0 = stationary
GR.MODIFY s2, "arate", arate
GR.MODIFY s2, "anim", ar

' Info text
GR.TEXT.SIZE 36 : GR.COLOR "blue"
GR.TEXT.DRAW t1, "Touch to move & animate", 50, 600
GR.TEXT.DRAW t2, "BackKey to quit", 260, 500

ani = ar                      ' current active animation

WHILE 1
  GR.RENDER
  WHILE NOT touched           ' wait for touch
    GR.TOUCH touched, tx, ty
    SLEEP 10
  WEND

  ' Finger down: attach animation to top sprite
  GR.MODIFY s1, "anim", ani
  GR.RENDER

  f = 0 : hold = CLOCK() - 1
  GR.MOTION.MARK
  WHILE touched
    GR.MOTION
    GR.GET.VALUE s1, "x", x
    IF x < 0 THEN
      GR.MODIFY s1, "x", 0, "dir", 0, _
        "anim", ar, _
        "aframe", 0
      GR.MODIFY s2, _
        "anim", ar, _
        "aframe", 0
    ELSEIF x > 500 THEN
      GR.MODIFY s1, "x", 500, "dir", 180, _
        "anim", al, _
        "aframe", 0
      GR.MODIFY s2, _
        "anim", al, _
        "aframe", 0
    END IF

    ' Show current frame number
    GR.GET.VALUE s2, "aframe", af
    GR.MODIFY t2, "text", "[ " + STR$(af) + " ]"
    GR.RENDER
    INCR f
    GR.TOUCH touched, tx, ty
  WEND

  fps = f * 1000 / (CLOCK() - hold)

  ' Finger up: save active animation and revert s1 to standing bitmap
  GR.GET.VALUE s1, "anim", ani
  GR.MODIFY s1, "anim", 0
WEND

END

' ---------------------------------------------------------
ON.BACKKEY:
  GR.CLOSE
  PRINT "fps = "; fps
  END
BACKKEY.RESUME
