' This file contains an executable example of
' MENU.* console menu commands and ON.MENUTAP events.

PRINT "Console Menu Test"
debug$ = ",$stop"

finish = 0
menuSelected = 0
Item1a = 0

CON.TITLE "Menu Test", "white", "Green", "sans", 2
main_menu$ = "~Main Menu,Item 1,Item 2,~disabled item,Quit" + debug$
MENU.SET main_menu$

DO
  menuSelected = 0
  DO                   ' wait for a menu selection
    SLEEP 100
  UNTIL menuSelected
UNTIL finish           ' user quits from menu

PRINT "Done"
END

' ---------------------------------------------------------
do_Menu:               ' process menu tap
  MENU.GET label$, m
  PRINT "Tapped: "; label$, m
  IF m = 0 THEN
    GOSUB Reset        ' tapped outside of menu
    menuSelected = 1
    RETURN
  END IF

  SELECT CASE label$
    CASE "Item 1"
      MENU.SET "~Exclusive,Item 1-a,Item 1-b" + debug$
      IF Item1a = 1 THEN MENU.DISABLE 2 ELSE MENU.DISABLE 3
      MENU.SHOW

    CASE "Item 2"
      MENU.SET "~Non-Exclusive,Item 2-a,Item 2-b" + debug$
      MENU.SHOW

    CASE "Item 1-a"
      Item1a = 1
      GOSUB Reset

    CASE "Item 1-b"
      Item1a = 0
      GOSUB Reset

    CASE "Item 2-a", "Item 2-b"
      GOSUB Reset

    CASE "Quit"
      finish = 1
  END SELECT

  menuSelected = 1
RETURN

Reset:                 ' restore main menu
  MENU.SET main_menu$
RETURN

' ---------------------------------------------------------
ON.MENUTAP:
  GOSUB do_Menu
MENUTAP.RESUME
