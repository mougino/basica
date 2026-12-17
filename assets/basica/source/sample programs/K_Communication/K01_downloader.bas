' Program Downloader Demo
' Downloads shared BASIC programs from the online repository
' using GRABURL, DIALOG.SELECT, and BYTE.COPY.

CON.TITLE "Program Downloader"
PRINT "Getting directory list.."

' Set the default base URL and initial path
root$ = "/basic/programs"
base$ = "http://laughton.com" + root$
path$ = "/"

' Load the initial directory listing
GRABURL page$, base$ + path$

' ---------------------------------------------------------
' Main browsing and download loop
DO
  LIST.CREATE S, list
  LIST.ADD list, ".."

  ' Parse anchor links from the directory HTML
  UNDIM a$[]
  SPLIT a$[], page$, "<a href="""
  ARRAY.LEN a$[], n
  FOR i = 5 TO n
    UNDIM w$[]
    SPLIT w$[], a$[i], """>"
    head = LEN(root$ + path$)
    a$[i] = RIGHT$(w$[1], -head)   ' strip /basic/programs/... prefix
  NEXT i
  IF n >= 5 THEN LIST.ADD.ARRAY list, a$[5, n]

  LIST.ADD list, "Quit!"
  LIST.LEN list, s

  DIALOG.SELECT s, list, path$
  IF s = 0 THEN EXIT DO            ' user pressed Back key

  LIST.GET list, s, choose$
  IF choose$ = "Quit!" THEN EXIT DO

  ' Handle ".." (parent directory)
  IF choose$ = ".." THEN
    IF path$ = "/" THEN
      PRINT "Can't go back any more"
      POPUP "Can't go back"
      LIST.CLEAR list
      ITERATE DO
    END IF
    UNDIM result$[]
    SPLIT result$[], path$, "/"
    ARRAY.LEN result$[], l
    PRINT "Going back..."
    DECR l
    path$ = ""
    FOR i = 1 TO l
      path$ = path$ + result$[i] + "/"
    NEXT i
    GRABURL page$, base$ + path$
    LIST.CLEAR list
    ITERATE DO
  END IF

  ' Handle folder selection
  IF IS_IN("/", choose$, 1) > 0 THEN
    path$ = path$ + choose$
    PRINT "DIR chosen = "; choose$
    PRINT "Loading dir "; base$; path$
    PRINT "Please Wait.."
    GRABURL page$, base$ + path$
    LIST.CLEAR list
    ITERATE DO
  END IF

  ' Handle file selection
  PRINT "FILE chosen = "; choose$

  ' Guess destination folder based on extension
  IF IS_IN(".bas", LCASE$(choose$), 1) THEN
    default$ = "basica/source/"
  ELSEIF IS_IN(".db", LCASE$(choose$), 1) THEN
    default$ = "basica/databases/"
  ELSE
    default$ = "basica/data/"
  END IF

  INPUT.LINE "Destination path", dest$, default$
  dest$ = "../../" + dest$

  ' Download the file
  PRINT "Downloading file... "; base$ + path$ + choose$
  POPUP "Downloading file...", 0, 0, 1
  BYTE.OPEN R, f, base$ + path$ + choose$
  BYTE.COPY f, dest$ + choose$
  BYTE.CLOSE f

  PRINT "Download complete!"
  SLEEP 1000
  LIST.CLEAR list
LOOP

PRINT "Quit"
END
