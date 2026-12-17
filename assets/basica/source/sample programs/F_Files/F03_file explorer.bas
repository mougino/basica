' File System Explorer Demo
' Explore the file system on an Android device using FILE.DIR and SELECT.
'
' - Entries ending with "(d)" are directories; tap one to open it.
' - Tap ".." at the top to move up one directory level.
' - Press the BACK key to exit.
' - Starts in FILE.ROOT ("<base-drive>/basica/data/") and allows navigating
'   up to two levels above the data directory.

path$ = ""

DO
  ' Get the directory listing for path$
  UNDIM d1$[]
  FILE.DIR path$, d1$[]
  ARRAY.LEN d1$[], length

  ' Copy the listing and prepend the ".." entry
  UNDIM d2$[]
  DIM d2$[length + 1]
  d2$[1] = ".."
  FOR i = 1 TO length
    d2$[i + 1] = d1$[i]
  NEXT i

  ' Present the list and get the user's choice
  SELECT s, d2$[], ""
  IF s = 0 THEN END

  ' If a directory entry was selected, append it to path$
  IF s > 1 THEN
    n = IS_IN("(d)", d2$[s])
    IF n <> 0 THEN
      dname$ = LEFT$(d2$[s], n - 1)
      path$ = path$ + dname$ + "/"
    END IF
    ITERATE DO
  END IF

  ' Otherwise ".." was selected: move up one directory level
  IF path$ = "../../" THEN POPUP "Not Allowed !"  ' stay within scoped storage
  IF path$ = "../" THEN path$ = "../../"          ' allow up to two levels above data
  IF path$ = "" THEN path$ = "../"                ' allow one level above data
  IF path$ = "../" OR path$ = "../../" THEN ITERATE DO

  ' Split longer paths by "/" and drop the last directory
  UNDIM p$[]
  SPLIT p$[], path$, "/"
  ARRAY.LEN p$[], length

  path$ = ""
  FOR i = 1 TO length - 1
    path$ = path$ + p$[i] + "/"
  NEXT i
LOOP
