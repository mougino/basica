' Breakout Game Demo
' Demonstrates collision detection (GR.COLLISION), GR.MOTION,
' and touch-controlled paddle movement in Graphics mode.
'
' - The ball moves only while touching the screen; lift your finger to pause.
' - Paddle speed and direction put "English" (horizontal spin) on the ball.
' - Score is the number of bricks remaining upon breaking out (max 21).
' - Increase 'friction' (1..100) for slower ball speed.

friction = 30                 ' 1..100
IF friction < 0 THEN friction = 0
IF friction > 100 THEN friction = 100

GR.TITLE "BreakOut Basic!", _
  "orange", "black", _
  "monospace", 2              ' centered title
MENU.SET ""                   ' remove menu

GR.OPEN 255, 0, 0, 0, 2, 1    ' alpha, R, G, B, decors, portrait
GR.SCREEN sw, xsh             ' width, height
sh = xsh - xsh / 10
th = sw / 20                  ' text height
space = 2
last_score = 0
high_score = 0
lives = 0

GOSUB instructions

' ---------------------------------------------------------
' Game restarts here
restart:
english = 0
INCR lives

' Bounding lines (filled rectangles)
line_width = CEIL(sh / 200)

' Top line is black (invisible against background, detects breakout)
GR.SET.STROKE 1
GR.COLOR 255, 0, 0, 0, 2
GR.RECT TL, 0, 0, sw, line_width

' Remaining walls and UI in white
GR.COLOR 255, 255, 255, 255, 2

' Display score bar
GR.TEXT.SIZE th
GR.TEXT.ALIGN 1
GR.TEXT.DRAW text, _
  " Lives:" + FORMAT$("%%", lives) + _
  "  Last Score:" + FORMAT$("%%", last_score) + _
  "  High Score:" + FORMAT$("%%", high_score), 0, xsh - 8

' Left, Right, and Bottom walls
GR.RECT LL, 0, 0, line_width, sh
GR.RECT RL, sw - line_width, 0, sw, sh
GR.RECT BL, 0, sh - line_width, sw, sh

' Draw Paddle centered near bottom
paddle_count = 4
paddle_height = sh / 20
pb = sh - line_width - space
pt = pb - paddle_height
pl = line_width + space
pr = pl + sw / paddle_count - 2 * line_width - 2 * space
paddle_width = pr - pl
paddle_left_limit = pl
paddle_right_limit = sw - paddle_width - line_width - space

pl = sw / 2 - paddle_width / 2
pr = pl + paddle_width
GR.RECT Paddle, pl, pt, pr, pb

' Draw Ball
ball_x = RND() * sw
ball_y = sh / 2
ball_radius = paddle_height
GR.CIRCLE Ball, ball_x, ball_y, ball_radius

' Draw target bricks (3 rows of 8)
T_count = 8
T_width = (sw - 2 * line_width - 2 * space) / T_count - space
T_start_left = line_width + space
T_height = paddle_height
T_start_top = T_height

' Top Row (Red)
ttl = T_start_left
tt = T_start_top
tr = ttl + T_width
tb = tt + T_height
GR.COLOR 255, 255, 0, 0, 2
DIM T1[T_count]
FOR i = 1 TO T_count
  GR.RECT T1[i], ttl, tt, tr, tb
  ttl = tr + space
  tr = ttl + T_width
NEXT i

' Middle Row (Green)
tt = tt + T_height + space
tb = tt + T_height
ttl = T_start_left
tr = ttl + T_width
DIM T2[T_count]
GR.COLOR 255, 0, 255, 0, 2
FOR i = 1 TO T_count
  GR.RECT T2[i], ttl, tt, tr, tb
  ttl = tr + space
  tr = ttl + T_width
NEXT i

' Bottom Row (Blue)
tt = tt + T_height + space
tb = tt + T_height
ttl = T_start_left
tr = ttl + T_width
DIM T3[T_count]
GR.COLOR 255, 0, 0, 255, 2
FOR i = 1 TO T_count
  GR.RECT T3[i], ttl, tt, tr, tb
  ttl = tr + space
  tr = ttl + T_width
NEXT i

T_lower_limit = tb + T_height

GR.RENDER

GR.COLOR 255, 255, 255, 255, 2
game_end = 0
hits = 0
GR.MODIFY Ball, "speed", 2 * sw * (1 - friction / 100), "dir", 135

' ---------------------------------------------------------
' Main Game Loop
DO
  DO
    GR.TOUCH touched, tx1, ty1
    SLEEP 10
  UNTIL touched

  GR.MOTION.MARK
  WHILE touched AND (game_end = 0)
    ' Move paddle
    GR.TOUCH touched, tx2, ty2
    delta_tx = tx2 - tx1
    tx1 = tx2
    npl = pl + delta_tx
    IF (npl <= paddle_left_limit) OR (npl >= paddle_right_limit) THEN npl = pl
    GR.MODIFY Paddle, "left", npl
    GR.MODIFY Paddle, "right", npl + paddle_width
    pl = npl

    ' Move ball
    GR.ADD Ball, "x", english
    GR.MOTION

    GR.GET.VALUE Ball, "y", ball_y, "dir", angle

    ' Collision with Paddle
    IF GR.COLLISION(Ball, Paddle) THEN
      GR.ADD Ball, "dir", -2 * angle
      IF ABS(delta_tx) > th THEN
        english = delta_tx / 3
      END IF
    END IF

    ' Collisions with boundary walls
    IF GR.COLLISION(Ball, BL) THEN game_end = 1
    IF GR.COLLISION(Ball, TL) THEN game_end = 2

    IF GR.COLLISION(Ball, LL) THEN
      GR.MODIFY Ball, "x", ball_radius
      GR.ADD Ball, "dir", 180 - 2 * angle
      english = 0
    END IF
    IF GR.COLLISION(Ball, RL) THEN
      GR.MODIFY Ball, "x", sw - ball_radius
      GR.ADD Ball, "dir", 180 - 2 * angle
      english = 0
    END IF

    ' Collisions with bricks (only checked when moving upward past threshold)
    IF (game_end = 0) AND (angle > 180) AND (ball_y < T_lower_limit) THEN
      hit = 0

      ' Bottom row
      FOR i = 1 TO T_count
        IF GR.COLLISION(Ball, T3[i]) THEN
          GR.HIDE T3[i]
          GR.ADD Ball, "dir", -2 * angle
          hit = 1
          INCR hits
          english = 0
          EXIT FOR
        END IF
      NEXT i

      ' Middle row
      IF hit = 0 THEN
        FOR i = 1 TO T_count
          IF GR.COLLISION(Ball, T2[i]) THEN
            GR.HIDE T2[i]
            GR.ADD Ball, "dir", -2 * angle
            hit = 2
            INCR hits
            english = 0
            EXIT FOR
          END IF
        NEXT i
      END IF

      ' Top row
      IF hit = 0 THEN
        FOR i = 1 TO T_count
          IF GR.COLLISION(Ball, T1[i]) THEN
            GR.HIDE T1[i]
            GR.ADD Ball, "dir", -2 * angle
            hit = 2
            INCR hits
            english = 0
            EXIT FOR
          END IF
        NEXT i
      END IF
    END IF

    GR.RENDER
  WEND
UNTIL game_end

' ---------------------------------------------------------
' End of game: update score
IF game_end = 1 THEN hits = 24
last_score = 24 - hits
IF last_score > high_score THEN high_score = last_score

GR.HIDE text
GR.TEXT.DRAW z, _
  " Lives:" + FORMAT$("%%", lives) + _
  "  Last Score:" + FORMAT$("%%", last_score) + _
  "  High Score:" + FORMAT$("%%", high_score), 0, xsh - 8

' Flash the ball
FOR i = 1 TO 3
  GR.HIDE Ball
  GR.RENDER
  SLEEP 125
  GR.SHOW Ball
  GR.RENDER
  SLEEP 125
NEXT i

GR.TEXT.DRAW z, "Tap the screen", sw / 12, sh / 2
GR.TEXT.DRAW z, "to start new game.", sw / 12, sh / 2 + it_size * 1.5
GR.RENDER

' Wait for tap and release to restart
DO
  GR.TOUCH touched, nx, ny
  SLEEP 10
UNTIL touched
DO
  GR.TOUCH t, b, b
  SLEEP 10
UNTIL NOT t

GR.CLS
UNDIM T1[]
UNDIM T2[]
UNDIM T3[]
GOTO restart

END

' ---------------------------------------------------------
instructions:
  DIM line$[20]
  i = 0
  INCR i : line$[i] = " "
  INCR i : line$[i] = " "
  INCR i : line$[i] = "*** INSTRUCTIONS *** "
  INCR i : line$[i] = " "
  INCR i : line$[i] = "The ball will move only while "
  INCR i : line$[i] = "touching the screen."
  INCR i : line$[i] = " "
  INCR i : line$[i] = "The speed and direction of the"
  INCR i : line$[i] = "paddle strike affects the movement"
  INCR i : line$[i] = "of the ball."
  INCR i : line$[i] = " "
  INCR i : line$[i] = "The game score is the number of"
  INCR i : line$[i] = "bricks remaining after escaping."
  INCR i : line$[i] = " "
  INCR i : line$[i] = "[back key] to exit"
  INCR i : line$[i] = "Start game by tapping screen now."
  line_count = i

  it_size = sh / 30
  it_space = sh / 90
  GR.COLOR 255, 255, 255, 255, 2
  GR.TEXT.ALIGN 2
  GR.TEXT.SIZE it_size
  y = it_space + it_size
  x = sw / 2

  FOR k = 1 TO line_count
    GR.TEXT.DRAW z, line$[k], x, y
    y = y + it_space + it_size
  NEXT k

  GR.RENDER

  DO
    GR.TOUCH touched, nx, ny
    SLEEP 10
  UNTIL touched
  DO
    GR.TOUCH t, b, b
    SLEEP 10
  UNTIL NOT t
  GR.CLS
RETURN

' ---------------------------------------------------------
ON.BACKKEY:
  END
BACKKEY.RESUME
