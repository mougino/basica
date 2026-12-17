' Camera Demo
' Demonstrates GR.CAMERA.SHOOT, GR.CAMERA.AUTOSHOOT, and GR.CAMERA.MANUALSHOOT,
' along with automatic orientation matching and aspect-ratio bitmap scaling.
' Note: GR.CAMERA saves captured images to data/image.<ext>

ARRAY.LOAD method$[], "Quit", _
  "Use Device User Interface", _
  "Automatic with auto flash", "Automatic mode without flash", "Automatic mode with flash", _
  "Manual with auto flash", "Manual mode without flash", "Manual mode with flash"

msg$ = "Select A Capture Mode"

' Open Graphics (A, R, G, B, barOFF, auto-orientation)
GR.OPEN 255, 0, 0, 0, 0, -1
quitFlag = 0

' ---------------------------------------------------------
' Main capture loop
DO
  IF quitFlag THEN EXIT DO

  ' Restore auto-orientation for mode selection
  GR.ORIENTATION -1
  SLEEP 500

  SELECT mode, method$[], msg$, ""
  IF (mode < 2) OR quitFlag THEN
    PRINT "Done taking pictures"
    EXIT DO
  END IF

  ' Camera capture uses landscape orientation
  GR.ORIENTATION 0

  SELECT CASE mode
    CASE 2  ' Use Device User Interface
      GR.CAMERA.SHOOT bm_ptr
    CASE 3  ' Automatic mode with auto flash
      GR.CAMERA.AUTOSHOOT bm_ptr, 0
    CASE 4  ' Automatic mode without flash
      GR.CAMERA.AUTOSHOOT bm_ptr, 2
    CASE 5  ' Automatic mode with flash
      GR.CAMERA.AUTOSHOOT bm_ptr, 1
    CASE 6  ' Manual mode with auto flash
      GR.CAMERA.MANUALSHOOT bm_ptr, 0
    CASE 7  ' Manual mode without flash
      GR.CAMERA.MANUALSHOOT bm_ptr, 2
    CASE 8  ' Manual mode with flash
      GR.CAMERA.MANUALSHOOT bm_ptr, 1
  END SELECT

  ' Verify that an image was captured
  IF bm_ptr = 0 THEN
    PRINT "Image not captured"
    ITERATE DO
  END IF

  ' Match screen orientation to captured image and scale with aspect ratio
  GR.BITMAP.SIZE bm_ptr, bw, bh
  ori = (bh >= bw)            ' 1 = portrait, 0 = landscape
  GR.ORIENTATION ori
  SLEEP 1000                  ' allow graphics view time to re-orient

  ar = bw / bh
  GR.SCREEN sw, sh
  IF sw < sh THEN             ' portrait
    GR.BITMAP.SCALE scaled_bm, bm_ptr, sw, sw / ar
  ELSE                        ' landscape
    GR.BITMAP.SCALE scaled_bm, bm_ptr, sh * ar, sh
  END IF

  ' Draw scaled image and prompt
  GR.BITMAP.DRAW obj_ptr, scaled_bm, 0, 0

  GR.TEXT.SIZE sw / 25
  GR.TEXT.ALIGN 1
  xleft = sw / 12
  xtop = sh - 2 * (sw / 25)
  GR.COLOR 255, 255, 255, 255, 1
  GR.TEXT.DRAW P, "Tap screen to take another picture.", xleft, xtop
  GR.RENDER

  ' Wait for tap and release
  flag = 0
  DO
    GR.TOUCH flag, xx, yy
    SLEEP 50
  UNTIL flag OR quitFlag

  DO
    GR.TOUCH flag, xx, yy
    SLEEP 50
  UNTIL (NOT flag) OR quitFlag

  ' Clear screen and free bitmaps before next capture
  GR.CLS
  GR.RENDER
  GR.BITMAP.DELETE bm_ptr
  GR.BITMAP.DELETE scaled_bm
LOOP

GR.CLOSE
END

' ---------------------------------------------------------
ON.BACKKEY:
  quitFlag = 1
BACKKEY.RESUME
