' This file contains executable examples of
' CON.* console styling, layout, and system bar commands.

CON.TITLE "CON.* Test Suite", "white", "blue", "sans", 2
CON.SUBTITLE "Testing console & bars", "cyan"

CON.COLORS "white", "black", "navy"
CON.FONT.SIZE 16
CON.FONT.TYPE "monospace"
CON.SHOW.LINES 1, "teal"
CON.SHOW.EMPTY 1

CLS
PRINT "=== CON.* Test Suite ==="
PRINT

CON.SCREEN cols, rows
PRINT "Visible screen: "; cols; " cols x "; rows; " rows"

CON.LINE.COUNT cnt
PRINT "Current line count: "; cnt

CON.LINE.TEXT 1, firstLine$
PRINT "Line 1 text: "; firstLine$

PRINT.AT 7, 1; ">>> Written via PRINT.AT at row 7, col 1 <<<"
PRINT
PRINT "Tap anywhere on the console, or wait 2s..."
SLEEP 2000

CON.TAPPED tRow, tCol, tWord$, isLong
PRINT "Last tap -> Row:"; tRow; " Col:"; tCol; " Word:["; tWord$; "] Long:"; isLong
PRINT

PRINT "Testing system bar visibility..."
SLEEP 1000

PRINT "Hiding Status Bar..."
CON.HIDE_STATUSBAR 1
SLEEP 1500
CON.HIDE_STATUSBAR 0

PRINT "Hiding Navigation Bar..."
CON.HIDE_NAVBAR 1
SLEEP 1500
CON.HIDE_NAVBAR 0

PRINT "Hiding Title Bar..."
CON.HIDE_TITLE 1
SLEEP 1500
CON.HIDE_TITLE 0

PRINT "Enabling Immersive Mode..."
CON.IMMERSIVE 1
SLEEP 2000
CON.IMMERSIVE 0

CON.GOTO 1
SLEEP 800
CON.GOTO -1

PRINT
PRINT "CON.* tests completed!"
END
