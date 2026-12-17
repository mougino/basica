' HTML File Editor Demo
' Lists *.html files in the data directory using FILE.DIR,
' lets the user pick one with DIALOG.SELECT, opens it with GRABFILE,
' edits it via TEXT.INPUT, and saves the result to <filename>.edited.

' Get directory listing and filter for *.html files
FILE.DIR "", dlist$[], "/"
LIST.CREATE S, filtered
ARRAY.LEN dlist$[], last

FOR i = 1 TO last
  IF LCASE$(RIGHT$(dlist$[i], 5)) = ".html" THEN
    LIST.ADD filtered, dlist$[i]
  END IF
NEXT i

LIST.LEN filtered, last
IF last < 1 THEN
  PRINT "Aborted, no *.html files found."
  END
END IF

DIALOG.SELECT f, filtered, "Select a File"
IF f = 0 THEN
  PRINT "Aborted."
  END
END IF
LIST.GET filtered, f, fn$

' Load file contents into data$
data$ = ""
GRABFILE data$, fn$

' Open full-screen text editor
TEXT.INPUT data1$, data$, "Editing " + fn$
IF data1$ = data$ THEN
  PRINT "No changes made."
  END
END IF

' Write the edited text to a new file
fn$ = fn$ + ".edited"
TEXT.OPEN W, f, fn$
TEXT.WRITELN f, data1$
TEXT.CLOSE f
PRINT "Your edits were saved to "; fn$

END
