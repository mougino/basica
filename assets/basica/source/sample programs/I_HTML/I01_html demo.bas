' HTML Demo
' Demonstrates HTML.OPEN, HTML.LOAD.URL, HTML.LOAD.STRING,
' HTML.GET.DATALINK, and handling BAK:, LNK:, ERR:, DAT:, FOR:, and DNL: events.

' Open the HTML view and load htmldemo1.html
HTML.OPEN
HTML.LOAD.URL "htmldemo1.html"

' ---------------------------------------------------------
' Monitor user actions from the WebView
DO
  DO
    HTML.GET.DATALINK data$
    IF data$ = "" THEN SLEEP 20
  UNTIL data$ <> ""

  PRINT "data$ = "; data$
  type$ = LEFT$(data$, 4)
  data$ = MID$(data$, 5)

  SELECT CASE type$
    ' Back Key pressed: go back in browser history if possible, else exit
    CASE "BAK:"
      PRINT "BAK: Received > " + data$
      IF data$ = "1" THEN
        HTML.GO.BACK
      ELSE
        HTML.CLOSE
        END
      END IF

    ' A hyperlink was clicked
    CASE "LNK:"
      PRINT "LNK: Received > " + data$
      HTML.LOAD.URL data$
      PRINT "LNK Forwarded ";
      IF RIGHT$(data$, 7) = "sign_in" THEN PRINT "(with 'FORM')" ELSE PRINT ""

    ' An error occurred
    CASE "ERR:"
      PRINT "ERR: Received > " + data$

    ' User data returned via Basic.dataLink(...)
    CASE "DAT:"
      PRINT "DAT: Received > " + data$

      IF data$ = "Exit" THEN
        PRINT "User ended demo."
        HTML.CLOSE
        END
      END IF

      IF data$ = "Speech" THEN
        HTML.CLOSE          ' close HTML while running speech recognition
        STT.LISTEN
        STT.RESULTS theList

        LIST.GET theList, 1, theText$
        theText$ = "You said: " + theText$
        PRINT theText$

        ' Save speech result so htmldemo1.html can display it on reload
        TEXT.OPEN W, fv, "speech.js"
        TEXT.WRITELN fv, "document.write('" + theText$ + "');"
        TEXT.CLOSE fv

        HTML.OPEN
        HTML.LOAD.URL "htmldemo1.html"
      END IF

    ' Form data returned (exits the HTML view)
    CASE "FOR:"
      PRINT "FOR: Received > " + data$
      PRINT "End of Program"
      END

    ' Download requested
    CASE "DNL:"
      PRINT "DNL: Received > " + data$
      UNDIM p$[]
      SPLIT p$[], data$, "/"
      ARRAY.LEN p$[], l
      fn$ = p$[l]
      PRINT "     Downloading "; fn$
      HTML.LOAD.STRING "<html>Starting download of " + fn$ + "<br>2.8 mb<br>Please Be Patient..</html>"
      BYTE.OPEN R, f, data$
      BYTE.COPY f, fn$
      BYTE.CLOSE f
      PRINT "     Downloaded."
      PRINT "End of Program"
      END

    CASE ELSE
      PRINT "Unexpected data type: ", type$ + data$
      END
  END SELECT
LOOP
