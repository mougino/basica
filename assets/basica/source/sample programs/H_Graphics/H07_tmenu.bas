' Sliding menu demo.
' Demonstrates a sliding menu using goal tweens and a delay
' to animate a star at the corner.

CON.HIDE_TITLE 1  ' prevents flash of console title

' ---------------------------------------------------------
FUNCTION tMenu_make(h$, t$[])  ' (header, titles) -> returns tMenu group object
  ARRAY.LEN t$[], nitems       ' #items
  LIST.CREATE N, olist         ' list of objects
  GR.TEXT.WIDTH mw, h$
  j = 1
  FOR i = 1 TO nitems          ' get max text width
    GR.TEXT.WIDTH w, t$[i]
    IF w > mw THEN
      mw = w
      j = i
    END IF
  NEXT i

  GR.TEXT.HEIGHT th
  GR.SET.STROKE 0
  GR.TEXT.ALIGN 2
  pad = th / 2.5               ' padding
  bw = CEIL(mw + 2 * pad)      ' button width
  bh = CEIL(th * 1.1)          ' button height
  l = pad
  t = pad
  r = l + bw
  b = t + bh                   ' header
  bgw = bw + 2 * pad           ' bg width
  bgh = b + bh * 2 * nitems + 3 * pad  ' bg height

  ' Background obj 1
  GR.COLOR "tan", 1
  GR.RECT o, 0, 0, bgw, bgh    ' (exclusive)
  LIST.ADD olist, o

  ' Sprite obj 2
  GR.COLOR "black", 1          ' opaque
  GR.ANIM.LOAD a1, "s-anim.png", 32, 32, 16  ' animation
  GR.ANIM.SCAF a1, 3           ' enlarge animation
  GR.BITMAP.CREATE b1, 32, 32  ' empty bitmap
  GR.SPRITE.DRAW oS, bgw - 48, -55, b1, a1   ' sprite
  GR.MODIFY oS, "arate", 0, "aloop", 0       ' no run, no loop
  LIST.ADD olist, oS

  ' Header objs 3, 4
  GR.COLOR "wheat", 1
  GR.RECT oR, l, t, r, b + pad  ' (exclusive)
  GR.COLOR "black", 1
  GR.TEXT.DRAW oT, h$, l + bw / 2, t + bh
  LIST.ADD olist, oR, oT

  ' Button objs 5..n
  GR.COLOR "wood", 1  : GR.PAINT.GET pR  ' rect color
  GR.COLOR "white", 1                    ' blink rect
  GR.COLOR "azure", 1 : GR.PAINT.GET pT  ' text color
  GR.COLOR "black", 1                    ' blink text
  FOR i = 1 TO nitems
    GR.RECT o, l, t + bh * 2 * i, r, b + pad + bh * 2 * i
    GR.MODIFY o, "paint", pR
    LIST.ADD olist, o          ' rect obj
    GR.TEXT.DRAW o, t$[i], l + bw / 2, t + bh * 2 * i + bh
    GR.MODIFY o, "paint", pT
    LIST.ADD olist, o          ' text obj
  NEXT i

  GR.GROUP.LIST g_all, olist   ' group of objects
  GR.MOVE g_all, -bgw - 10, 0  ' move it offscreen
  RETURN g_all
END FUNCTION

' ---------------------------------------------------------
FUNCTION tMenu_exec(im, x2, y2)  ' execute tMenu at x2, y2
  GR.GET.VALUE im, "list", gl    ' get the group list
  LIST.LEN gl, last
  LIST.GET gl, 1, oB             ' 1st object is background
  LIST.GET gl, 2, oS             ' 2nd object is star
  GR.GET.VALUE oB, "left", l, "right", r, "x", x1, "y", y1
  w = r - l                      ' width
  GR.MOVE im, -x1 - w - 10, -y1 + y2  ' move left offscreen
  GR.RENDER
  GR.TWEEN.GOAL im, "x", w + 10 + x2, 300      ' slide right
  GR.MODIFY oS, "aframe", 0                    ' reset frame
  GR.TWEEN.GOAL oS, "aframe", 16, 1000, 300    ' delayed animation

  go_tweens 1                    ' do tweens, get touch
  get_touch                      ' if not touched, wait for one
  GR.TOUCH tch, x, y, 1          ' get last touch (& unscale)
  GR.TWEEN.CLR
  GR.MODIFY oS, "aframe", 0      ' clear effects

  sel = 0
  FOR i = 5 TO last              ' detect button touch
    LIST.GET gl, i, o
    GR.GET.TYPE o, t$
    IF t$ <> "rect" THEN ITERATE FOR
    IF NOT GR.CONTAINS(o, x, y) THEN ITERATE FOR

    GR.ADD o, "paint", 1         ' blink the button
    GR.ADD o + 1, "paint", 1     ' blink the text
    GR.RENDER                    ' unblink with delay
    GR.TWEEN.GOAL o, "paint", -1, 1, 100
    GR.TWEEN.GOAL o + 1, "paint", -1, 1, 100
    sel = (i - 5) / 2 + 1        ' get selection
    EXIT FOR
  NEXT i

  ' Slide left for exit
  GR.TWEEN.GOAL im, "x", -w - 10 - x2, 300, 300 * (sel <> 0)
  go_tweens 0                    ' do tweens, ignore touches
  RETURN sel                     ' return selection
END FUNCTION

' ---------------------------------------------------------
SUB get_touch()                  ' wait for a touch
  DO
    GR.TOUCH tch, x, y
    SLEEP 10
  UNTIL tch
  DO
    GR.TOUCH tch, x, y
    SLEEP 10
  UNTIL NOT tch
END SUB

' ---------------------------------------------------------
SUB go_tweens(intr)              ' do tweens (touch interrupt?)
  GR.MOTION.MARK                 ' 1st timing
  DO
    GR.MOTION
    GR.RENDER
    GR.TOUCH tch, x, y
    IF tch AND intr THEN EXIT DO
  UNTIL NOT GR.TWEENS()          ' no more tweens
END SUB

' =========================================================
' Main Program
dW = 720 : dH = 1280             ' dev screen size
GR.OPEN "cream", , 1             ' color, bar, portrait
GR.SCREEN rW, rH                 ' real screen size
sW = rW / dW                     ' scale to width
GR.SCALE sW, sW
ARRAY.LOAD item$[], "item 1", "item 2", "item 3", "Quit"

GR.TEXT.SIZE 40                  ' this determines menu size
GR.TEXT.ALIGN 2
GR.COLOR "black", 1
GR.TEXT.DRAW oT1, "Tap screen for Menu", dW / 2, dH / 6
GR.TEXT.DRAW oT2, "", dW / 2, dH / 6 + 80

im = tMenu_make("Please Select", item$[])  ' create menu
GR.RENDER

DO
  get_touch                      ' wait for a touch
  sl = tMenu_exec(im, 100, dH / 3)  ' invoke menu @x,y
  GR.MODIFY oT2, "text", "Selected " + STR$(sl)
  GR.RENDER
UNTIL sl = 4                     ' until quit

SLEEP 500
END
