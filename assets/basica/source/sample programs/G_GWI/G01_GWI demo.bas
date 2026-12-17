' Complete demonstration of GWI controls, navigation, themes & charts
#PERM "internet"

' 1. STARTUP, THEME & GLOBAL CHROME
GWI.OPEN
GWI.THEME "light", 1.0
GWI.PALETTE "#2563eb,#059669,#d97706,#e11d48,#7c3aed"

' Create all 4 independent pages once (they stay in memory across tab switches!)
GWI.PAGE pgBasic, "GWI basic controls", "v" + VERSION$()
GWI.PAGE pgInput, "GWI user inputs", "v" + VERSION$()
GWI.PAGE pgAdv,   "GWI advanced controls", "v" + VERSION$()
GWI.PAGE pgTheme, "GWI themes & charts", "v" + VERSION$()

' Global topbar buttons (parentId = 0 -> persistent across all pages)
GWI.BAR.BUTTON btnDrawer, 0, "left",  "menu"
GWI.BAR.BUTTON btnPower,  0, "right", "power"

' Global 4-tab footbar (parentId = 0 -> persistent across all pages)
GWI.FOOT.TAB tabBasic, 0, "home",     "Basic",    1
GWI.FOOT.TAB tabInput, 0, "edit",     "Inputs",   0
GWI.FOOT.TAB tabAdv,   0, "star",     "Advanced", 0
GWI.FOOT.TAB tabTheme, 0, "settings", "Themes",   0

' Populate all 4 pages up front
GOSUB BuildBasicSection
GOSUB BuildInputSection
GOSUB BuildAdvancedSection
GOSUB BuildThemeSection

curTab   = tabBasic
curPanel = pnlBasic
spinVis  = 1
starOn   = 0
owlAdded = 0

' Reveal initial page
GWI.SHOW pgBasic

' 2. MAIN EVENT LOOP
DO
  ev$  = GWI.WAIT$()
  cmd$ = GWI.EV.CMD$(ev$)
  id   = GWI.EV.ID(ev$)
  id$  = GWI.EV.ID$(ev$)
  val$ = GWI.EV.VAL$(ev$)

  ' --- TOPBAR & NAVIGATION ---
  IF cmd$ = "BAR" AND id = btnPower THEN END "Bye!"
  IF cmd$ = "BAR" AND id = btnDrawer THEN GWI.PANEL.SHOW curPanel

  ' Note: panel items pass targetId, so GWI scrolls to the card automatically!
  IF cmd$ = "PANEL" THEN POPUP "Jumped to: " + val$

  IF cmd$ = "TAB" AND id <> curTab THEN
    ARRAY.LOAD tabOrder[], tabBasic, tabInput, tabAdv, tabTheme
    ARRAY.SEARCH tabOrder[], curTab, oldIdx
    ARRAY.SEARCH tabOrder[], id,     newIdx
    IF newIdx > oldIdx THEN mov$ = "left" ELSE mov$ = "right"
    GWI.TRANSITION.ONCE "slide" + mov$, "0.75"

    curTab = id
    GWI.TAB.ACTIVE curTab
    GWI.TOP
    IF curTab = tabBasic THEN
      curPanel = pnlBasic
      GWI.SHOW pgBasic
    ELSEIF curTab = tabInput THEN
      curPanel = pnlInput
      GWI.SHOW pgInput
    ELSEIF curTab = tabAdv THEN
      curPanel = pnlAdv
      GWI.SHOW pgAdv
    ELSEIF curTab = tabTheme THEN
      curPanel = pnlTheme
      GWI.SHOW pgTheme
    END IF
  END IF

  ' --- BUTTON EVENTS ---
  IF cmd$ = "BTN" THEN
    ' Basic section buttons
    IF id = bProgRun THEN
      FOR p = 0 TO 100 STEP 20
        GWI.PROGRESS.SET pbMain, p
        SLEEP 100
      NEXT
    END IF
    IF id = bTblFilter THEN GWI.GET.VAL inTblFood, "TBL_FOOD_FILTER"
    IF id = bTblAdd THEN
      owlAdded = 1
      GWI.TABLE.FILL tblDemo, tblPlus$[]
      GWI.CLEAR.VAL inTblFood
    END IF

    ' Classic Database Listview buttons
    IF id = bDbAdd   THEN GWI.DB.UPSERT lvDb, "T4", "Ship Release", "Package APK", "NEW"
    IF id = bDbFilt  THEN GWI.DB.FILTER lvDb, "ACTIVE"
    IF id = bDbAll   THEN GWI.DB.FILTER lvDb, ""
    IF id = bDbCount THEN GWI.DB.COUNT lvDb, "ROW_TOTAL"
    IF id = bDbSave  THEN GWI.DB.SAVE lvDb, "DEMO_TASKS"
    IF id = bDbLoad  THEN GWI.DB.LOAD lvDb, "DEMO_TASKS"
    IF id = bDbDel   THEN GWI.DB.DELETE lvDb, "T1"
    IF id = bDbClr   THEN GWI.DB.CLEAR lvDb

    ' Advanced Listview buttons
    IF id = bAdvAdd  THEN GWI.DB.UPSERT lvTasks, "T4", "@@star:Ship Release", "Package v" + VERSION$(), "NEW"
    IF id = bAdvFilt THEN GWI.DB.FILTER lvTasks, "ACTIVE"
    IF id = bAdvAll  THEN GWI.DB.FILTER lvTasks, ""

    ' Input section buttons
    IF id = bReadForm   THEN GWI.FORM.REQUEST "ALL_INPUTS"
    IF id = bReadSingle THEN GWI.GET.VAL inClassic, "SINGLE_NAME"
    IF id = bClearNotes THEN GWI.CLEAR.VAL inNotes
    IF id = bGoSearch   THEN GWI.GET.VAL inShelfQ, "SHELF_QUERY"

    ' Advanced section buttons
    IF id = dInfo THEN GWI.DIALOG.INFO "dlg1", "System Information", "GWI engine running smoothly." + CHR$(10) + "Version " + VERSION$() + " active.", "Got it"
    IF id = dSucc THEN GWI.DIALOG.SUCCESS "dlg2", "Export Complete", "All records synchronized without errors.", "Done"
    IF id = dWarn THEN GWI.DIALOG.WARN "dlg3", "Storage Notice", "Local cache is at 85% capacity.", "Acknowledge"
    IF id = dErr  THEN GWI.DIALOG.ERROR "dlg4", "Connection Failed", "Unable to reach remote endpoint.", "Close"
    IF id = dConf THEN GWI.DIALOG.CONFIRM "dlg5", "Confirm Reset", "Reset demo state?", "warning", "Yes, Reset", "Cancel"
    IF id = dInp  THEN GWI.DIALOG.INPUT "dlgInp", "Rename Workspace", "Enter a new workspace title:", "GWI Studio", "edit", "Save", "Cancel"
    IF id = dChk  THEN GWI.DIALOG.CHECK "dlgChk", "Delete Cache?", "Temporary files will be removed.", ">Don't ask me again", "warning", "Delete", "Keep"
    IF id = bToggleSpin THEN
      spinVis = 1 - spinVis
      GWI.VISIBLE sp1, spinVis
    END IF
    IF id = bBusy THEN
      GWI.LOADING 1, "gradient", "Processing request..."
      SLEEP 1500
      GWI.LOADING 0
    END IF
    IF id = bLockCheck THEN GWI.LOCK.SUBMIT lock1
    IF id = bLockClear THEN GWI.LOCK.CLEAR lock1
    IF id = bAudPlay   THEN GWI.MEDIA.PLAY audStream
    IF id = bAudStop   THEN GWI.MEDIA.STOP audStream

    ' Themes & Charts section buttons
    ARRAY.SEARCH thBtns[], id, thIdx
    IF thIdx > 0 THEN GWI.THEME val$, 1.0
    IF id = bScaleUp   THEN GWI.SCALE 1.15
    IF id = bScaleNorm THEN GWI.SCALE 1.0
    IF id = bStyleCustom THEN
      GWI.STYLE "card", "radius", "20"
      GWI.STYLE "button", "weight", "800"
      GWI.TITLE "Styled GWI", "CUSTOM", pgTheme
    END IF
    IF id = bStyleReset THEN
      GWI.RESET.STYLE
      GWI.TITLE "Themes & Charts", "v" + VERSION$(), pgTheme
    END IF
  END IF

  ' --- CONTROL & INTERACTION EVENTS ---
  IF cmd$ = "SLIDER" THEN GWI.PROGRESS.SET pbMain, VAL(val$)
  IF cmd$ = "SELECT" THEN POPUP "Selected: " + val$
  IF cmd$ = "COLOR"  THEN GWI.STYLE "theme", "accent", val$
  IF cmd$ = "IMG"    THEN POPUP "Banner image tapped!"
  IF cmd$ = "COLL"   THEN POPUP "Collapsible: " + val$

  IF cmd$ = "ICON" THEN
    IF id = icStar THEN
      starOn = 1 - starOn
      IF starOn THEN GWI.ICON.SET icStar, "heart" ELSE GWI.ICON.SET icStar, "star"
    END IF
    GWI.DIALOG.INFO "dlgIcon", "Icon Tapped", "Icon ID: " + STR$(id) + CHR$(10) + "Current Glyph: " + val$, "OK"
  END IF

  IF cmd$ = "W11_DLG" THEN
    IF id$ = "dlgInp" THEN
      btn$ = GWI.PART$(val$, 1, "~")
      txt$ = GWI.PART$(val$, 2, "~")
      IF btn$ = "OK" AND txt$ <> "" THEN GWI.TITLE txt$, "v" + VERSION$(), pgAdv
      GWI.SET.VAL dlgStatus, "Dialog Input [" + btn$ + "]: " + txt$
    ELSEIF id$ = "dlgChk" THEN
      btn$ = GWI.PART$(val$, 1, "~")
      chk$ = GWI.PART$(val$, 2, "~")
      GWI.SET.VAL dlgStatus, "Dialog Check [" + btn$ + "], checked=" + chk$
    ELSE
      GWI.SET.VAL dlgStatus, "Dialog [" + id$ + "] closed with: " + val$
    END IF
  END IF

  IF cmd$ = "FORM" THEN
    nm$  = GWI.FORM.GET$(val$, inClassic)
    dep$ = GWI.FORM.GET$(val$, inBig)
    sel$ = GWI.FORM.GET$(val$, selFruit)
    pri$ = GWI.FORM.GET$(val$, rPriority)
    sw$  = GWI.FORM.GET$(val$, swBlue)
    msg$ = "Name: " + nm$ + CHR$(10) + "Deposit: $" + dep$ + CHR$(10) + "Fruit: " + sel$ + CHR$(10) + "Priority: " + pri$ + CHR$(10) + "Switch: " + sw$
    GWI.DIALOG.INFO "dlgFormRes", "Form Snapshot", msg$, "OK"
  END IF

  IF cmd$ = "VAL" THEN
    IF id$ = "TBL_FOOD_FILTER" THEN
      q$ = LCASE$(TRIM$(val$))
      IF owlAdded THEN ARRAY.COPY tblPlus$[], srcTbl$[] ELSE ARRAY.COPY tblBase$[], srcTbl$[]
      IF q$ = "" THEN
        GWI.TABLE.FILL tblDemo, srcTbl$[]
      ELSE
        ARRAY.LEN srcTbl$[], tLen
        LIST.CREATE s, fltList
        LIST.ADD fltList, srcTbl$[1], srcTbl$[2], srcTbl$[3]
        FOR r = 4 TO tLen STEP 3
          IF IS_IN(q$, LCASE$(srcTbl$[r + 1])) > 0 THEN
            LIST.ADD fltList, srcTbl$[r], srcTbl$[r + 1], srcTbl$[r + 2]
          END IF
        NEXT
        ARRAY.DELETE fltArr$[]
        LIST.TOARRAY fltList, fltArr$[]
        LIST.CLEAR fltList
        GWI.TABLE.FILL tblDemo, fltArr$[]
      END IF
    ELSE
      GWI.DIALOG.INFO "dlgValRes", "Async Value (" + id$ + ")", "Returned: " + val$, "OK"
    END IF
  END IF

  IF cmd$ = "LOCK" THEN
    IF val$ = "1-4-7-8-9" THEN
      GWI.LOCK.RESULT lock1, 1
      GWI.SET.VAL lockMsg, "Unlocked! Pattern: " + val$
    ELSE
      GWI.LOCK.RESULT lock1, 0
      GWI.SET.VAL lockMsg, "Wrong pattern (" + val$ + "). Try 1-4-7-8-9."
    END IF
  END IF

  IF cmd$ = "TABLE" THEN
    GWI.DIALOG.INFO "dlgTbl", "Table Row #" + GWI.PART$(val$, 1, "~"), "Row data: " + val$, "OK"
  END IF

  IF cmd$ = "DB_SELECT" THEN
    rId$  = GWI.PART$(val$, 1, "~")
    rTit$ = GWI.PART$(val$, 2, "~")
    rSub$ = GWI.PART$(val$, 3, "~")
    rTag$ = GWI.PART$(val$, 4, "~")
    GWI.DIALOG.INFO "dlgRow", rTit$ + " [" + rTag$ + "]", "ID: " + rId$ + CHR$(10) + "Details: " + rSub$, "OK"
  END IF

  IF cmd$ = "DB_SWIPE" THEN
    act$   = GWI.PART$(val$, 1, "~")
    rowId$ = GWI.PART$(val$, 2, "~")
    title$ = GWI.PART$(val$, 3, "~")
    IF act$ = "Delete" THEN GWI.DB.DELETE lvTasks, rowId$ ELSE POPUP act$ + ": " + title$
  END IF

  IF cmd$ = "DB_SORT" THEN POPUP "Reordered: " + val$

  IF cmd$ = "CHART" THEN
    cIdx$ = GWI.PART$(val$, 1, "~")
    cLbl$ = GWI.PART$(val$, 2, "~")
    cVal$ = GWI.PART$(val$, 3, "~")
    GWI.DIALOG.INFO "dlgChart", "Chart Point", "Chart #" + STR$(id) + CHR$(10) + cLbl$ + " (#" + cIdx$ + ") = " + cVal$, "OK"
  END IF
UNTIL cmd$ = "BAK"
END

' ============================================================================
' SECTION 1: BASIC CONTROLS
' ============================================================================
BuildBasicSection:
' 1.1 Icons
GWI.CARD cIcons, pgBasic, "Icons"
GWI.ICON ,       cIcons, "user",     "user"
GWI.ICON ,       cIcons, "home",     "Home"
GWI.ICON icStar, cIcons, "star",     "Favorite"
GWI.ICON ,       cIcons, "heart",    "heart"
GWI.ICON ,       cIcons, "settings", "settings"
GWI.ICON ,       cIcons, "search",   "search"
GWI.ICON ,       cIcons, "bell",     "bell"
GWI.ICON ,       cIcons, "mail",     "mail"
GWI.ICON ,       cIcons, "trash",    "trash"
GWI.ICON ,       cIcons, "info",     "info"
GWI.ICON ,       cIcons, "phone",    "phone"
GWI.ICON ,       cIcons, "power",    "power"

' 1.2 Buttons & Shelf Layout (3-column equal shelf + 2-column weighted shelf)
GWI.CARD cBtn, pgBasic, "Buttons & Shelf Layout"
GWI.TEXT , cBtn, "Equal 3-column shelf:"
GWI.SHELF shBtns3, cBtn, 3, "stretch"
GWI.BUTTON , shBtns3, "Primary", "b-pri b-sm"
GWI.BUTTON , shBtns3, "Success", "b-green b-sm"
GWI.BUTTON , shBtns3, "Danger",  "b-red b-sm"
GWI.TEXT , cBtn, "Weighted 2-column shelf (2:1):"
GWI.SHELF shBtns2, cBtn, 2, "stretch"
GWI.SHELF.WEIGHTS shBtns2, "2,1"
GWI.BUTTON , shBtns2, "Wide Amber Action", "b-amber b-sm"
GWI.BUTTON , shBtns2, "Outline",           "b-sec b-sm b-round"

' 1.3 Slider & Progress Bar
GWI.CARD cSli, pgBasic, "Slider & Progress Bar"
GWI.SLIDER , cSli, "Completion Level", 0, 100, 5, 45, 1
GWI.PROGRESS pbMain, cSli, "Live Progress", 45, "b-green"
GWI.BUTTON bProgRun, cSli, "Animate 0% -> 100%", "b-pri b-sm"

' 1.4 Checkbox, Radio & Flip Switch
GWI.CARD cChk, pgBasic, "Checkbox, Radio & Flip Switch"
GWI.RADIOS rPriority, cChk, "Low,Medium,High"
GWI.CHECK , cChk, "Accept Terms & Conditions", 1
GWI.SWITCH swBlue, cChk, "Glossy Blue Switch", 1, "glossy-blue"
GWI.SWITCH , cChk, "Soft Green Switch", 0, "soft-green"

' 1.5 Array-Fed Table & Collapsible
GWI.CARD cTbl, pgBasic, "Array-Fed Table & Collapsible"
ARRAY.DELETE tblBase$[]
ARRAY.LOAD tblBase$[], _
  ">Animal", ">Food", ">Nemesis", _
  "Dog",     "Bone",  "Cat", _
  "Cat",     "Mouse", "Dog", _
  "Fish",    "Worm",  "Cat"
ARRAY.DELETE tblPlus$[]
ARRAY.LOAD tblPlus$[], _
  ">Animal", ">Food", ">Nemesis", _
  "Dog",     "Bone",  "Cat", _
  "Cat",     "Mouse", "Dog", _
  "Fish",    "Worm",  "Cat", _
  "Owl",     "Mouse", "Hawk"
owlAdded = 0
GWI.TABLE tblDemo, cTbl, 3, tblBase$[], 1
GWI.COLLAPSIBLE colTblOpts, cTbl, "Table Actions", 0
GWI.SHELF shTblFlt, colTblOpts, 2, "bottom"
GWI.SHELF.WEIGHTS shTblFlt, "3,1"
GWI.INPUT.X inTblFood, shTblFlt, "Filter by food", "text", "e.g. Mouse, Bone...", "clear", "", "search"
GWI.BUTTON bTblFilter, shTblFlt, "Filter", "b-sec"
GWI.BUTTON bTblAdd, colTblOpts, "Add Owl Row", "b-pri b-sm"

' 1.6 Classic Database Listview
GWI.CARD cDb, pgBasic, "Database Listview"
GWI.LISTVIEW lvDb, cDb
GWI.DB.UPSERT lvDb, "T1", "Design UI",    "Build HTML bridge",     "DONE"
GWI.DB.UPSERT lvDb, "T2", "Write Manual", "Document GWI.* calls",  "ACTIVE"
GWI.DB.UPSERT lvDb, "T3", "Test Dialogs", "Verify W11 modals",     "TODO"
GWI.BUTTON bDbAdd,   cDb, "Add/Update Row", "b-green b-sm"
GWI.BUTTON bDbFilt,  cDb, "Filter ACTIVE",  "b-sec b-sm"
GWI.BUTTON bDbAll,   cDb, "Show All",       "b-sec b-sm"
GWI.BUTTON bDbCount, cDb, "Count Rows",     "b-sec b-sm"
GWI.BUTTON bDbSave,  cDb, "Save Local",     "b-pri b-sm"
GWI.BUTTON bDbLoad,  cDb, "Load Local",     "b-pri b-sm"
GWI.BUTTON bDbDel,   cDb, "Delete T1",      "b-red b-sm"
GWI.BUTTON bDbClr,   cDb, "Clear List",     "b-gray b-sm"

' 1.7 Advanced Listview (Icons, Thumbnails, Dividers, Sortable & Swipeable)
GWI.CARD cList, pgBasic, "Advanced Listview (Swipe, Drag & Icons)"
GWI.LISTVIEW lvTasks, cList
GWI.LISTVIEW.MODE lvTasks, "sortable,swipe"
GWI.DB.SWIPE lvTasks, "Done", "Delete"
GWI.DB.UPSERT lvTasks, "T3", "@@bell:Test Dialogs",   "Verify W11 modals",     "TODO"
GWI.DB.UPSERT lvTasks, "T2", "@@mail:Write Manual",   "Document GWI.* calls",  "ACTIVE"
GWI.DB.UPSERT lvTasks, "T1", "@h-anim.png:Design UI", "Build HTML bridge",     "DONE"
GWI.DB.UPSERT lvTasks, "D1", ">Project Tasks",        "",                      ""
GWI.BUTTON bAdvAdd,  cList, "Add Row",       "b-green b-sm"
GWI.BUTTON bAdvFilt, cList, "Filter ACTIVE", "b-sec b-sm"
GWI.BUTTON bAdvAll,  cList, "Show All",      "b-sec b-sm"

' Page-scoped side drawer with targetId auto-scroll
GWI.PANEL pnlBasic, pgBasic, "left", "Basic Controls", "Jump to demo card"
GWI.PANEL.ITEM , pnlBasic, "star",     "Icons",                    1, cIcons
GWI.PANEL.ITEM , pnlBasic, "check",    "Buttons & Shelf Layout",   0, cBtn
GWI.PANEL.ITEM , pnlBasic, "settings", "Slider & Progress Bar",    0, cSli
GWI.PANEL.ITEM , pnlBasic, "plus",     "Checkbox, Radio & Switch", 0, cChk
GWI.PANEL.ITEM , pnlBasic, "menu",     "Array-Fed Table",          0, cTbl
GWI.PANEL.ITEM , pnlBasic, "mail",     "Database Listview",        0, cDb
GWI.PANEL.ITEM , pnlBasic, "bell",     "Advanced Listview",        0, cList
RETURN

' ============================================================================
' SECTION 2: USER INPUT CONTROLS
' ============================================================================
BuildInputSection:
' 2.1 Input Line, Input Box & Shelf Row
GWI.CARD cInText, pgInput, "Input Line, Box & Shelf"
GWI.INPUT inClassic, cInText, "Classic Input Line", "text", "Enter full name"
GWI.SHELF shSearch, cInText, 2, "bottom"
GWI.SHELF.WEIGHTS shSearch, "3,1"
GWI.INPUT.X inShelfQ, shSearch, "Inline Search Shelf", "text", "Keyword...", "icon-left", "search", ""
GWI.BUTTON bGoSearch, shSearch, "Go", "b-pri"
GWI.INPUT inNotes, cInText, "Multi-line Input Box", "textarea", "Write multi-line notes..."
GWI.BUTTON bClearNotes, cInText, "Clear Notes", "b-gray b-sm"

' 2.2 Selectbox & Filter/Search Inputs
GWI.CARD cInSel, pgInput, "Selectbox & Filter Inputs"
GWI.SELECT selFruit, cInSel, "Selectbox (Custom Dropdown)", "#Choose a fruit...,Apple,Banana,Cherry,>Grape,Orange"
GWI.INPUT.X , cInSel, "Clearable Search Input", "text", "Type to filter...", "clear", "", "search"
GWI.INPUT.X , cInSel, "Pill Style Input", "text", "Pill search...", "pill", "", ""

' 2.3 Specialized Inputs (Date, Time, Phone, OTP, Password, Styled Numbers)
GWI.CARD cInSpec, pgInput, "Specialized Inputs"
GWI.SHELF shDT, cInSpec, 2, "bottom"
GWI.INPUT , shDT, "Date Picker", "date", "MM/DD/YYYY"
GWI.INPUT , shDT, "Clock Picker", "time", "12:30 AM"
GWI.INPUT.X , cInSpec, "International Phone", "phone-flag", "(555) 123-4567", "classic", "US", ""
GWI.INPUT.X , cInSpec, "6-Digit Verification PIN", "otp", "", "classic", "6", ""
GWI.INPUT , cInSpec, "Password with Toggle", "password", "Enter password"
GWI.INPUT.X , cInSpec, "Outline Rate", "number", "5.25", "outline", "", "%"
GWI.INPUT.X , cInSpec, "Soft Budget", "number", "1500", "soft", "$", ""
GWI.INPUT.X inBig, cInSpec, "Big Deposit", "number", "25000", "big", "$", "USD"
GWI.BUTTON bReadForm,   cInSpec, "Read All Form Values", "b-pri"
GWI.BUTTON bReadSingle, cInSpec, "Read Name Only",       "b-sec"

GWI.PANEL pnlInput, pgInput, "left", "User Input Controls", "Jump to demo card"
GWI.PANEL.ITEM , pnlInput, "edit", "Text Line, Box & Shelf", 1, cInText
GWI.PANEL.ITEM , pnlInput, "menu", "Selectbox & Search",     0, cInSel
GWI.PANEL.ITEM , pnlInput, "lock", "Specialized Inputs",     0, cInSpec
RETURN

' ============================================================================
' SECTION 3: ADVANCED CONTROLS
' ============================================================================
BuildAdvancedSection:
' 3.1 Color Picker & Clickable Image
GWI.CARD cAdvCol, pgAdv, "Color Picker & Image"
GWI.COLOR , cAdvCol, "Live Theme Accent Color", "#2563EB"
GWI.IMAGE , cAdvCol, "h-anim.png", 1

' 3.2 All Dialogs (Info, Success, Warning, Error, Confirm, Input, Checkbox)
GWI.CARD cAdvDlg, pgAdv, "Modal Dialogs"
GWI.TEXT dlgStatus, cAdvDlg, "Tap any button to open a modal dialog:"
GWI.BUTTON dInfo, cAdvDlg, "Info",         "b-pri b-sm"
GWI.BUTTON dSucc, cAdvDlg, "Success",      "b-green b-sm"
GWI.BUTTON dWarn, cAdvDlg, "Warning",      "b-amber b-sm"
GWI.BUTTON dErr,  cAdvDlg, "Error",        "b-red b-sm"
GWI.BUTTON dConf, cAdvDlg, "Confirm",      "b-sec b-sm b-round"
GWI.BUTTON dInp,  cAdvDlg, "Dialog Input", "b-pri b-sm"
GWI.BUTTON dChk,  cAdvDlg, "Dialog Check", "b-amber b-sm"

' 3.3 All 10 Spinner Kinds & Busy Overlay
GWI.CARD cAdvSpin, pgAdv, "All 10 Spinner Kinds & Busy Overlay"
GWI.SPINNER sp1, cAdvSpin, "ring",     "1. ring"
GWI.SPINNER ,    cAdvSpin, "dots",     "2. dots"
GWI.SPINNER ,    cAdvSpin, "bars",     "3. bars"
GWI.SPINNER ,    cAdvSpin, "dotring",  "4. dotring"
GWI.SPINNER ,    cAdvSpin, "dashed",   "5. dashed"
GWI.SPINNER ,    cAdvSpin, "spokes",   "6. spokes"
GWI.SPINNER ,    cAdvSpin, "bubbles",  "7. bubbles"
GWI.SPINNER ,    cAdvSpin, "vdots",    "8. vdots"
GWI.SPINNER ,    cAdvSpin, "disc",     "9. disc"
GWI.SPINNER ,    cAdvSpin, "gradient", "10. gradient"
GWI.BUTTON bToggleSpin, cAdvSpin, "Toggle Ring Spinner",    "b-sec b-sm"
GWI.BUTTON bBusy,       cAdvSpin, "Show 1.5s Busy Overlay", "b-amber b-sm"

' 3.4 Pattern Lock
GWI.CARD cAdvLock, pgAdv, "Pattern Lock (Draw: 1-4-7-8-9)"
GWI.LOCK lock1, cAdvLock, 3
GWI.TEXT lockMsg, cAdvLock, "Drag across dots OR tap one by one, then tap Check Pattern."
GWI.BUTTON bLockCheck, cAdvLock, "Check Pattern", "b-pri b-sm"
GWI.BUTTON bLockClear, cAdvLock, "Reset Lock",    "b-gray b-sm"

' 3.5 Audio & Video
GWI.CARD cAdvMed, pgAdv, "Audio & Video Players"
GWI.AUDIO audStream, cAdvMed, "https://amp.cesnet.cz:8443/z-cro1.ogg", 1
GWI.SHELF shAud, cAdvMed, 2, "stretch"
GWI.BUTTON bAudPlay, shAud, "Play Stream", "b-green b-sm"
GWI.BUTTON bAudStop, shAud, "Stop Stream", "b-red b-sm"
GWI.VIDEO , cAdvMed, _
  "https://test-videos.co.uk/vids/bigbuckbunny/mp4/h264/720/Big_Buck_Bunny_720_10s_2MB.mp4", _
  "https://peach.blender.org/wp-content/uploads/bbb-splash.png", 1

GWI.PANEL pnlAdv, pgAdv, "left", "Advanced Controls", "Jump to demo card"
GWI.PANEL.ITEM , pnlAdv, "star",    "Color Picker & Image", 1, cAdvCol
GWI.PANEL.ITEM , pnlAdv, "info",    "All Dialog Types",     0, cAdvDlg
GWI.PANEL.ITEM , pnlAdv, "refresh", "All 10 Spinner Kinds", 0, cAdvSpin
GWI.PANEL.ITEM , pnlAdv, "lock",    "Pattern Lock",         0, cAdvLock
GWI.PANEL.ITEM , pnlAdv, "bell",    "Audio & Video",        0, cAdvMed
RETURN

' ============================================================================
' SECTION 4: THEMES & SVG CHARTS
' ============================================================================
BuildThemeSection:
' 4.1 All 13 Themes, Scaling & Dynamic Styling
GWI.CARD cThemes, pgTheme, "Themes, Scaling & Custom Styling"
DIM thBtns[13]
GWI.BUTTON thBtns[1],  cThemes, "light",        "b-sec b-sm"
GWI.BUTTON thBtns[2],  cThemes, "dark",         "b-gray b-sm"
GWI.BUTTON thBtns[3],  cThemes, "ocean",        "b-sec b-sm"
GWI.BUTTON thBtns[4],  cThemes, "forest",       "b-sec b-sm"
GWI.BUTTON thBtns[5],  cThemes, "sunset",       "b-sec b-sm"
GWI.BUTTON thBtns[6],  cThemes, "pcompat",      "b-sec b-sm"
GWI.BUTTON thBtns[7],  cThemes, "white",        "b-sec b-sm"
GWI.BUTTON thBtns[8],  cThemes, "blue1",        "b-sec b-sm"
GWI.BUTTON thBtns[9],  cThemes, "blue2",        "b-sec b-sm"
GWI.BUTTON thBtns[10], cThemes, "mediumblue",   "b-sec b-sm"
GWI.BUTTON thBtns[11], cThemes, "purple",       "b-sec b-sm"
GWI.BUTTON thBtns[12], cThemes, "mediumpurple", "b-sec b-sm"
GWI.BUTTON thBtns[13], cThemes, "blugreen",     "b-sec b-sm"
GWI.BUTTON bScaleUp,     cThemes, "Scale 1.15x",  "b-pri b-sm"
GWI.BUTTON bScaleNorm,   cThemes, "Scale 1.0x",   "b-sec b-sm"
GWI.BUTTON bStyleCustom, cThemes, "Custom Style", "b-amber b-sm"
GWI.BUTTON bStyleReset,  cThemes, "Reset Style",  "b-gray b-sm"

' 4.2 Interactive SVG Charts
GWI.CARD cCharts, pgTheme, "Interactive SVG Charts"
GWI.CHART.PIE  , cCharts, "Basic,HTML,CSS,SVG", "40,30,20,10", 180
GWI.CHART.BAR  , cCharts, "Q1,Q2,Q3,Q4", "120,190,150,240", 180
GWI.CHART.LINE , cCharts, "Mon,Tue,Wed,Thu,Fri", "12,18,15,24,22", 180, "#059669", 1

GWI.PANEL pnlTheme, pgTheme, "left", "Themes & SVG Charts", "Jump to demo card"
GWI.PANEL.ITEM , pnlTheme, "settings", "13 Built-in Themes",     1, cThemes
GWI.PANEL.ITEM , pnlTheme, "star",     "Interactive SVG Charts", 0, cCharts
RETURN
