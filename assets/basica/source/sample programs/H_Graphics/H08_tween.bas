' Tweens Demo
' Demonstrates rate-based property tweens (GR.TWEEN.ADD)
' across shapes, sprite animation frames, and object arrays/groups.

CON.HIDE_TITLE 1              ' prevents flash of console title
dW = 720 : dH = 1280          ' development size

GR.OPEN "cream", , 1          ' color, bar, portrait
GR.COLOR "blue", 1
GR.SCREEN rW, rH              ' real WxH
sW = rW / dW                  ' scale to width
GR.SCALE sW, sW

' Shapes
GR.CIRCLE oC, 100, 100, 50
GR.RECT oR, 200, 100, 300, 200
GR.ARC oA, 100, 200, 300, 400, 290, 40, 1

' Animation (w, h, frames, [offset])
GR.ANIM.LOAD a1, "h-anim.png", 32, 33, 16
GR.ANIM.SCAF a1, 3            ' enlarge left animation

' Sprite oS
GR.BITMAP.LOAD b1, "h-stand.png"
GR.BITMAP.SCAF b1, 3          ' 3x enlarge in-place
GR.SPRITE.DRAW oS, 300, 700, b1

' Attach animation (arate = 0 so tween drives the frame number)
GR.MODIFY oS, "anim", a1, _
              "aframe", 0, _
              "arate", 0, _
              "aloop", 1

' Status text oT
GR.TEXT.SIZE 40
GR.TEXT.DRAW o, "#Tweens:", 200, 50
GR.TEXT.DRAW oT, "", 380, 50

' Collections
GR.GROUP oG, oC, oR, oA       ' group
ARRAY.LOAD a[], oC, oR, oA    ' array

' Add Tweens (obj, param$, rate, duration_ms)
GR.TWEEN.ADD oC, "x", 100, 2000            ' 1
GR.TWEEN.ADD oR, "x", 100, 4000            ' 2
GR.TWEEN.ADD oR, "alpha", -50, 4000        ' 3
GR.TWEEN.ADD oA, "start_angle", 90, 5000   ' 4

' Tween frame# of animation instead of using "arate"
GR.TWEEN.ADD oS, "aframe", 16, 6000        ' 5

' Tween a set of objects (group or array)
' GR.TWEEN.ADD oG, "y", 100, 3000          ' 6, 7, 8 (group)
GR.TWEEN.ADD a[], "y", 100, 3000           ' 6, 7, 8 (array)

' ---------------------------------------------------------
GR.RENDER                     ' show initial positions
SLEEP 500
GR.MOTION.MARK                ' first motion timing

DO
  GR.MOTION                   ' update all motion & tweens
  GR.RENDER
  IF GR.TWEENS() <> tz THEN
    tz = GR.TWEENS()
    GR.MODIFY oT, "text", STR$(tz)
  END IF
  SLEEP 10
UNTIL tz < 1

GR.RENDER
SLEEP 1000                    ' show final frame
END

' ---------------------------------------------------------
ON.BACKKEY:
  END
BACKKEY.RESUME
