' This file contains executable examples of
' compiler and interpreter metastatements (#APP, #PKG,
' #VER NUM, #VER STR, #ICO, #PERM, #RES, #DIM ALL, #INCLUDE).

#APP "Basica Meta Demo"
#PKG "com.mougino.basica.metademo"
#VER NUM 100
#VER STR "01.00"
#ICO "icon.png"
#PERM "internet", "camera"
#RES "sprites.png", "theme.ogg"
#DIM ALL

' Verify that metastatements are highlighted cleanly in the editor
' and ignored without syntax errors when running in the interpreter.

LOCAL msg$
msg$ = "All compiler & interpreter metastatements parsed cleanly!"
PRINT msg$

PRINT "Metastatement tests complete!"

END

' The following will never be executed, just check it is highlighted
#INCLUDE "A06_loop iterate exit.bas"
