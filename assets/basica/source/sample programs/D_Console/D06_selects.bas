' This file contains an executable example of
' the SELECT family of full-screen dialogs and DIALOG.SET.

DIALOG.SET "title_align center"

ARRAY.LOAD c$[], "blue", "green", "red", "pink", "orange", "purple", "black"
ARRAY.LOAD a$[], "left", "center", "right"
ARRAY.LOAD f$[], "monospace", "serif", "sans-serif"
ARRAY.LOAD s$[], _
  "", _
  "Con.Select", _
  "Select.Multi", _
  "Select.File", _
  "Select.MultiFile", _
  "window_BG", _
  "highColor", _
  "title_align", _
  "title_font", _
  "text_Align", _
  "Quit", _
  "", _
  "____Results____ ", _
  "", _        ' row 14 is output
  ""

ia = 2 : xa = 1 : out = 14
c = 0 : h = 0 : f = 0

DO
  CON.SELECT rc, s$[], "Tap line for Demo", ""
  SELECT CASE rc
    CASE 2  ' Select
      CON.SELECT choice, c$[], "Select", ""
      IF choice > 0 THEN c$ = c$[choice] ELSE c$ = ""
      s$[out] = c$

    CASE 3  ' Select.Multi
      UNDIM m$[]
      ARRAY.COPY c$[], m$[]
      SELECT.MULTI m, m$[]
      m$ = ""
      FOR i = 1 TO m
        m$ += m$[i] + ","
      NEXT i
      s$[out] = m$

    CASE 4  ' Select.File
      p$ = ""
      SELECT.FILE selFile, p$
      s$[out] = p$

    CASE 5  ' Select.MultiFile
      UNDIM m$[]
      SELECT.MULTIFILE m, p$, m$[]
      m$ = ""
      FOR i = 1 TO m
        m$ += m$[i] + " "
      NEXT i
      s$[out] = m$

    CASE 6  ' window_BG
      INCR c : IF c > 7 THEN c = 1
      DIALOG.SET "window_BG " + c$[c]

    CASE 7  ' highColor
      INCR h : IF h > 6 THEN h = 1
      DIALOG.SET "highColor " + c$[h]

    CASE 8  ' title_align
      INCR ia : IF ia > 3 THEN ia = 1
      DIALOG.SET "title_align " + a$[ia]

    CASE 9  ' title_font
      INCR f : IF f > 3 THEN f = 1
      DIALOG.SET "title_font " + f$[f]

    CASE 10 ' text_align
      INCR xa : IF xa > 3 THEN xa = 1
      DIALOG.SET "text_align " + a$[xa]

    CASE 11 ' Quit
      rc = 0
  END SELECT
UNTIL rc = 0

END
