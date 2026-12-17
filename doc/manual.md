<!------------------------------------------------------------------------------->
# basica
basica is a modern IDE (Integrated Development Environment) + interpreter + compiler of the Basic language for Android.
It is based on RFO BASIC! and its fork hBasic, with many improvements.

*This manual is based on basica version 01.00.*

**KeyWord Quick Finder:**
[&#9398;](#a) [&#9399;](#b) [&#9400;](#c) [&#9401;](#d) [&#9402;](#e) [&#9403;](#f) [&#9404;](#g) [&#9405;](#h) [&#9406;](#i) [&#9407;](#j) [&#9408;](#k) [&#9409;](#l) [&#9410;](#m) [&#9411;](#n) [&#9412;](#o) [&#9413;](#p) [&#9415;](#r) [&#9416;](#s) [&#9417;](#t) [&#9418;](#u) [&#9419;](#v) [&#9420;](#w) [&#9423;](#z)

## Dogmata

1. the syntax should be as close to other BASIC dialects as possible
  * especially Visual Basic (VB6) PowerBasic and FreeBasic (QBasic), which have a large coders base
  * e.g. usual comment character `'`, usual line continuation character `_`
  * e.g. usual binary operators `AND`, `OR`, `NOT`
  * e.g. usual typical commands like `OPEN file$ FOR Mode Access AS #fileNum`
2. the command names should always indicate the order of the parameters
  * e.g. `GR.TEXT.DRAW grObjId, text$, drawX, drawY ' GR->grObjId ; TEXT->text$ ; DRAW->draw coordinates`
  * e.g. `FILE.SIZE file$, size` or `FILE.EXISTS file$, exists`
  * e.g. `ARRAY.LEN arr[], len` or `LIST.LEN listId, len`
  * e.g. `IS_IN(sub$, main$) ' "IS sub$ IN main$ ?"` ([IS_IN](#is_in-function) is a refactor of [INSTR](#instr-function), which also remains available)
3. all interrupt labels and their corresponding resume commands should be consistant
 * e.g. `ON.BACKKEY`/`BACKKEY.RESUME`, `ON.BTREADREADY`/`BTREADREADY.RESUME`
 * e.g. `ON.GRTOUCH`/`GRTOUCH.RESUME`, `ON.KEYPRESS`/`KEYPRESS.RESUME`
4. indices and failure codes should always be consistent
 * i.e. indices always start at 1 (array dim, list id, obj id, etc.)
 * and failure code is always 0 (e.g. cannot open a file, load a resource, etc.)
5. the power (and the responsibility) of basica should be given to the user at all time (when pressing Run or Compile):
  * sensitive commands need a `#PERM` (permission) metastatement in order to work
  * resources must be kept in the App internal space, see [Working with resources](#working-with-resources)
  * resources must be called with their exact filename case ("myPic.JPG" <> "Mypic.jpg") <!-- http://stackoverflow.com/a/5407535 -->
6. graphical components (GUI) should be easily accessible via a dedicated API:
 * basica should natively support the [GW library](https://mougino.pages-perso.free.fr/gw.html) (an enhanced version)
 * all basica GUI components (dialogs, controls) should respect material design
7. basica APKs (compiled by users) should be as self-contained as possible
 * i.e. basica APKs should not make a mess by creating a lot of "sdcard/myAPKs/..." folders like RFO BASIC! does
 * i.e. HTML and SQL resources should be transparently accessed (R/W) without the need to be on SD

**See also:**
* [Differences with RFO BASIC!](#differences-with-rfo-basic)
* [Differences with VB6, PB, FB](#differences-with-vb6-pb-fb)
* [Credits](#credits)

<!------------------------------------------------------------------------------->
# Credits
The author would like to thank Paul Laughton who created RFO BASIC! that paved the way to basica.
The author would also like to thank Charlie III from Texas who modernized the author's GW lib, that ultimately became basica GWI (Graphical Widgets Interface).
The author acknowledges the tremendous help brought by Gemini in creating all basica modern features.
Finally, thanks to jMarc and the many contributors at the RFO BASIC! forum.

<!------------------------------------------------------------------------------->
# Command summary
The following is a list of the commands built into basica and separated into 18 groups of related commands, which can assist with identifying the best command for the task at hand.  Some commands may appear in more than one group.

* [Array, List, Stack and Bundle](#array-list-stack-and-bundle)
* [Communication Control](#communication-control)
* [Console Commands](#console-commands)
* [Debugging and Error Control](#debugging-and-error-control)
* [File Commands](#file-commands)
* [Flow Control](#flow-control)
* [Graphic Commands](#graphic-commands)
* [GWI Commands](#gwi-commands)
* [HTML Commands](#html-commands)
* [Input Commands](#input-commands)
* [Memory Management](#memory-management)
* [Numeric Operations](#numeric-operations)
* [Operating System](#operating-system)
* [Sound Commands](#sound-commands)
* [SQL Commands](#sql-commands)
* [String Operations](#string-operations)
* [Time Commands](#time-commands)
* [Misc Operations](#misc-operations)

**See also:**
* [Format and typefaces](#format-and-typefaces)
* [Keyword Reference](#keyword-reference)

<!------------------------------------------------------------------------------->
# Working with resources
In accordance with Dogma 5 and Dogma 7, `basica` keeps all application resources (images, sounds, fonts, HTML/CSS/JS files, databases, and text assets) self-contained inside the app's private workspace—avoiding clutter on shared `/sdcard` folders.

## Where resources live
* **In the `basica` IDE:** Place your resource files inside the app's `data/` folder (accessible via the `basica` file manager or `FILE.ROOT`).
* **In a compiled standalone APK:** Use the [#RES](#res-metastatement) metastatement at the top of your `.bas` program to bundle files or entire subfolders from `data/` directly into your APK:
  ```vb
  #RES "logo.png", "sounds/click.ogg", "ui/"
  ```

## Transparent access in IDE and APK
When your program loads a resource using a relative path (for example `"logo.png"` or `"sounds/click.ogg"`), `basica` automatically resolves it:
1. From the `data/` directory when running inside the `basica` editor.
2. From the embedded APK assets when running as a compiled standalone APK—including transparent read/write support for HTML and SQLite resources (Dogma 7).

## Case sensitivity
Android's internal asset filesystem is **strictly case-sensitive** (Dogma 5). Always match exact uppercase and lowercase characters in filenames and directory names: `"myPic.JPG"` and `"Mypic.jpg"` are treated as two different files.

**See also:**
* [Paths explained](#paths-explained)
* [#RES](#res-metastatement)
* [Dogmata](#dogmata)

<!------------------------------------------------------------------------------->
# Paths explained
`basica` supports both **relative paths** (recommended for self-contained apps) and **absolute filesystem paths** across all file, graphic, sound, and HTML/GWI commands.

## 1. Relative paths (default `data/` space)
Any path that does **not** start with a forward slash `/` is resolved relative to `basica`'s active data root directory (returned by [FILE.ROOT](#fileroot-statement)).
* `"notes.txt"` refers to `data/notes.txt` inside the IDE, or the bundled resource in a compiled APK.
* `"levels/level1.json"` refers to `data/levels/level1.json`.
* `"../source/myProg.bas"` navigates one level up from `data/` into the `source/` folder when running in the IDE.

## 2. Absolute paths & shared storage
Paths starting with `/` (such as `"/sdcard/Download/report.csv"`) address the Android filesystem directly. Accessing shared external storage in a compiled APK requires `#PERM "read external storage"` and/or `#PERM "write external storage"` (Dogma 5).

## 3. URLs
In commands that accept network locations—such as [OPEN](#open-statement), [GRABFILE](#grabfile-statement), [FILE.COPY](#filecopy-statement), [GWI.IMAGE](#gwiimage-statement), [GWI.AUDIO](#gwiaudio-statement), and [GWI.VIDEO](#gwivideo-statement)—a path starting with `"http://"` or `"https://"` fetches the resource over the network (requires `#PERM "internet"` in a compiled APK).

**See also:**
* [Working with resources](#working-with-resources)
* [FILE.ROOT](#fileroot-statement)
* [CHDIR](#chdir-statement)
* [#PERM](#perm-metastatement)

<!------------------------------------------------------------------------------->
# Pointers
In `basica`, dynamic objects and system resources—such as lists, stacks, bundles, bitmaps, custom fonts, audio tracks, SQLite connections, and GWI pages/widgets—are referenced by **numeric pointers** (handles).

## How pointers work (Dogma 4)
* A pointer is stored in a standard numeric [variable](#variables) (for example `listPtr`, `bmpPtr`, or `btnId`).
* Every valid pointer is a **positive integer starting at `1`** (`1`, `2`, `3`, ...).
* A value of **`0`** always indicates failure or an invalid/unallocated handle (for example when a file or bitmap fails to load).

## Storing pointers inside structures
Because pointers are plain double-precision numbers, you can store them inside numeric arrays, [lists](#list-structure), [stacks](#stack-structure), or [bundles](#bundle-structure) to build nested data structures (such as a list of bundles or an array of GWI button handles).

**See also:**
* [Variables](#variables)
* [List Structure](#list-structure)
* [Bundle Structure](#bundle-structure)
* [Dogmata](#dogmata)

<!------------------------------------------------------------------------------->
# Numeric expressions
A numeric expression is any combination of numeric constants, numeric [variables](#variables), array elements, numeric [functions](#functions), and operators that evaluates to a 64-bit floating-point number.

## Arithmetic operators
* `^` : exponentiation (`2 ^ 3` = `8`)
* `-`, `+` : unary negation / identity (`-x`, `+x`)
* `*`, `/` : multiplication and floating-point division (`7 / 2` = `3.5`)
* `\` : integral division — divides the two numbers and truncates the fractional part of the result toward zero (`7 \ 2` = `3`, `-7 \ 2` = `-3`)
* `+`, `-` : addition and subtraction

## Relational operators
Relational operators compare two numeric values (or two string values) and return `1` when true or `0` when false:
* `=` : equal to
* `<>` or `><` : not equal to
* `<` : less than
* `>` : greater than
* `<=` or `=<` : less than or equal to
* `>=` or `=>` : greater than or equal to

## Logical operators
Logical operators treat `0` as **false** and any non-zero value as **true**, returning `1` or `0`:
* `NOT` : logical negation (`NOT 0` = `1`)
* `AND` : logical conjunction
* `OR` : logical disjunction

## Operator precedence
Expressions are evaluated from highest precedence to lowest (use parentheses `(...)` to override):
1. Parentheses `(...)` and function calls
2. Exponentiation `^`
3. Unary `-`, `+`
4. Multiplication `*`, division `/`, integral division `\`
5. Addition `+`, subtraction `-`
6. Relational operators `=`, `<>`, `<`, `>`, `<=`, `>=`
7. `NOT`
8. `AND`
9. `OR`

**See also:**
* [Numeric Operations](#numeric-operations)
* [Variables](#variables)
* [Subscripts and Segments](#subscripts-and-segments)

<!------------------------------------------------------------------------------->
# String encoding
In `basica`, strings are sequences of 16-bit characters in memory, while files and network streams store raw bytes. Specifying the proper character encoding (charset) ensures accented letters, symbols, and binary payloads are read and written accurately.

## Supported charsets in `OPEN ... FOR TEXT`
When opening a text file with [OPEN](#open-statement), you can specify `CHR = charSet$` using any of the following encodings:
* `"UTF-16"` *(default)*: 16-bit Unicode with Byte Order Mark (BOM).
* `"UTF-8"`: compact variable-width Unicode encoding (recommended for modern cross-platform text files, JSON, and HTML).
* `"UTF-16BE"` / `"UTF-16LE"`: big-endian or little-endian 16-bit Unicode without BOM.
* `"US-ASCII"`: 7-bit ASCII characters (`0`–`127`).
* `"ISO-8859-1"`: 8-bit Western European single-byte encoding (`0`–`255`), matching `BINARY` mode byte values.

## Binary strings vs. UTF-8 text
* In `BINARY` file mode ([GET$](#get-statement-1), [PUT$](#put-statement-1)) and raw [GRABFILE](#grabfile-statement) (`unicode_flag = 0`), each character in the string maps 1-to-1 to a raw byte (`0`–`255`) using `ISO-8859-1`.
* To convert strings between encodings or Base64/URL/Hex representations in memory, use [ENCODE$](#encode) and [DECODE$](#decode).

**See also:**
* [OPEN](#open-statement)
* [Text Files](#text-files)
* [Binary Files](#binary-files)
* [Variables](#variables)

<!------------------------------------------------------------------------------->
# List of metastatements
basica metastatements start with a dash `#` followed by a keyword. They allow to control the compiler and interpreter behavior rather than executing logic in the program itself.

* [#APP](#app-metastatement)
* [#DIM ALL](#dim-all-metastatement)
* [#ICO](#ico-metastatement)
* [#INCLUDE](#include-metastatement)
* [#PERM](#perm-metastatement)
* [#PKG](#pkg-metastatement)
* [#RES](#res-metastatement)
* [#VER NUM](#ver-num-metastatement)
* [#VER STR](#ver-str-metastatement)

Back to [Command summary](#command-summary)

<!------------------------------------------------------------------------------->
# Operating System
The following functions manipulate specific Android OS features (sensors, vibrate, notification etc.):

* [APP.BROADCAST](#app-broadcast)
* [APP.START](#app-start)
* [BACKGROUND](#background)
* [BACKGROUND.RESUME](#background-resume)
* [BROWSE](#browse)
* [CLIPBOARD.GET](#clipboard-get)
* [CLIPBOARD.PUT](#clipboard-put)
* [DEVICE](#device)
* [DEVICE.LANGUAGE](#device-language)
* [DEVICE.LOCALE](#device-locale)
* [GPS.ACCURACY](#gps-accuracy)
* [GPS.ALTITUDE](#gps-altitude)
* [GPS.BEARING](#gps-bearing)
* [GPS.CLOSE](#gps-close)
* [GPS.LATITUDE](#gps-latitude)
* [GPS.LOCATION](#gps-location)
* [GPS.LONGITUDE](#gps-longitude)
* [GPS.OPEN](#gps-open)
* [GPS.PROVIDER](#gps-provider)
* [GPS.SATELLITES](#gps-satellites)
* [GPS.SPEED](#gps-speed)
* [GPS.STATUS](#gps-status)
* [GPS.TIME](#gps-time)
* [HEADSET](#headset)
* [HOME](#home)
* [KB.HIDE](#kb-hide)
* [KB.SHOW](#kb-show)
* [KB.SHOWING](#kb-showing)
* [KB.TOGGLE](#kb-toggle)
* [KBTOGGLE.RESUME](#kbtoggle-resume)
* [MYPHONENUMBER](#myphonenumber)
* [NOTIFY](#notify)
* [ON.BACKGROUND](#on-background)
* [ON.KBTOGGLE](#on-kbtoggle)
* [PHONE.CALL](#phone-call)
* [PHONE.DIAL](#phone-dial)
* [PHONE.INFO](#phone-info)
* [PHONE.RCV.INIT](#phone-rcv-init)
* [PHONE.RCV.NEXT](#phone-rcv-next)
* [POPUP](#popup)
* [PROGRAM.INFO](#program-info)
* [RINGER.GET.MODE](#ringer-get-mode)
* [RINGER.GET.VOLUME](#ringer-get-volume)
* [RINGER.SET.MODE](#ringer-set-mode)
* [RINGER.SET.VOLUME](#ringer-set-volume)
* [SCREEN.INFO](#screen-info)
* [SCREEN.ROTATION](#screen-rotation)
* [SCREEN.SIZE](#screen-size)
* [SENSORS.CLOSE](#sensors-close)
* [SENSORS.LIST](#sensors-list)
* [SENSORS.OPEN](#sensors-open)
* [SENSORS.READ](#sensors-read)
* [STT.LISTEN](#stt-listen)
* [STT.RESULTS](#stt-results)
* [SU.CLOSE](#su-close)
* [SU.OPEN](#su-open)
* [SU.READ.LINE](#su-read-line)
* [SU.READ.READY](#su-read-ready)
* [SU.WRITE](#su-write)
* [SYSTEM.CLOSE](#system-close)
* [SYSTEM.OPEN](#system-open)
* [SYSTEM.READ.LINE](#system-read-line)
* [SYSTEM.READ.READY](#system-read-ready)
* [SYSTEM.WRITE](#system-write)
* [TTS.INIT](#tts-init)
* [TTS.SPEAK](#tts-speak)
* [TTS.SPEAK.TOFILE](#tts-speak-tofile)
* [TTS.STOP](#tts-stop)
* [VIBRATE](#vibrate)
* [VOLKEYS.OFF](#volkeys-off)
* [VOLKEYS.ON](#volkeys-on)
* [WAKELOCK](#wakelock)

Back to [Command summary](#command-summary)

<!------------------------------------------------------------------------------->
# Numeric Operations
The following functions manipulate and manage [numeric](#variable-types) data:
* [ABS](#abs)
* [ACOS](#acos)
* [AND](#and)
* [ARRAY.AVERAGE](#array-average)
* [ARRAY.MAX](#array-max)
* [ARRAY.MIN](#array-min)
* [ARRAY.STDDEV](#array-stddev)
* [ARRAY.SUM](#array-sum)
* [ARRAY.VARIANCE](#array-variance)
* [ASIN](#asin)
* [ATAN](#atan)
* [ATAN2](#atan2)
* [BAND](#band)
* [BIN](#bin-function)
* [BIN$](#bin-function-1)
* [BNOT](#bnot)
* [BOR](#bor)
* [BXOR](#bxor)
* [CBRT](#cbrt)
* [CEIL](#ceil)
* [COS](#cos)
* [COSH](#cosh)
* [EXP](#exp)
* [FLOOR](#floor)
* [FRAC](#frac)
* [HEX](#hex)
* [HEX$](#hex-1)
* [HYPOT](#hypot)
* [INT](#int)
* [INT$](#int-1)
* [LOG](#log)
* [LOG10](#log10)
* [MAX](#max)
* [MIN](#min)
* [MOD](#mod)
* [NOT](#not)
* [OCT](#oct)
* [OCT$](#oct-1)
* [OR](#or)
* [PI](#pi)
* [POW](#pow)
* [RND](#rnd)
* [ROUND](#round)
* [SGN](#sgn)
* [SHIFT](#shift)
* [SIN](#sin)
* [SINH](#sinh)
* [SQR](#sqr)
* [TAN](#tan)
* [TODEGREES](#todegrees)
* [TORADIANS](#toradians)
* [VAL](#val)

Back to [Command summary](#command-summary)

<!------------------------------------------------------------------------------->
# Input Commands
The following functions can be used to gather input data:
* [COMMAND$](#command)
* [DIALOG.MESSAGE](#dialog-message)
* [DIALOG.SELECT](#dialog-select)
* [GR.BOUNDED.TOUCH](#gr-bounded-touch)
* [GR.BOUNDED.TOUCH2](#gr-bounded-touch2)
* [GR.TOUCH](#gr-touch)
* [GR.TOUCH2](#gr-touch2)
* [GW.ACTION$](#gw-action)
* [GW.ADD.DIALOG.INPUT](#gw-add-dialog-input)
* [GW.ADD.INPUTBOX](#gw-add-inputbox)
* [GW.ADD.INPUTCOLOR](#gw-add-inputcolor)
* [GW.ADD.INPUTDATETIME](#gw-add-inputdatetime)
* [GW.ADD.INPUTDATE](#gw-add-inputdate)
* [GW.ADD.INPUTEMAIL](#gw-add-inputemail)
* [GW.ADD.INPUTLINE](#gw-add-inputline)
* [GW.ADD.INPUTLIST](#gw-add-inputlist)
* [GW.ADD.INPUTMONTH](#gw-add-inputmonth)
* [GW.ADD.INPUTNUMBER](#gw-add-inputnumber)
* [GW.ADD.INPUTPASSWORD](#gw-add-inputpassword)
* [GW.ADD.INPUTTEL](#gw-add-inputtel)
* [GW.ADD.INPUTTIME](#gw-add-inputtime)
* [GW.ADD.INPUTURL](#gw-add-inputurl)
* [GW.ADD.INPUTWEEK](#gw-add-inputweek)
* [GW.ADD.LISTENER](#gw-add-listener)
* [GW.WAIT.ACTION$](#gw-wait-action)
* [HTML.GET.DATALINK](#html-get-datalink)
* [INKEY$](#inkey)
* [INPUT](#input-statement)
* [INPUT.INT](#inputint-statement)
* [INPUT.NUM](#inputnum-statement)
* [INPUT.PASS](#inputpass-statement)
* [INPUT.TEXT](#inputtext-statement)
* [INPUT.BOX](#inputbox-statement)
* [INPUT.LINE](#inputline-statement)
* [ON.BACKKEY](#on-backkey) and [BACKKEY.RESUME](#backkey-resume)
* [ON.CONTOUCH](#on-contouch) and [CONTOUCH.RESUME](#contouch-resume)
* [ON.GRTOUCH](#on-grtouch) and [GRTOUCH.RESUME](#grtouch-resume)
* [ON.KBTOGGLE](#on-kbtoggle) and [KBTOGGLE.RESUME](#kbtoggle-resume)
* [ON.KEYPRESS](#on-keypress) and [KEYPRESS.RESUME](#keypress-resume)
* [ON.MENUKEY](#on-menukey) and [MENUKEY.RESUME](#menukey-resume)

Back to [Command summary](#command-summary)

<!------------------------------------------------------------------------------->
# HTML Commands
The HTML mode is one of basica's four display modes, along with the [console](#console-commands), [graphic](#graphic-commands) and [GWI](#gwi-commands) modes.

basica's HTML mode provides an Android Webview as a canvas, allowing you to render HTML/JavaScript code and interact with it.

The following functions can be used to access the HTML interface:
* [HTML.CLEAR.CACHE](#html-clear-cache)
* [HTML.CLEAR.HISTORY](#html-clear-history)
* [HTML.CLOSE](#html-close)
* [HTML.GET.DATALINK](#html-get-datalink)
* [HTML.GO.BACK](#html-go-back)
* [HTML.GO.FORWARD](#html-go-forward)
* [HTML.LOAD.STRING](#html-load-string)
* [HTML.LOAD.URL](#html-load-url)
* [HTML.OPEN](#html-open)
* [HTML.ORIENTATION](#html-orientation)
* [HTML.POST](#html-post)

**See also:**
* [Console Commands](#console-commands)
* [Graphic Commands](#graphic-commands)
* [HTML Commands](#html-commands)

Back to [Command summary](#command-summary)

<!------------------------------------------------------------------------------->
# GWI
Welcome to basica's powerful **GWI** (Graphical Widgets Interface). GWI is a native Material Design UI subsystem built directly into `basica`, modernized from the classic GW library with contributions by Charlie III (LastLegion2020). GWI allows you to build multi-page Android interfaces on the fly using clean `GWI.*` BASIC statements—without external `.bas` includes, GUI builders, or cryptic XML properties.

Every GWI page, container, and control is assigned a 1-based numeric handle (`pageId`, `cardId`, `btnId`, etc.) at creation time (Dogma 4), and pages remain alive in memory so user input and scroll state are preserved across page switches.

* **Lifecycle & Pages:** [GWI.OPEN](#gwiopen-statement), [GWI.CLOSE](#gwiclose-statement), [GWI.PAGE](#gwipage-statement), [GWI.PAGE.DELETE](#gwipagedelete-statement), [GWI.SHOW](#gwishow-statement), [GWI.TITLE](#gwititle-statement)
* **Navigation:** [GWI.BAR.BUTTON](#gwibarbutton-statement), [GWI.FOOT.TAB](#gwifoottab-statement), [GWI.FOOTBAR.SHOW](#gwifootbarshow-statement), [GWI.FOOTBAR.CLEAR](#gwifootbarclear-statement), [GWI.TAB.ACTIVE](#gwitabactive-statement), [GWI.PANEL](#gwipanel-statement), [GWI.PANEL.ITEM](#gwipanelitem-statement), [GWI.PANEL.SHOW](#gwipanelshow-statement), [GWI.PANEL.CLOSE](#gwipanelclose-statement)
* **Containers & Layout:** [GWI.CARD](#gwicard-statement), [GWI.CARD.LAYOUT](#gwicardlayout-statement), [GWI.CARD.SIZE](#gwicardsize-statement), [GWI.SHELF](#gwishelf-statement), [GWI.SHELF.WEIGHTS](#gwishelfweights-statement), [GWI.COLLAPSIBLE](#gwicollapsible-statement), [GWI.COLLAPSIBLE.OPEN](#gwicollapsibleopen-statement), [GWI.SCROLL](#gwiscroll-statement), [GWI.TOP](#gwitop-statement)
* **Display & Media:** [GWI.TEXT](#gwitext-statement), [GWI.ICON](#gwiicon-statement), [GWI.ICON.SET](#gwiiconset-statement), [GWI.SPINNER](#gwispinner-statement), [GWI.LOADING](#gwiloading-statement), [GWI.PROGRESS](#gwiprogress-statement), [GWI.PROGRESS.SET](#gwiprogressset-statement), [GWI.IMAGE](#gwiimage-statement), [GWI.AUDIO](#gwiaudio-statement), [GWI.VIDEO](#gwivideo-statement), [GWI.MEDIA.SRC](#gwimediasrc-statement), [GWI.MEDIA.PLAY](#gwimediaplay-statement), [GWI.MEDIA.STOP](#gwimediastop-statement), [GWI.MEDIA.RESET](#gwimediareset-statement)
* **Inputs & Actions:** [GWI.BUTTON](#gwibutton-statement), [GWI.INPUT](#gwiinput-statement), [GWI.INPUT.X](#gwiinputx-statement), [GWI.RADIOS](#gwiradios-statement), [GWI.CHECK](#gwicheck-statement), [GWI.SWITCH](#gwiswitch-statement), [GWI.SLIDER](#gwislider-statement), [GWI.SELECT](#gwiselect-statement), [GWI.SELECT.OPTIONS](#gwiselectoptions-statement), [GWI.COLOR](#gwicolor-statement), [GWI.LOCK](#gwilock-statement), [GWI.LOCK.RESULT](#gwilockresult-statement), [GWI.LOCK.CLEAR](#gwilockclear-statement), [GWI.LOCK.SUBMIT](#gwilocksubmit-statement)
* **Tables, Listviews & Charts:** [GWI.TABLE](#gwitable-statement), [GWI.TABLE.FILL](#gwitablefill-statement), [GWI.LISTVIEW](#gwilistview-statement), [GWI.LISTVIEW.MODE](#gwilistviewmode-statement), [GWI.DB.UPSERT](#gwidbupsert-statement), [GWI.DB.DELETE](#gwidbdelete-statement), [GWI.DB.CLEAR](#gwidbclear-statement), [GWI.DB.FILTER](#gwidbfilter-statement), [GWI.DB.SWIPE](#gwidbswipe-statement), [GWI.DB.SAVE](#gwidbsave-statement), [GWI.DB.LOAD](#gwidbload-statement), [GWI.DB.COUNT](#gwidbcount-statement), [GWI.CHART.PIE](#gwichartpie-statement), [GWI.CHART.BAR](#gwichartbar-statement), [GWI.CHART.LINE](#gwichartline-statement)
* **Dialogs:** [GWI.DIALOG](#gwidialog-statement), [GWI.DIALOG.INFO](#gwidialoginfo-statement), [GWI.DIALOG.SUCCESS](#gwidialogsuccess-statement), [GWI.DIALOG.WARN](#gwidialogwarn-statement), [GWI.DIALOG.ERROR](#gwidialogerror-statement), [GWI.DIALOG.CONFIRM](#gwidialogconfirm-statement), [GWI.DIALOG.INPUT](#gwidialoginput-statement), [GWI.DIALOG.CHECK](#gwidialogcheck-statement)
* **Values, Forms & Events:** [GWI.SET.VAL](#gwisetval-statement), [GWI.CLEAR.VAL](#gwiclearval-statement), [GWI.GET.VAL](#gwigetval-statement), [GWI.GET.RADIO](#gwigetradio-statement), [GWI.GET.CHECK](#gwigetcheck-statement), [GWI.FORM.REQUEST](#gwiformrequest-statement), [GWI.FORM.GET$](#gwiformget-function), [GWI.WAIT$](#gwiwait-function), [GWI.POLL$](#gwipoll-function), [GWI.PART$](#gwipart-function), [GWI.EV.CMD$](#gwievcmd-function), [GWI.EV.ID](#gwievid-function), [GWI.EV.ID$](#gwievid-function-1), [GWI.EV.VAL$](#gwievval-function)
* **Themes, Styling & JS Bridge:** [GWI.THEME](#gwitheme-statement), [GWI.SCALE](#gwiscale-statement), [GWI.PALETTE](#gwipalette-statement), [GWI.STYLE](#gwistyle-statement), [GWI.STYLE.ID](#gwistyleid-statement), [GWI.RESET.STYLE](#gwiresetstyle-statement), [GWI.VISIBLE](#gwivisible-statement), [GWI.TRANSITION](#gwitransition-statement), [GWI.TRANSITION.ONCE](#gwitransitiononce-statement), [GWI.EXEC](#gwiexec-statement), [GWI.DOM$](#gwidom-function)

**See also:**
* [GWI Commands](#gwi-commands)
* [Console Commands](#console-commands)
* [Graphic Commands](#graphic-commands)
* [HTML Commands](#html-commands)

Back to [Command summary](#command-summary)

<!------------------------------------------------------------------------------->
# GWI Commands
[GWI](#gwi) is one of basica's four display modes, along with the [console](#console-commands), [graphic](#graphic-commands) and [HTML](#html-commands) modes. GWI focuses on Graphical Widgets Interface creation, providing a modern Material Design look and feel for Android apps.

The following statements and functions can be used to create and manage [GWI](#gwi) interfaces:
* [GWI.AUDIO](#gwiaudio-statement)
* [GWI.BAR.BUTTON](#gwibarbutton-statement)
* [GWI.BUTTON](#gwibutton-statement)
* [GWI.CARD](#gwicard-statement)
* [GWI.CARD.LAYOUT](#gwicardlayout-statement)
* [GWI.CARD.SIZE](#gwicardsize-statement)
* [GWI.CHART.BAR](#gwichartbar-statement)
* [GWI.CHART.LINE](#gwichartline-statement)
* [GWI.CHART.PIE](#gwichartpie-statement)
* [GWI.CHECK](#gwicheck-statement)
* [GWI.CLEAR.VAL](#gwiclearval-statement)
* [GWI.CLOSE](#gwiclose-statement)
* [GWI.COLLAPSIBLE](#gwicollapsible-statement)
* [GWI.COLLAPSIBLE.OPEN](#gwicollapsibleopen-statement)
* [GWI.COLOR](#gwicolor-statement)
* [GWI.DB.CLEAR](#gwidbclear-statement)
* [GWI.DB.COUNT](#gwidbcount-statement)
* [GWI.DB.DELETE](#gwidbdelete-statement)
* [GWI.DB.FILTER](#gwidbfilter-statement)
* [GWI.DB.LOAD](#gwidbload-statement)
* [GWI.DB.SAVE](#gwidbsave-statement)
* [GWI.DB.SWIPE](#gwidbswipe-statement)
* [GWI.DB.UPSERT](#gwidbupsert-statement)
* [GWI.DIALOG](#gwidialog-statement)
* [GWI.DIALOG.CHECK](#gwidialogcheck-statement)
* [GWI.DIALOG.CONFIRM](#gwidialogconfirm-statement)
* [GWI.DIALOG.ERROR](#gwidialogerror-statement)
* [GWI.DIALOG.INFO](#gwidialoginfo-statement)
* [GWI.DIALOG.INPUT](#gwidialoginput-statement)
* [GWI.DIALOG.SUCCESS](#gwidialogsuccess-statement)
* [GWI.DIALOG.WARN](#gwidialogwarn-statement)
* [GWI.DOM$](#gwidom-function)
* [GWI.EV.CMD$](#gwievcmd-function)
* [GWI.EV.ID](#gwievid-function)
* [GWI.EV.ID$](#gwievid-function-1)
* [GWI.EV.VAL$](#gwievval-function)
* [GWI.EXEC](#gwiexec-statement)
* [GWI.FOOT.TAB](#gwifoottab-statement)
* [GWI.FOOTBAR.CLEAR](#gwifootbarclear-statement)
* [GWI.FOOTBAR.SHOW](#gwifootbarshow-statement)
* [GWI.FORM.GET$](#gwiformget-function)
* [GWI.FORM.REQUEST](#gwiformrequest-statement)
* [GWI.GET.CHECK](#gwigetcheck-statement)
* [GWI.GET.RADIO](#gwigetradio-statement)
* [GWI.GET.VAL](#gwigetval-statement)
* [GWI.ICON](#gwiicon-statement)
* [GWI.ICON.SET](#gwiiconset-statement)
* [GWI.IMAGE](#gwiimage-statement)
* [GWI.INPUT](#gwiinput-statement)
* [GWI.INPUT.X](#gwiinputx-statement)
* [GWI.LISTVIEW](#gwilistview-statement)
* [GWI.LISTVIEW.MODE](#gwilistviewmode-statement)
* [GWI.LOADING](#gwiloading-statement)
* [GWI.LOCK](#gwilock-statement)
* [GWI.LOCK.CLEAR](#gwilockclear-statement)
* [GWI.LOCK.RESULT](#gwilockresult-statement)
* [GWI.LOCK.SUBMIT](#gwilocksubmit-statement)
* [GWI.MEDIA.PLAY](#gwimediaplay-statement)
* [GWI.MEDIA.RESET](#gwimediareset-statement)
* [GWI.MEDIA.SRC](#gwimediasrc-statement)
* [GWI.MEDIA.STOP](#gwimediastop-statement)
* [GWI.OPEN](#gwiopen-statement)
* [GWI.PAGE](#gwipage-statement)
* [GWI.PAGE.DELETE](#gwipagedelete-statement)
* [GWI.PALETTE](#gwipalette-statement)
* [GWI.PANEL](#gwipanel-statement)
* [GWI.PANEL.CLOSE](#gwipanelclose-statement)
* [GWI.PANEL.ITEM](#gwipanelitem-statement)
* [GWI.PANEL.SHOW](#gwipanelshow-statement)
* [GWI.PART$](#gwipart-function)
* [GWI.POLL$](#gwipoll-function)
* [GWI.PROGRESS](#gwiprogress-statement)
* [GWI.PROGRESS.SET](#gwiprogressset-statement)
* [GWI.RADIOS](#gwiradios-statement)
* [GWI.RESET.STYLE](#gwiresetstyle-statement)
* [GWI.SCALE](#gwiscale-statement)
* [GWI.SCROLL](#gwiscroll-statement)
* [GWI.SELECT](#gwiselect-statement)
* [GWI.SELECT.OPTIONS](#gwiselectoptions-statement)
* [GWI.SET.VAL](#gwisetval-statement)
* [GWI.SHELF](#gwishelf-statement)
* [GWI.SHELF.WEIGHTS](#gwishelfweights-statement)
* [GWI.SHOW](#gwishow-statement)
* [GWI.SLIDER](#gwislider-statement)
* [GWI.SPINNER](#gwispinner-statement)
* [GWI.STYLE](#gwistyle-statement)
* [GWI.STYLE.ID](#gwistyleid-statement)
* [GWI.SWITCH](#gwiswitch-statement)
* [GWI.TAB.ACTIVE](#gwitabactive-statement)
* [GWI.TABLE](#gwitable-statement)
* [GWI.TABLE.FILL](#gwitablefill-statement)
* [GWI.TEXT](#gwitext-statement)
* [GWI.THEME](#gwitheme-statement)
* [GWI.TITLE](#gwititle-statement)
* [GWI.TOP](#gwitop-statement)
* [GWI.TRANSITION](#gwitransition-statement)
* [GWI.TRANSITION.ONCE](#gwitransitiononce-statement)
* [GWI.VIDEO](#gwivideo-statement)
* [GWI.VISIBLE](#gwivisible-statement)
* [GWI.WAIT$](#gwiwait-function)

**See also:**
* [GWI](#gwi)
* [Console Commands](#console-commands)
* [Graphic Commands](#graphic-commands)
* [HTML Commands](#html-commands)

Back to [Command summary](#command-summary)

<!------------------------------------------------------------------------------->
# Bitmaps
In Android OS, and in basica [graphic mode](#graphic-commands), an image is called a "**bitmap**", although any kind of picture can be loaded as a "bitmap" (not only .bmp files). For example: .jpg, .png (with transparency), .gif, etc. can be loaded as a bitmap (note that animated gifs are not supported, only the first frame will be loaded).

Some bitmaps are said **immutable** (a simpler word is "read-only"). This is typically the case when you load a bitmap from a file with the [GR.BITMAP.LOAD](#gr-bitmap-load) command: the pointer points to an immutable bitmap, i.e. you cannot draw on the resulting bitmap.

On the other hand, basica allows you to create blank "bitmaps" (via [GR.BITMAP.CREATE](#gr-bitmap-create)) to be used as a **canvas** and draw into them (via [GR.BITMAP.DRAWINTO.START](#gr-bitmap-drawinto-start) / [GR.BITMAP.DRAWINTO.END](#gr-bitmap-drawinto-end)). Drawing objects into a canvas bitmap is very fast, especially if you draw a big number of objects. This technique can be used if you want to achieve performance, but note that the objects drawn in the canvas bitmap will become immutable themselves, as they will become part of the bitmap - you won't be able to change their individual properties with [GR.MODIFY](#gr-modify) anymore.

Let's take an example:
```vb
GR.OPEN ' open graphic mode
GR.SCREEN w, h ' get screen width and height

PRINT "Drawing 200 colored rectangles directly on screen"
t = TIMER()
FOR i=1 TO 200
  GR.COLOR 255, 256*RND(), 256*RND(), 256*RND() ' alpha=255 (opaque); random RGB
  GR.RECT objId, w*RND(), h*RND(), w*RND(), h*RND() ' draw rectangle at random coordinates on screen
  GR.RENDER ' render graphic screen to show new rectangle
NEXT
t = (TIMER() - t) \ 1000 ' TIMER() is in milliseconds -> round it to seconds
PRINT "Done in "; t; " seconds"

GR.CLS ' clear graphic screen
PRINT "Drawing 200 colored rectangles in a canvas bitmap the size of the screen"
GR.BITMAP.CREATE bmpPtr, w, h ' create canvas bitmap
GR.BITMAP.DRAW objId, bmpPtr, 0, 0 ' put it on the screen
GR.BITMAP.DRAWINTO.START bmpPtr ' start drawing in it
t = TIMER()
FOR i=1 TO 200
  GR.COLOR 255, 256*RND(), 256*RND(), 256*RND() ' exact same code as above
  GR.RECT objId, w*RND(), h*RND(), w*RND(), h*RND()
  GR.RENDER
NEXT
t = (TIMER() - t) \ 1000
GR.BITMAP.DRAWINTO.END
PRINT "Done in "; t; " seconds"
```

Typical result on the above snippet are 22 seconds to draw 200 colored rectangles directly on screen, and only half (11 seconds) if they are drawn in a canvas bitmap, itself drawn on the screen. The more objects you draw, the bigger difference there will be in the results, since each new object on screen slows down the rendering ; while with the [GR.BITMAP.DRAWINTO](#gr-bitmap-drawinto-start) technique there is only one bitmap object on the screen at all time.

If you want to alter (draw on) an image loaded from disk, you need to first load it as a bitmap (immutable), create a canvas bitmap of the same size, draw your first bitmap into it (you can then recycle the first bitmap to free memory), and continue to draw into your canvas bitmap.

The following snippet illustrates this case:

```vb
GR.OPEN ' open graphic mode
myPic$ = "image.png" ' replace with path to an image present on your device
GR.BITMAP.LOAD immutablePtr, myPic$
IF NOT immutablePtr THEN END "Error loading " + myPic$
GR.BITMAP.SIZE immutablePtr, w, h ' get myPic$ dimensions (WxH pixels)
GR.BITMAP.CREATE canvasPtr, w, h ' create a canvas bitmap of the same size
GR.BITMAP.DRAWINTO.START canvasPtr
GR.BITMAP.DRAW objId, immutablePtr, 0, 0 ' draw myPic$ in this canvas
GR.BITMAP.DELETE immutablePtr ' now that we used myPic$ we can recycle it
GR.WIDTH 5 ' set line width to 5 pixels
GR.LINE objId, 0, 0, w, h ' this command and the next one draw a black "X" on top of myPic$
GR.LINE objId, 0, h, w, 0
GR.BITMAP.DRAWINTO.END
GR.BITMAP.DRAW objId, canvasPtr, 0, 0 ' draw the canvas bitmap on screen
GR.RENDER ' render!
DO : SLEEP 1 : UNTIL 0 ' pause until Back key is hit
```

Bitmaps take a lot of internal memory. Loading several bitmaps is usually a bottleneck when developping small games. You need to be very careful to load only the bitmaps needed on screen at a given time, and recycle them as soon as you are done with them, via [GR.BITMAP.DELETE](#gr-bitmap-delete).

The following commands also create internal bitmaps, and should be carefully monitored for the same memory concerns: [GR.BITMAP.CREATE](#gr-bitmap-create) of course, but also [GR.BITMAP.CROP](#gr-bitmap-crop) and [GR.BITMAP.SCALE](#gr-bitmap-scale).

**See also:**
* [Graphic Commands](#graphic-commands)

<!------------------------------------------------------------------------------->
# Graphic Commands
The graphic (GR) mode is one of basica's four display modes, along with the [console](#console-commands), [GWI](#gwi-commands) and [HTML](#html-commands) modes.

basica's graphic mode is similar to a black board. You can draw anything on it: text, images (aka "[bitmaps](#bitmaps)"), and forms (circles, rectangles etc.)
This mode allows you to detect finger-touch on the screen (up to 2 fingers), making it the prefered mode for creating small Android games. The graphic mode also allows you to operate the device camera.

The following functions can be used to operate the graphic mode:
* [FONT.CLEAR](#font-clear)
* [FONT.DELETE](#font-delete)
* [FONT.LOAD](#font-load)
* [GR.ARC](#gr-arc)
* [GR.BITMAP.CREATE](#gr-bitmap-create)
* [GR.BITMAP.CROP](#gr-bitmap-crop)
* [GR.BITMAP.DELETE](#gr-bitmap-delete)
* [GR.BITMAP.DRAW](#gr-bitmap-draw)
* [GR.BITMAP.DRAWINTO.END](#gr-bitmap-drawinto-end)
* [GR.BITMAP.DRAWINTO.START](#gr-bitmap-drawinto-start)
* [GR.BITMAP.FILL](#gr-bitmap-fill)
* [GR.BITMAP.LOAD](#gr-bitmap-load)
* [GR.BITMAP.SAVE](#gr-bitmap-save)
* [GR.BITMAP.SCALE](#gr-bitmap-scale)
* [GR.BITMAP.SIZE](#gr-bitmap-size)
* [GR.BOUNDED.TOUCH](#gr-bounded-touch)
* [GR.BOUNDED.TOUCH2](#gr-bounded-touch2)
* [GR.BRIGHTNESS](#gr-brightness)
* [GR.CAMERA.AUTOSHOOT](#gr-camera-autoshoot)
* [GR.CAMERA.MANUALSHOOT](#gr-camera-manualshoot)
* [GR.CAMERA.SELECT](#gr-camera-select)
* [GR.CAMERA.SHOOT](#gr-camera-shoot)
* [GR.CIRCLE](#gr-circle)
* [GR.CLIP](#gr-clip)
* [GR.CLOSE](#gr-close)
* [GR.CLS](#gr-cls)
* [GR.COLLISION](#gr-collision)
* [GR.COLOR](#gr-color)
* [GR.FRONT](#gr-front)
* [GR.GET.BMPIXEL](#gr-get-bmpixel)
* [GR.GET.PARAMS](#gr-get-params)
* [GR.GET.PIXEL](#gr-get-pixel)
* [GR.GET.POSITION](#gr-get-position)
* [GR.GET.TEXTBOUNDS](#gr-get-textbounds)
* [GR.GET.TYPE](#gr-get-type)
* [GR.GET.VALUE](#gr-get-value)
* [GR.GETDL](#gr-getdl)
* [GR.GROUP](#gr-group)
* [GR.GROUP.GETDL](#gr-group-getdl)
* [GR.GROUP.LIST](#gr-group-list)
* [GR.GROUP.NEWDL](#gr-group-newdl)
* [GR.HIDE](#gr-hide)
* [GR.LINE](#gr-line)
* [GR.MODIFY](#gr-modify)
* [GR.MOVE](#gr-move)
* [GR.NEWDL](#gr-newdl)
* [GR.OPEN](#gr-open)
* [GR.ORIENTATION](#gr-orientation)
* [GR.OVAL](#gr-oval)
* [GR.PAINT.COPY](#gr-paint-copy)
* [GR.PAINT.GET](#gr-paint-get)
* [GR.PAINT.RESET](#gr-paint-reset)
* [GR.POINT](#gr-point)
* [GR.POLY](#gr-poly)
* [GR.RECT](#gr-rect)
* [GR.RENDER](#gr-render)
* [GR.ROTATE.END](#gr-rotate-end)
* [GR.ROTATE.START](#gr-rotate-start)
* [GR.SAVE](#gr-save)
* [GR.SCALE](#gr-scale)
* [GR.SCREEN](#gr-screen)
* [GR.SCREEN.TOBITMAP](#gr-screen-tobitmap)
* [GR.SET.ANTIALIAS](#gr-set-antialias)
* [GR.SET.PIXELS](#gr-set-pixels)
* [GR.SHOW](#gr-show)
* [GR.SHOW.TOGGLE](#gr-show-toggle)
* [GR.STATUSBAR](#gr-statusbar)
* [GR.STATUSBAR.SHOW](#gr-statusbar-show)
* [GR.TEXT.ALIGN](#gr-text-align)
* [GR.TEXT.BOLD](#gr-text-bold)
* [GR.TEXT.DRAW](#gr-text-draw)
* [GR.TEXT.HEIGHT](#gr-text-height)
* [GR.TEXT.ITALIC](#gr-text-italic)
* [GR.TEXT.SETFONT](#gr-text-setfont)
* [GR.TEXT.SIZE](#gr-text-size)
* [GR.TEXT.STRIKE](#gr-text-strike)
* [GR.TEXT.TYPEFACE](#gr-text-typeface)
* [GR.TEXT.UNDERLINE](#gr-text-underline)
* [GR.TEXT.WIDTH](#gr-text-width)
* [GR.TOUCH](#gr-touch)
* [GR.TOUCH2](#gr-touch2)
* [GR.WIDTH](#gr-width)
* [GRTOUCH.RESUME](#grtouch-resume)
* [ON.GRTOUCH](#on-grtouch)

**See also:**
* [Console Commands](#console-commands)
* [GWI Commands](#gwi-commands)
* [HTML Commands](#html-commands)

Back to [Command summary](#command-summary)

<!------------------------------------------------------------------------------->
# Console Commands
The console is the simplest display mode among the four modes offered in basica (the three others being [graphic](#graphic-commands), [GWI](#gwi-commands) and [HTML](#html-commands)).

Like Linux or Windows consoles, basica's console allows to print and input simple text.
basica's console is also highly customizable: font, size, colors, lines, orientation...

The following functions can be used to operate on the console:
* [CLS](#cls)
* [CON.COLORS](#concolors-statement)
* [CON.FONT.SIZE](#confontsize-statement)
* [CON.FONT.TYPE](#confonttype-statement)
* [CON.FRONT](#con-front)
* [CON.HIDE_NAVBAR](#conhide_navbar-statement)
* [CON.HIDE_STATUSBAR](#conhide_statusbar-statement)
* [CON.HIDE_TITLE](#conhide_title-statement)
* [CON.IMMERSIVE](#conimmersive-statement)
* [CON.LINE.COUNT](#con-line-count)
* [CON.LINE.TEXT](#con-line-text)
* [CON.LINE.TOUCHED](#con-line-touched)
* [CON.ORIENTATION](#conorientation-statement)
* [CON.SAVE](#con-save)
* [CON.SELECT](#con-select)
* [CON.SHOW.EMPTY](#conshowempty-statement)
* [CON.SHOW.LINES](#conshowlines-statement)
* [CON.TITLE](#con-title)
* [CONTOUCH.RESUME](#contouch-resume)
* [INPUT](#input-statement)
* [ON.CONTOUCH](#on-contouch)
* [PRINT](#print)

**See also:**
* [Graphic Commands](#graphic-commands)
* [GWI Commands](#gwi-commands)
* [HTML Commands](#html-commands)

Back to [Command summary](#command-summary)

<!------------------------------------------------------------------------------->
# Flow Control
The following functions can be used to manage program execution/flow:

* [CALL](#call)
* [DO/{LOOP} UNTIL](#do)
* [END](#end-disambiguation)
* [EXIT](#exit-disambiguation)
* [FOR/NEXT](#for)
* [FUNCTION/END FUNCTION](#function)
* [GOSUB](#gosub)
* [GOTO](#goto)
* [IF](#if)
* [IF/END IF](#if-end-if-block)
* [#INCLUDE](#include-metastatement)
* [ITERATE](#iterate-disambiguation)
* [ON.BACKGROUND](#on-background) and [BACKGROUND.RESUME](#background-resume)
* [ON.BACKKEY](#on-backkey) and [BACKKEY.RESUME](#backkey-resume)
* [ON.BTREADREADY](#on-btreadready) and [BTREADREADY.RESUME](#btreadready-resume)
* [ON.CONTOUCH](#on-contouch) and [CONTOUCH.RESUME](#contouch-resume)
* [ON.ERROR](#on-error)
* [ON.GRTOUCH](#on-grtouch) and [GRTOUCH.RESUME](#grtouch-resume)
* [ON.KBTOGGLE](#on-kbtoggle) and [KBTOGGLE.RESUME](#kbtoggle-resume)
* [ON.KEYPRESS](#on-keypress) and [KEYPRESS.RESUME](#keypress-resume)
* [ON.LOWMEMORY](#on-lowmemory) and [LOWMEMORY.RESUME](#lowmemory-resume)
* [ON.MENUKEY](#on-menukey) and [MENUKEY.RESUME](#menukey-resume)
* [ON.TIMER](#on-timer) and [TIMER.RESUME](#timer-resume)
* [PROGRAM.INFO](#program-info)
* [RETURN](#gosub)
* [RUN](#run)
* [SELECT CASE](#select-case)
* [SLEEP](#sleep)
* [SUB/END SUB](#sub)
* [WHILE/WEND](#while)

Back to [Command summary](#command-summary)

<!------------------------------------------------------------------------------->
# Debugging and Error Control
The following functions can be used to trap and manage error conditions:
* [DEBUG.DUMP.ARRAY](#debug-dump-array)
* [DEBUG.DUMP.BUNDLE](#debug-dump-bundle)
* [DEBUG.DUMP.LIST](#debug-dump-list)
* [DEBUG.DUMP.SCALARS](#debug-dump-scalars)
* [DEBUG.DUMP.STACK](#debug-dump-stack)
* [DEBUG.ECHO.OFF](#debug-echo-off)
* [DEBUG.ECHO.ON](#debug-echo-on)
* [DEBUG.OFF](#debug-off)
* [DEBUG.ON](#debug-on)
* [DEBUG.PRINT](#debug-print)
* [DEBUG.SHOW](#debug-show)
* [DEBUG.SHOW.ARRAY](#debug-show-array)
* [DEBUG.SHOW.BUNDLE](#debug-show-bundle)
* [DEBUG.SHOW.LIST](#debug-show-list)
* [DEBUG.SHOW.PROGRAM](#debug-show-program)
* [DEBUG.SHOW.SCALARS](#debug-show-scalars)
* [DEBUG.SHOW.STACK](#debug-show-stack)
* [DEBUG.SHOW.WATCH](#debug-show-watch)
* [DEBUG.WATCH](#debug-watch)
* [ERROR$](#error)
* [ON.ERROR](#on-error)
* [ON.LOWMEMORY](#on-lowmemory)

Back to [Command summary](#command-summary)

<!------------------------------------------------------------------------------->
# Format and typefaces
Every basica command is listed alphabetically, as a separate topic. Each entry contains a brief explanation of what the command does, a description of its syntax, clarifying remarks and restrictions, plus examples of use. The examples are designed to be indicative of syntax and usage only.

The syntax section of each entry describes the available options and format each command may use, as follows:
 
* *Italic*:
Indicates areas within commands that you need to fill in with application-specific information, such as variable names, numeric or string values, etc. For example: y = VAL(*string$*)

* UPPERCASE:
Indicates part of the command that must be entered exactly as shown. For example: `FOR BINARY WRITE`

* Braces { }
Indicates the information they enclose is optional. For example: `array[ {start} {,length} ]`

* Vertical bar |
Indicates a choice of two or more options, one of which MUST be used. For example: `OPEN file$ FOR BINARY|TEXT`

* Ellipses ...
Indicates that part of the command can be repeated as many times as required. For example: `DIM array[ n1 {,n2} ... ]`

**See also:**
* [Command summary](#command-summary)
* [Keyword Reference](#keyword-reference)

<!------------------------------------------------------------------------------->
# Keyword Reference
This section contains an alphabetical listing of all of the basica keywords. Each entry goes into specific detail about each command, and is cross-referenced to other relevant commands.

The basica commands can either be metastatements, statements, or functions, according to their syntactic class:

## Metastatements
<!-- TODO: add links for all mentioned keywords below (and remove `` around them like in the rest of the manual) -->
Metastatements are instructions that control the compiler or the interpreter behavior rather than executing logic in the program itself.
Metastatements start with a dash `#` immediately followed by a keyword.

The `#INCLUDE` and `#DIM ALL` metastatements control both the compiler and the interpreter when running from the editor.
All other metastatements only control the compiler and are ignored in editor mode.

When you build a basica program into an APK through `Menu` -&gt; `Code` -&gt; `Compile`, basica needs some properties defined for your app.
These properties are provided via the compiler metastatements: `#APP` (App Name), `#VER STR` / `#VER NUM` (version string and number), `#ICO` (App icon), `#PERM` (permissions), etc.

It is considered good practice to have the metastatements at the very beginning of your program, before any other instruction.
Each metastatement must stand alone in a line, you cannot chain metastatements with a colon (`:`) like for normal statements.

## Statements
Statements are building blocks that make up programs.
They instruct basica to perform specific actions, such as opening a file, setting the date, sending data to an http server, etc.
Statements do not return a value, but often take one or more arguments.
Each statement must appear on a line by itself, or be separated from other program elements with a delimiting colon (`:`) character.
For example:
```vb
A = A + 10 : B$ = "basica"
OPEN "A Long Filename.txt" FOR BINARY READ AS fileNum
Count = 100
```

## Functions
Functions are keywords followed by parentheses '()' between which may be listed zero or more parameters.
These are predefined basica functions, as opposed to user-defined functions.
Function names ending with a dollar '$' return a string value, else they return a numeric value. These values can be used within a more complex expression.
Some functions require the program to pass one or more arguments to them, these arguments being numeric or string, or combinations thereof, depending on the function.
For example:
```vb
v$ = VERSION$()
t = COS(3.1)
sResult$ = STR$(t)
a$ = CHR$(123, 65, 66, 67)
```

<!-- TODO: talk about parameters called by reference? FUNC$(&param) -->

## A
* [ABS](#abs)
* [ACOS](#acos)
* [AND](#and)
* [APP.BROADCAST](#app-broadcast)
* [APP.START](#app-start)
* [APPEND](#open-statement)
* [ARRAY.AVERAGE](#array-average)
* [ARRAY.COPY](#array-copy)
* [ARRAY.DELETE](#array-delete)
* [ARRAY.DIMS](#array-dims)
* [ARRAY.FILL](#array-fill)
* [ARRAY.LEN](#array-len)
* [ARRAY.LOAD](#array-load)
* [ARRAY.MAX](#array-max)
* [ARRAY.MIN](#array-min)
* [ARRAY.REVERSE](#array-reverse)
* [ARRAY.SEARCH](#array-search)
* [ARRAY.SHUFFLE](#array-shuffle)
* [ARRAY.SORT](#array-sort)
* [ARRAY.STDDEV](#array-stddev)
* [ARRAY.SUM](#array-sum)
* [ARRAY.VARIANCE](#array-variance)
* [ASCII](#ascii)
* [ASIN](#asin)
* [ATAN](#atan)
* [ATAN2](#atan2)
* [AUDIO.ISDONE](#audio-isdone)
* [AUDIO.LENGTH](#audio-length)
* [AUDIO.LOAD](#audio-load)
* [AUDIO.LOOP](#audio-loop)
* [AUDIO.PAUSE](#audio-pause)
* [AUDIO.PLAY](#audio-play)
* [AUDIO.POSITION.CURRENT](#audio-position-current)
* [AUDIO.POSITION.SEEK](#audio-position-seek)
* [AUDIO.RECORD.START](#audio-record-start)
* [AUDIO.RECORD.STOP](#audio-record-stop)
* [AUDIO.RELEASE](#audio-release)
* [AUDIO.STOP](#audio-stop)
* [AUDIO.VOLUME](#audio-volume)

## B
* [BACKKEY.RESUME](#backkey-resume)
* [BACKGROUND](#background)
* [BACKGROUND.RESUME](#background-resume)
* [BAND](#band)
* [BEEP](#beep)
* [BIN](#bin-function)
* [BIN$](#bin-function-1)
* [BINARY](#open-statement)
* [BNOT](#bnot)
* [BOR](#bor)
* [BROWSE](#browse)
* [BT.CLOSE](#bt-close)
* [BT.CONNECT](#bt-connect)
* [BT.DEVICE.NAME](#bt-device-name)
* [BT.DISCONNECT](#bt-disconnect)
* [BTREADREADY.RESUME](#btreadready-resume)
* [BT.OPEN](#bt-open)
* [BT.READ.BYTES](#bt-read-bytes)
* [BT.READ.READY](#bt-read-ready)
* [BT.RECONNECT](#bt-reconnect)
* [BT.SET.UUID](#bt-set-uuid)
* [BT.STATUS](#bt-status)
* [BT.WRITE](#bt-write)
* [BUNDLE.CLEAR](#bundle-clear)
* [BUNDLE.CONTAIN](#bundle-contain)
* [BUNDLE.CREATE](#bundle-create)
* [BUNDLE.GET](#bundle-get)
* [BUNDLE.KEYS](#bundle-keys)
* [BUNDLE.PUT](#bundle-put)
* [BUNDLE.REMOVE](#bundle-remove)
* [BUNDLE.TYPE](#bundle-type)
* [BXOR](#bxor)

## C
* [CALL](#call)
* [CBRT](#cbrt)
* [CEIL](#ceil)
* [CHDIR](#chdir-statement)
* [CHR$](#chr)
* [CLIPBOARD.GET](#clipboard-get)
* [CLIPBOARD.PUT](#clipboard-put)
* [CLOSE](#close-statement)
* [CLS](#cls)
* [COMMAND$](#command)
* [CON.COLORS](#concolors-statement)
* [CON.FONT.SIZE](#confontsize-statement)
* [CON.FONT.TYPE](#confonttype-statement)
* [CON.FRONT](#con-front)
* [CON.HIDE_NAVBAR](#conhide_navbar-statement)
* [CON.HIDE_STATUSBAR](#conhide_statusbar-statement)
* [CON.HIDE_TITLE](#conhide_title-statement)
* [CON.IMMERSIVE](#conimmersive-statement)
* [CON.LINE.COUNT](#con-line-count)
* [CON.LINE.TEXT](#con-line-text)
* [CON.LINE.TOUCHED](#con-line-touched)
* [CON.ORIENTATION](#conorientation-statement)
* [CON.SAVE](#con-save)
* [CON.SELECT](#con-select)
* [CON.SHOW.EMPTY](#conshowempty-statement)
* [CON.SHOW.LINES](#conshowlines-statement)
* [CON.TITLE](#con-title)
* [CONTOUCH.RESUME](#contouch-resume)
* [COS](#cos)
* [COSH](#cosh)

## D
* [DEBUG.DUMP.ARRAY](#debug-dump-array)
* [DEBUG.DUMP.BUNDLE](#debug-dump-bundle)
* [DEBUG.DUMP.LIST](#debug-dump-list)
* [DEBUG.DUMP.SCALARS](#debug-dump-scalars)
* [DEBUG.DUMP.STACK](#debug-dump-stack)
* [DEBUG.ECHO.OFF](#debug-echo-off)
* [DEBUG.ECHO.ON](#debug-echo-on)
* [DEBUG.OFF](#debug-off)
* [DEBUG.ON](#debug-on)
* [DEBUG.PRINT](#debug-print)
* [DEBUG.SHOW](#debug-show)
* [DEBUG.SHOW.ARRAY](#debug-show-array)
* [DEBUG.SHOW.BUNDLE](#debug-show-bundle)
* [DEBUG.SHOW.LIST](#debug-show-list)
* [DEBUG.SHOW.PROGRAM](#debug-show-program)
* [DEBUG.SHOW.SCALARS](#debug-show-scalars)
* [DEBUG.SHOW.STACK](#debug-show-stack)
* [DEBUG.SHOW.WATCH](#debug-show-watch)
* [DEBUG.WATCH](#debug-watch)
* [DECODE$](#decode)
* [DECRYPT](#decrypt)
* [DEVICE](#device)
* [DEVICE.LANGUAGE](#device-language)
* [DEVICE.LOCALE](#device-locale)
* [DIALOG.MESSAGE](#dialog-message)
* [DIALOG.SELECT](#dialog-select)
* [#DIM ALL](#dim-all-metastatement)
* [DIM](#dim)
* [DO](#do)

## E
* [ELSE](#if)
* [EMAIL.SEND](#email-send)
* [ENCODE$](#encode)
* [ENCRYPT](#encrypt)
* [END](#end-disambiguation)
* [ENDS_WITH](#ends-with)
* [EOF](#eof-function)
* [ERROR$](#error)
* [EXIT](#exit-disambiguation)
* [EXP](#exp)

## F
* [FILE.COPY](#filecopy-statement)
* [FILE.DELETE](#filedelete-statement)
* [FILE.DIR](#filedir-statement)
* [FILE.EXISTS](#fileexists-statement)
* [FILE.MKDIR](#filemkdir-statement)
* [FILE.RENAME](#filerename-statement)
* [FILE.ROOT](#fileroot-statement)
* [FILE.SIZE](#filesize-statement)
* [FILE.TYPE](#filetype-statement)
* [FLOOR](#floor)
* [FONT.CLEAR](#font-clear)
* [FONT.DELETE](#font-delete)
* [FONT.LOAD](#font-load)
* [FOR](#for)
* [FORMAT$](#format)
* [FORMAT_USING$](#format-using)
* [FRAC](#frac)
* [FTP.CD](#ftp-cd)
* [FTP.CLOSE](#ftp-close)
* [FTP.DELETE](#ftp-delete)
* [FTP.DIR](#ftp-dir)
* [FTP.GET](#ftp-get)
* [FTP.MKDIR](#ftp-mkdir)
* [FTP.OPEN](#ftp-open)
* [FTP.PUT](#ftp-put)
* [FTP.RENAME](#ftp-rename)
* [FTP.RMDIR](#ftp-rmdir)
* [FUNCTION](#function)

## G
* [GET](#get-statement)
* [GET$](#get-statement-1)
* [GLOBAL](#global-statement)
* [GOSUB](#gosub)
* [GOTO](#goto)
* [GPS.ACCURACY](#gps-accuracy)
* [GPS.ALTITUDE](#gps-altitude)
* [GPS.BEARING](#gps-bearing)
* [GPS.CLOSE](#gps-close)
* [GPS.LATITUDE](#gps-latitude)
* [GPS.LOCATION](#gps-location)
* [GPS.LONGITUDE](#gps-longitude)
* [GPS.OPEN](#gps-open)
* [GPS.PROVIDER](#gps-provider)
* [GPS.SATELLITES](#gps-satellites)
* [GPS.SPEED](#gps-speed)
* [GPS.STATUS](#gps-status)
* [GPS.TIME](#gps-time)
* [GR.ARC](#gr-arc)
* [GR.BITMAP.CREATE](#gr-bitmap-create)
* [GR.BITMAP.CROP](#gr-bitmap-crop)
* [GR.BITMAP.DELETE](#gr-bitmap-delete)
* [GR.BITMAP.DRAW](#gr-bitmap-draw)
* [GR.BITMAP.DRAWINTO.END](#gr-bitmap-drawinto-end)
* [GR.BITMAP.DRAWINTO.START](#gr-bitmap-drawinto-start)
* [GR.BITMAP.FILL](#gr-bitmap-fill)
* [GR.BITMAP.LOAD](#gr-bitmap-load)
* [GR.BITMAP.SAVE](#gr-bitmap-save)
* [GR.BITMAP.SCALE](#gr-bitmap-scale)
* [GR.BITMAP.SIZE](#gr-bitmap-size)
* [GR.BOUNDED.TOUCH](#gr-bounded-touch)
* [GR.BOUNDED.TOUCH2](#gr-bounded-touch2)
* [GR.BRIGHTNESS](#gr-brightness)
* [GR.CAMERA.AUTOSHOOT](#gr-camera-autoshoot)
* [GR.CAMERA.MANUALSHOOT](#gr-camera-manualshoot)
* [GR.CAMERA.SELECT](#gr-camera-select)
* [GR.CAMERA.SHOOT](#gr-camera-shoot)
* [GR.CIRCLE](#gr-circle)
* [GR.CLIP](#gr-clip)
* [GR.CLOSE](#gr-close)
* [GR.CLS](#gr-cls)
* [GR.COLLISION](#gr-collision)
* [GR.COLOR](#gr-color)
* [GR.FRONT](#gr-front)
* [GR.GET.BMPIXEL](#gr-get-bmpixel)
* [GR.GET.PARAMS](#gr-get-params)
* [GR.GET.PIXEL](#gr-get-pixel)
* [GR.GET.POSITION](#gr-get-position)
* [GR.GET.TEXTBOUNDS](#gr-get-textbounds)
* [GR.GET.TYPE](#gr-get-type)
* [GR.GET.VALUE](#gr-get-value)
* [GR.GETDL](#gr-getdl)
* [GR.GROUP](#gr-group)
* [GR.GROUP.GETDL](#gr-group-getdl)
* [GR.GROUP.LIST](#gr-group-list)
* [GR.GROUP.NEWDL](#gr-group-newdl)
* [GR.HIDE](#gr-hide)
* [GR.LINE](#gr-line)
* [GR.MODIFY](#gr-modify)
* [GR.MOVE](#gr-move)
* [GR.NEWDL](#gr-newdl)
* [GR.OPEN](#gr-open)
* [GR.ORIENTATION](#gr-orientation)
* [GR.OVAL](#gr-oval)
* [GR.PAINT.COPY](#gr-paint-copy)
* [GR.PAINT.GET](#gr-paint-get)
* [GR.PAINT.RESET](#gr-paint-reset)
* [GR.POINT](#gr-point)
* [GR.POLY](#gr-poly)
* [GR.RECT](#gr-rect)
* [GR.RENDER](#gr-render)
* [GR.ROTATE.END](#gr-rotate-end)
* [GR.ROTATE.START](#gr-rotate-start)
* [GR.SAVE](#gr-save)
* [GR.SCALE](#gr-scale)
* [GR.SCREEN](#gr-screen)
* [GR.SCREEN.TOBITMAP](#gr-screen-tobitmap)
* [GR.SET.ANTIALIAS](#gr-set-antialias)
* [GR.SET.PIXELS](#gr-set-pixels)
* [GR.SHOW](#gr-show)
* [GR.SHOW.TOGGLE](#gr-show-toggle)
* [GR.STATUSBAR](#gr-statusbar)
* [GR.STATUSBAR.SHOW](#gr-statusbar-show)
* [GR.TEXT.ALIGN](#gr-text-align)
* [GR.TEXT.BOLD](#gr-text-bold)
* [GR.TEXT.DRAW](#gr-text-draw)
* [GR.TEXT.HEIGHT](#gr-text-height)
* [GR.TEXT.ITALIC](#gr-text-italic)
* [GR.TEXT.SETFONT](#gr-text-setfont)
* [GR.TEXT.SIZE](#gr-text-size)
* [GR.TEXT.STRIKE](#gr-text-strike)
* [GR.TEXT.TYPEFACE](#gr-text-typeface)
* [GR.TEXT.UNDERLINE](#gr-text-underline)
* [GR.TEXT.WIDTH](#gr-text-width)
* [GR.TOUCH](#gr-touch)
* [GR.TOUCH2](#gr-touch2)
* [GR.WIDTH](#gr-width)
* [GRTOUCH.RESUME](#grtouch-resume)
* [GRABFILE](#grabfile-statement)
* [GRABURL](#graburl)

## H
* [HEADSET](#headset)
* [HEX](#hex)
* [HEX$](#hex-1)
* [HOME](#home)
* [HTML.CLEAR.CACHE](#html-clear-cache)
* [HTML.CLEAR.HISTORY](#html-clear-history)
* [HTML.CLOSE](#html-close)
* [HTML.GET.DATALINK](#html-get-datalink)
* [HTML.GO.BACK](#html-go-back)
* [HTML.GO.FORWARD](#html-go-forward)
* [HTML.LOAD.STRING](#html-load-string)
* [HTML.LOAD.URL](#html-load-url)
* [HTML.OPEN](#html-open)
* [HTML.ORIENTATION](#html-orientation)
* [HTML.POST](#html-post)
* [HTTP.POST](#http-post)
* [HYPOT](#hypot)

## I
* [IF](#if)
* [INCLUDE](#include)
* [INKEY$](#inkey)
* [INPUT](#input-disambiguation)
* [INPUT.BOX](#inputbox-statement)
* [INPUT.INT](#inputint-statement)
* [INPUT.LINE](#inputline-statement)
* [INPUT.NUM](#inputnum-statement)
* [INPUT.PASS](#inputpass-statement)
* [INPUT.TEXT](#inputtext-statement)
* [INSTR](#instr-function)
* [INT](#int)
* [INT$](#int-1)
* [IS_IN](#is_in-function)
* [ISNUMERIC](#isnumeric)
* [ITERATE](#iterate-disambiguation)

## J
* [JOIN](#join)
* [JOIN.ALL](#join-all)

## K
* [KB.HIDE](#kb-hide)
* [KB.SHOW](#kb-show)
* [KB.SHOWING](#kb-showing)
* [KB.TOGGLE](#kb-toggle)
* [KBTOGGLE.RESUME](#kbtoggle-resume)
* [KEYPRESS.RESUME](#keypress-resume)
* [KILL](#kill-statement)

## L
* [LCASE$](#lcase)
* [LEFT$](#left)
* [LEN](#len)
* [LET](#let)
* [LINE INPUT](#line-input)
* [LIST.ADD](#list-add)
* [LIST.ADD.ARRAY](#list-add-array)
* [LIST.ADD.LIST](#list-add-list)
* [LIST.CLEAR](#list-clear)
* [LIST.CREATE](#list-create)
* [LIST.GET](#list-get)
* [LIST.INSERT](#list-insert)
* [LIST.REMOVE](#list-remove)
* [LIST.REPLACE](#list-replace)
* [LIST.SEARCH](#list-search)
* [LIST.LEN](#list-len)
* [LIST.TOARRAY](#list-toarray)
* [LIST.TYPE](#list-type)
* [LOCAL](#local-statement)
* [LOG](#log)
* [LOG10](#log10)
* [LOWMEMORY.RESUME](#lowmemory-resume)
* [LTRIM$](#ltrim)

## M
* [MAX](#max)
* [MENUKEY.RESUME](#menukey-resume)
* [MID$](#mid)
* [MIN](#min)
* [MKDIR](#mkdir-statement)
* [MOD](#mod)
* [MYPHONENUMBER](#myphonenumber)

## N
* [NEXT](#for)
* [NOT](#not)
* [NOTIFY](#notify)

## O
* [OCT](#oct)
* [OCT$](#oct-1)
* [ON.BACKGROUND](#on-background)
* [ON.BACKKEY](#on-backkey)
* [ON.BTREADREADY](#on-btreadready)
* [ON.CONTOUCH](#on-contouch)
* [ON.ERROR](#on-error)
* [ON.GRTOUCH](#on-grtouch)
* [ON.KBTOGGLE](#on-kbtoggle)
* [ON.KEYPRESS](#on-keypress)
* [ON.LOWMEMORY](#on-lowmemory)
* [ON.MENUKEY](#on-menukey)
* [ON.MENUTAP](#onmenutap-interrupt)
* [ON.TIMER](#on-timer)
* [OPEN](#open-statement)
* [OR](#or)

## P
* [PARSE$](#parse-function)
* [PARSECOUNT](#parsecount-function)
* [PERMISSION](#permission-statement)
* [PERMISSION$](#permission-function)
* [PHONE.CALL](#phone-call)
* [PHONE.DIAL](#phone-dial)
* [PHONE.INFO](#phone-info)
* [PHONE.RCV.INIT](#phone-rcv-init)
* [PHONE.RCV.NEXT](#phone-rcv-next)
* [PI](#pi)
* [POPUP](#popup)
* [POW](#pow)
* [PRINT](#print-disambiguation)
* [PROGRAM.INFO](#program-info)
* [PUT](#put-statement)
* [PUT$](#put-statement-1)

## R
* [RANDOMIZE](#randomize)
* [READ](#open-statement)
* [READ.DATA](#read-data)
* [READ.FROM](#read-from)
* [READ.NEXT](#read-next)
* [REDIM](#redim)
* [REM](#rem)
* [REMOVE$](#remove-function)
* [REPLACE$](#replace)
* [RETURN](#return-disambiguation)
* [RIGHT$](#right)
* [RINGER.GET.MODE](#ringer-get-mode)
* [RINGER.GET.VOLUME](#ringer-get-volume)
* [RINGER.SET.MODE](#ringer-set-mode)
* [RINGER.SET.VOLUME](#ringer-set-volume)
* [RND](#rnd)
* [ROUND](#round)
* [RTRIM$](#rtrim)
* [RUN](#run)

## S
* [SCREEN.INFO](#screen-info)
* [SCREEN.ROTATION](#screen-rotation)
* [SCREEN.SIZE](#screen-size)
* [SEEK](seek-disambiguation)
* [SELECT CASE](#select-case)
* [SENSORS.CLOSE](#sensors-close)
* [SENSORS.LIST](#sensors-list)
* [SENSORS.OPEN](#sensors-open)
* [SENSORS.READ](#sensors-read)
* [SETBOF](#setbof-statement)
* [SETEOF](#seteof-statement)
* [SETSOF](#setsof-statement)
* [SGN](#sgn)
* [SHIFT](#shift)
* [SIN](#sin)
* [SINH](#sinh)
* [SLEEP](#sleep)
* [SOCKET.CLIENT.CLOSE](#socket-client-close)
* [SOCKET.CLIENT.CONNECT](#socket-client-connect)
* [SOCKET.CLIENT.READ.FILE](#socket-client-read-file)
* [SOCKET.CLIENT.READ.LINE](#socket-client-read-line)
* [SOCKET.CLIENT.READ.READY](#socket-client-read-ready)
* [SOCKET.CLIENT.SERVER.IP](#socket-client-server-ip)
* [SOCKET.CLIENT.STATUS](#socket-client-status)
* [SOCKET.CLIENT.WRITE.BYTES](#socket-client-write-bytes)
* [SOCKET.CLIENT.WRITE.FILE](#socket-client-write-file)
* [SOCKET.CLIENT.WRITE.LINE](#socket-client-write-line)
* [SOCKET.MYIP](#socket-myip)
* [SOCKET.SERVER.CLIENT.IP](#socket-server-client-ip)
* [SOCKET.SERVER.CLOSE](#socket-server-close)
* [SOCKET.SERVER.CONNECT](#socket-server-connect)
* [SOCKET.SERVER.CREATE](#socket-server-create)
* [SOCKET.SERVER.DISCONNECT](#socket-server-disconnect)
* [SOCKET.SERVER.READ.FILE](#socket-server-read-file)
* [SOCKET.SERVER.READ.LINE](#socket-server-read-line)
* [SOCKET.SERVER.READ.READY](#socket-server-read-ready)
* [SOCKET.SERVER.STATUS](#socket-server-status)
* [SOCKET.SERVER.WRITE.BYTES](#socket-server-write-bytes)
* [SOCKET.SERVER.WRITE.FILE](#socket-server-write-file)
* [SOCKET.SERVER.WRITE.LINE](#socket-server-write-line)
* [SOUNDPOOL.LOAD](#soundpool-load)
* [SOUNDPOOL.OPEN](#soundpool-open)
* [SOUNDPOOL.PAUSE](#soundpool-pause)
* [SOUNDPOOL.PLAY](#soundpool-play)
* [SOUNDPOOL.RELEASE](#soundpool-release)
* [SOUNDPOOL.RESUME](#soundpool-resume)
* [SOUNDPOOL.SETPRIORITY](#soundpool-setpriority)
* [SOUNDPOOL.SETRATE](#soundpool-setrate)
* [SOUNDPOOL.SETVOLUME](#soundpool-setvolume)
* [SOUNDPOOL.STOP](#soundpool-stop)
* [SOUNDPOOL.UNLOAD](#soundpool-unload)
* [SPACE$](#space-function)
* [SPLIT](#split)
* [SPLIT.ALL](#split-all)
* [SQL.CLOSE](#sql-close)
* [SQL.DELETE](#sql-delete)
* [SQL.DROP_TABLE](#sql-drop-table)
* [SQL.EXEC](#sql-exec)
* [SQL.INSERT](#sql-insert)
* [SQL.NEW_TABLE](#sql-new-table)
* [SQL.NEXT](#sql-next)
* [SQL.OPEN](#sql-open)
* [SQL.QUERY](#sql-query)
* [SQL.QUERY.LENGTH](#sql-query-length)
* [SQL.QUERY.POSITION](#sql-query-position)
* [SQL.RAW_QUERY](#sql-raw-query)
* [SQL.UPDATE](#sql-update)
* [SQR](#sqr)
* [STACK.CLEAR](#stack-clear)
* [STACK.CREATE](#stack-create)
* [STACK.ISEMPTY](#stack-isempty)
* [STACK.PEEK](#stack-peek)
* [STACK.POP](#stack-pop)
* [STACK.PUSH](#stack-push)
* [STACK.TYPE](#stack-type)
* [STARTS_WITH](#starts-with)
* [STATIC](#static-statement)
* [STR$](#str)
* [STT.LISTEN](#stt-listen)
* [STT.RESULTS](#stt-results)
* [SU.CLOSE](#su-close)
* [SU.OPEN](#su-open)
* [SU.READ.LINE](#su-read-line)
* [SU.READ.READY](#su-read-ready)
* [SU.WRITE](#su-write)
* [SUB](#sub)
* [SWAP](#swap)
* [SYSTEM.CLOSE](#system-close)
* [SYSTEM.OPEN](#system-open)
* [SYSTEM.READ.LINE](#system-read-line)
* [SYSTEM.READ.READY](#system-read-ready)
* [SYSTEM.WRITE](#system-write)

## T
* [TALLY](#tally-function)
* [TAN](#tan)
* [TEXT](#open-statement)
* [THEN](#if)
* [TIME](#time)
* [TIMER](#timer)
* [TIMER.CLEAR](#timer-clear)
* [TIMER.RESUME](#timer-resume)
* [TIMER.SET](#timer-set)
* [TIMEZONE.GET](#timezone-get)
* [TIMEZONE.LIST](#timezone-list)
* [TIMEZONE.SET](#timezone-set)
* [TODEGREES](#todegrees)
* [TORADIANS](#toradians)
* [TRIM$](#trim)
* [TTS.INIT](#tts-init)
* [TTS.SPEAK](#tts-speak)
* [TTS.SPEAK.TOFILE](#tts-speak-tofile)
* [TTS.STOP](#tts-stop)

## U
* [UBOUND](#ubound)
* [UCASE$](#ucase)
* [UCODE](#ucode)
* [UNDIM](#undim)
* [UNTIL](#do)
* [USING$](#using)

## V
* [VAL](#val)
* [VERSION](#version)
* [VERSION$](#version-1)
* [VIBRATE](#vibrate)
* [VOLKEYS.OFF](#volkeys-off)
* [VOLKEYS.ON](#volkeys-on)

## W
* [WAKELOCK](#wakelock)
* [WEND](#while)
* [WHILE](#while)
* [WIFI.INFO](#wifi-info)
* [WIFI.LOCK](#wifi-lock)
* [WORD$](#word)
* [WRITE](#open-statement)

## Z
* [ZCOUNT](#zcount-statement)
* [ZDIR](#zdir-statement)
* [ZIP](#open-statement)
* [ZREAD](#zread-statement)
* [ZWRITE](#zwrite-statement)

**See also:**
* [Command summary](#command-summary)
* [Format and typefaces](#format-and-typefaces)

<!------------------------------------------------------------------------------->
# Differences with RFO BASIC!
basica is based on the excellent RFO BASIC! for Android, with the goal to remove much of its inconsistencies, and also rename or refactor some commands to follow basica's [dogmata](#dogmata) (especially dogma 1 and dogma 2).

## Changes in interrupts
RFO BASIC! | basica
-----------|-------
ONBACKGROUND/BACKGROUND.RESUME | ON.BACKGROUND/BACKGROUND.RESUME
ONBACKKEY/BACK.RESUME | ON.BACKKEY/BACKKEY.RESUME
ONBTREADREADY/BT.ONREADREADY.RESUME | ON.BTREADREADY/BTREADREADY.RESUME
ONCONSOLETOUCH/CONSOLETOUCH.RESUME | ON.CONTOUCH/CONTOUCH.RESUME
ONERROR | ON.ERROR
ONGRTOUCH/GR.ONGRTOUCH.RESUME | ON.GRTOUCH/GRTOUCH.RESUME
ONKBCHANGE/KB.RESUME | ON.KBTOGGLE/KBTOGGLE.RESUME
ONKEYPRESS/KEY.RESUME | ON.KEYPRESS/KEYPRESS.RESUME
ONLOWMEMORY/LOWMEMORY.RESUME | ON.LOWMEMORY/LOWMEMORY.RESUME
ONMENUKEY/MENUKEY.RESUME | ON.MENUKEY/MENUKEY.RESUME
ONTIMER/TIMER.RESUME | ON.TIMER/TIMER.RESUME

## Changes in flow control
RFO BASIC! | basica
-----------|-------
D_U.BREAK | EXIT DO
D_U.CONTINUE | ITERATE DO
DO/UNTIL | DO/LOOP UNTIL or DO/UNTIL
ELSE IF | ELSEIF or ELSE IF
END IF | ENDIF or END IF
F_N.BREAK | EXIT FOR
F_N.CONTINUE | ITERATE FOR
SW.BEGIN | SELECT CASE
SW.BREAK | **removed** not needed anymore: any `CASE` or `END SELECT` will do
SW.CASE | CASE {IS}
SW.DEFAULT | CASE ELSE
SW.END | END SELECT
W_R.BREAK | EXIT WHILE
W_R.CONTINUE | ITERATE WHILE
WHILE/REPEAT | WHILE/WEND

## Changes in BYTE.* commands
RFO BASIC! | basica
-----------|-------
BYTE.CLOSE *fileNum* | CLOSE {#}*fileNum*
BYTE.COPY *fileNum*, *targetFile$* | **removed**, use FILE.COPY *sourceFile$*, *targetFile$* instead
BYTE.EOF *fileNum*, *isEof* | isEof = EOF ( {#}*fileNum* )
BYTE.OPEN r&#124;w&#124;a, *fileNum*, *file$* | OPEN *file$* FOR BINARY READ&#124;WRITE&#124;APPEND AS {#}*fileNum*
BYTE.POSITION.GET *fileNum*, *position* | position = SEEK ( {#}*fileNum* )
BYTE.POSITION.MARK *fileNum*, *position* | SETBOF&#124;SETSOF {#}*fileNum*, *position*
BYTE.POSITION.SET *fileNum*, *position* | SEEK {#}*fileNum*, *position*
BYTE.READ.BUFFER *fileNum*, *count*, *buffer$* | GET$ {#}*fileNum*, *count*, *buffer$*
BYTE.READ.BYTE *fileNum*, *byte1* {,*byte2*} ... | **removed**, use GET$ {#}*fileNum*, *count*, *buffer$* and read each byte of *buffer$* instead
BYTE.READ.NUMBER *fileNum*, *num1* {,*num2*} ... | GET {#}*fileNum*, *num1* {,*num2*} ...
BYTE.TRUNCATE *fileNum*, *length* | See SETEOF {#}*fileNum* that truncates to the current file pointer
BYTE.WRITE.BUFFER *fileNum*, *buffer$* | PUT$ {#}*fileNum*, *buffer$*
BYTE.WRITE.BYTE *fileNum*, *byte1* {,*byte2*} ... | **removed**, use PUT$ {#}*fileNum*, CHR$(*byte1*) {+CHR$(*byte2*)} ... instead
BYTE.WRITE.NUMBER *fileNum*, *num1* {,*num2*} ... | PUT {#}*fileNum*, *num1* {,*num2*} ...

## Changes in TEXT.* commands
RFO BASIC! | basica
-----------|-------
TEXT.CLOSE *fileNum* | CLOSE {#}*fileNum*
TEXT.EOF *fileNum*, *isEof* | isEof = EOF ( {#}*fileNum* )
TEXT.OPEN r&#124;w&#124;a, *fileNum*, *file$* | OPEN *file$* FOR TEXT READ&#124;WRITE&#124;APPEND AS {#}*fileNum*
TEXT.POSITION.GET *fileNum*, *position* | position = SEEK ( {#}*fileNum* )
TEXT.POSITION.MARK *fileNum*, *position* | SETBOF &#124; SETSOF {#}*fileNum*, *position*
TEXT.POSITION.SET *fileNum*, *position* | SEEK {#}*fileNum*, *position*
TEXT.READLN *fileNum*, *line$* | LINE INPUT **#***fileNum*, *line$*
TEXT.WRITELN *fileNum*, *num1*&#124;*string1$* {*num2*&#124;*string2$*} ... | PRINT **#***fileNum*, *num1*&#124;*string1$* {*num2*&#124;*string2$*} ...

## Changes in ZIP.* commands
RFO BASIC! | basica
-----------|-------
ZIP.CLOSE *fileNum* | CLOSE {#}*fileNum*
ZIP.COUNT *zip$*, *n_entries* | ZCOUNT *zip$*, *n_entries*
ZIP.DIR *zip$*, *entries$[]* | ZDIR *zip$*, *entries$[]*
ZIP.OPEN r&#124;w, *fileNum*, *file$* | OPEN *file$* FOR ZIP READ&#124;WRITE AS {#}*fileNum*
ZIP.READ *fileNum*, *buffer$*, *entry$* | ZREAD {#}*fileNum*, *entry$* TO *buffer$*
ZIP.WRITE *fileNum*, *buffer$*, *entry$* | ZWRITE *buffer$* TO {#}*fileNum*, *entry$*
Non existent | ZIP *folder$* TO *zipFile$*
Non existent | UNZIP *zipFile$* TO *folder$*

## Changes in order of parameters
RFO BASIC! | basica
-----------|-------
ARRAY.AVERAGE | ARRAY.AVERAGE *array[]*, *average* or AVERAGE(*array[]*)
ARRAY.LENGTH | ARRAY.LEN *array[]*, *length* or UBOUND(*array[]*)
ARRAY.MAX | ARRAY.MAX *array[]*, *max* or MAX(*array[]*)
ARRAY.MIN | ARRAY.MIN *array[]*, *min* or MIN(*array[]*)
ARRAY.STD_DEV | ARRAY.STDDEV *array[]*, *standardDeviation* or STDDEV(*array[]*)
ARRAY.SUM | ARRAY.SUM *array[]*, *sum* or SUM(*array[]*)
ARRAY.VARIANCE | ARRAY.VARIANCE *array[]*, *variance* or VARIANCE(*array[]*)
LIST.SIZE | LIST.LEN *listId*, *length* or UBOUND(*listId*)
ENDS_WITH(*sub$*, *base$*) | ENDS_WITH(*main$*, *sub$*) (Dogma 2: `main$` ENDS_WITH `sub$`)
FILE.DELETE | FILE.DELETE *file$*, *delete_ok*
FILE.EXISTS | FILE.EXISTS *file$*, *exists*
FILE.SIZE | FILE.SIZE *file$*, *size* or FILE.SIZE(*file$*)
FILE.TYPE | FILE.TYPE *file$*, *type* or FILE.TYPE(*file$*)
GR.TEXT.DRAW | GR.TEXT.DRAW *grObjId*, *text$*, *drawX*, *drawY*
STARTS_WITH(*sub$*, *base$* {,*start*}) | STARTS_WITH(*main$*, *sub$* {,*start*}) (Dogma 2: `main$` STARTS_WITH `sub$`)

## Other changes
RFO BASIC! | basica
-----------|-------
&#126; (line continuation) | underscore &#95;
&#33; (comment) | single quote &#39;
&#37; (inline comment) | single quote &#39;
&#33;&#33; (block comment) | **removed**, use &#39; in front of each line instead
&#33; (operator) | NOT
&#38; | AND
&#124; | OR
`\"` (escaped double quote in string, e.g. `v$="\""`) | `""` (doubled quote, e.g. `v$=""""`)
`\\`, `\n`, `\t` (backslash escapes in string) | **removed**, `\` is literal; use `CHR$(10)` / `CHR$(13)` for new lines and `CHR$(9)` for tabulation
variable names can start with @ or # | variable names must start with `a-z` or `_`
variable names can contain a dot `.` | dots cannot be part of a variable name
CONSOLE.* commands | renamed as CON.* commands
IS_NUMBER | ISNUMERIC
SELECT | CON.SELECT
PAUSE | SLEEP
CLOCK() | TIMER()
FN.DEF | SUB&#124;FUNCTION funcName{$} ( {param1{$}} {,param2{$}} ... )
FN.END | END SUB&#124;FUNCTION
FN.RTN result{$} | RETURN result{$}, EXIT SUB&#124;FUNCTION
GETERROR$() | ERROR$()
GR_COLLISION | GR.COLLISION grObjId1, grObjId2, collision
GR.SET.STROKE | GR.WIDTH
GR.TEXT.SKEW | GR.TEXT.ITALIC
LOWER$ | LCASE$
UPPER$ | UCASE$
TONE | BEEP
TGET | INPUT prompt$, result{$}
INPUT | INPUT.LINE
SCREEN | SCREEN.INFO
TEXT.INPUT | INPUT.BOX
WIFILOCK | WIFI.LOCK

# Additions
* Decimals &lt; 1 can be written without leading zero: .2 = 0.2
* [Arithmetic operator](#arithmetic-operators) `\` for integral division
* [CHDIR](#chdir-statement), [FILE.COPY](#filecopy-statement), [KILL](#kill-statement)
* Support of wildcards (`*`, `?`) in [FILE.*](#file-commands) commands <!-- http://stackoverflow.com/a/805504 -->
* [CON.COLORS](#concolors-statement), [CON.FONT.SIZE](#confontsize-statement), [CON.FONT.TYPE](#confonttype-statement), [CON.ORIENTATION](#conorientation-statement), [CON.SHOW.EMPTY](#conshowempty-statement), [CON.SHOW.LINES](#conshowlines-statement)
* [GLOBAL](#global-statement) variables
* [STATIC](#static-statement) variables
* [LOCAL](#local-statement) variables (only need to be declared when `#DIM ALL` is specified)
* [INSTR](#instr-function)
* [LOF](#lof-function), [SETBOF](#setbof-statement)/[SETSOF](#setsof-statement) and [SETEOF](#seteof-statement)
* [PARSECOUNT](#parsecount-function), [PARSE$](#parse-function) and [TALLY](#tally-function)
* Metastatements: [#PERM](#perm-metastatement) <!-- TODO: add all metastatements -->
* [REDIM](#redim) and [REDIM PRESERVE](#redim)
* [REMOVE$](#remove-function)
* [SPACE$](#space-function)
* [UBOUND](#ubound) (`LBOUND` not needed, as all dimensioned arrays start at index `1`)
* [VAL](#val) of a variable that is not a number returns 0 instead of stopping with a syntax error

**See also:**
* [Differences with VB6, PB, FB](#differences-with-vb6-pb-fb)
* [Differences with hBasic](#differences-with-hbasic)

Back to [basica](#basica)

<!------------------------------------------------------------------------------->
# Differences with hBasic
basica is forked from hBasic (by humpty), which already introduced many enhancements on top of RFO BASIC!.
Where hBasic used cryptic single-letter suffixes or custom abbreviations, basica renames them to match its [dogmata](#dogmata):

hBasic | basica
-------|-------
TGET | INPUT
TGET.S | INPUT.TEXT
TGET.N | INPUT.NUM
TGET.I | INPUT.INT
TGET.P | INPUT.PASS
ONORIENT / ORIENT.RESUME | ON.ORIENT / ORIENT.RESUME
ONMENUTAP / MENUTAP.RESUME | ON.MENUTAP / MENUTAP.RESUME
GR.SET.DASH | GR.DASH
GR.SET.PIXELS | GR.SET.PIXELS
GR.BITMAP.CLR | GR.BITMAP.CLEAR
GR.TWEEN.CLR | GR.TWEEN.CLEAR
CONSOLE.SUBTITLE | CON.SUBTITLE
CONSOLE.BACKIMG | CON.BACKIMG
CONSOLE.EXIT | CON.EXIT
CLR | CON.LINE.CLEAR
@@void_color | CON.COLORS
@@window_bg | CON.SET "window_bg ..."
@@hide_statusbar | CON.HIDE_STATUSBAR
@@hide_actionbar | CON.HIDE_TITLE
@@hide_navbar | CON.HIDE_NAVBAR
@@immersive | CON.IMMERSIVE
@@dark_statusbartext | CON.SET "statustxt dark"
@@dark_navbartext | CON.SET "navbartxt dark"
GR_COLLISION | GR.COLLISION
GR_CONTAINS | GR.CONTAINS
GR_TWEENS | GR.TWEENS

## Changes in order of parameters

hBasic | basica
-------|-------
FILE.SAF.CHECK rc, baseUri$ | FILE.SAF.CHECK {baseUri$,} rc
FILE.SAF.SET rc, baseUri$ | FILE.SAF.SET baseUri$ {, rc}
FILE.SAF.EXISTS rc, path$ | FILE.SAF.EXISTS path$, rc
FILE.SAF.DELETE rc, path$ | FILE.SAF.DELETE path$ {, rc}
FILE.SAF.MKDIR rc, path$ | FILE.SAF.MKDIR path$ {, rc}
FILE.SAF.RENAME rc, oldPath$, newName$ | FILE.SAF.RENAME oldPath$, newName$ {, rc}

**See also:**
* [Differences with RFO BASIC!](#differences-with-rfo-basic)
* [Differences with VB6, PB, FB](#differences-with-vb6-pb-fb)

Back to [basica](#basica)

<!------------------------------------------------------------------------------->
# Differences with VB6, PB, FB
Herebelow you will find an equivalence-table for programmers who are fluent in Visual Basic 6 and/or PowerBasic and/or FreeBasic in order to find the matching function(s) in basica:

VB6, PB, FB | basica
------------|-------
#DEBUG | See [DEBUG.*](#debug-on) commands
#INCLUDE | See [INCLUDE](#include)
ARRAY ASSIGN | See [ARRAY.LOAD](#array-load)
ARRAY SCAN | See [ARRAY.SEARCH](#array-search)
DATA | See [READ.DATA](#read-data)
DIR$ | See [FILE.DIR](#filedir-statement)
ERASE | See [UNDIM](#undim) or [ARRAY.DELETE](#array-delete)
EXE.* | See [PROGRAM.INFO](#program-info)
FILEATTR | See [FILE.TYPE](#filetype-statement)
FILECOPY | See [FILE.COPY](#filecopy-statement)
FONT NEW | See [FONT.LOAD](#font-load)
FREEFILE | **Removed**, see [OPEN](#open-statement)
GRAPHIC * | See [GR.*](#gr-open) commands
IIF and IIF$ | **Not available**, you can write your own [user functions](#function)
INPUTBOX$ | See [INPUT.BOX](#inputbox-statement) or [INPUT.LINE](#inputline-statement)
INSTR | See [IS_IN](#is_in-function)
ISFALSE | See [NOT](#not) e.g. `IF NOT cond`, triggered if `cond` is zero
ISTRUE | **No need**, in basica `IF cond` is evaluated TRUE if `cond` is not zero
LBOUND | **Removed**, in basica all arrays have a lower bound of `1`
MID$ statement e.g. `MID$(s$,5,2) = "ab"` | **Not available**, see the [MID$](#mid) example
MKDIR | See [FILE.MKDIR](#filemkdir-statement)
a MOD b | MOD(a, b)
MSGBOX | See [POPUP](#popup) or [DIALOG.MESSAGE](#dialog-message)
NAME | See [FILE.RENAME](#filerename-statement)
ON n GOSUB and ON n GOTO | See [GOSUB n, ..](#gosub) and [GOTO n, ..](#goto)
ON ERROR | See [ON.ERROR](#on-error)
READ$ | See [READ.FROM](#read-from) and [READ.NEXT](#read-next)
REPLACE a$ WITH b$ IN main$ | `main$ = REPLACE$(main$, a$, b$)`
RESUME | See [Interrupts](#changes-in-interrupts)
RMDIR | See [FILE.DELETE](#filedelete-statement)
SHELL | See [SYSTEM.*](#system-open) or [SU.*](#su-open) commands
TCP * | See [SOCKET.*](#socket-tcp-ip-commands) commands
THREAD | **Not available**
TRACE, TRON, TROFF ... | See [DEBUG.*](#debugging-and-error-control) commands

**See also:**
* [Differences with RFO BASIC!](#differences-with-rfo-basic)
* [Differences with hBasic](#differences-with-hbasic)

Back to [basica](#basica)

<!------------------------------------------------------------------------------->
# Array, List, Stack and Bundle
It is often useful to treat a set of [variables](#variables) as a group. This lets you perform repetitive operations more easily. basica offers four types of structure to manage sets of variables: Array, List, Stack and Bundle.

See:
* [Array structure](#array-structure) (definition) and [Array operations](#array-operations)
* [List structure](#list-structure) (definition) and [List operations](#list-operations)
* [Stack structure](#stack-structure) (definition) and [Stack operations](#stack-operations)
* [Bundle structure](#bundle-structure) (definition) and [Bundle operations](#bundle-operations)

Back to [Command summary](#command-summary)

<!------------------------------------------------------------------------------->
# Bundle Structure
A Bundle is a group of values collected together into a single object. A bundle object may contain any number of [string](#variable-types) and [numeric](#variable-types) values. There is no fixed limit on the size or number of bundles. You are limited only by the memory of your device.

The values are set and accessed by **keys**. A key is a string that identifies the value. For example, a bundle might contain a person’s first name and last name. The keys for accessing those name strings could be `"first_name"` and `"last_name"`. An age numeric value could also be placed in the bundle using an `"age"` key (see the example below).

A new, empty bundle is created by using the [BUNDLE.CREATE](#bundle-create) command. The command returns a [pointer](#pointers) to the empty bundle. Because the bundle is represented by a pointer, bundles can be placed in [lists](#list-structure) and [arrays](#array-structure). Bundles can also be contained in other bundles. This means that the combination of lists and bundles can be used to create arbitrarily complex data structures.

After a bundle is created, keys and values can be added to the bundle using the [BUNDLE.PUT](#bundle-put) command. Those values can be retrieved using the keys in the [BUNDLE.GET](#bundle-get) command. There are other bundle commands to facilitate the use of bundles.

**Examples:**
```vb
BUNDLE.CREATE bundleId
BUNDLE.PUT bundleId, "first_name", "Nicolas" ' key$="first_name" ; value$="Nicolas"
BUNDLE.PUT bundleId, "last_name", "Mougin"   ' key$="last_name" ; value$="Mougin"
BUNDLE.PUT bundleId, "age", 36               ' key$="age" ; value=36
```

## Bundle Auto-Create

Every bundle command has a parameter, *bundleId*, which is a [pointer](#pointers) to a bundle. If *bundleId* points to an actual bundle, this existing bundle is used. If it does not, then a new, empty bundle is created, and its pointer is stored in the [numeric variable](#variables) *bundleId*.

**Examples:** (see below for explanations)
```vb
BUNDLE.PUT b, "key1", 1.2     ' try to put a value in the bundle pointed to by b
BUNDLE.PUT 10, key2$, value2  ' try to put a value in the 10th bundle created
BUNDLE.REMOVE c+d, key$[3]    ' try to remove a key/value pair from a bundle pointed to by c+d
```

In the first example, if the value of `b` points to an existing bundle, the [BUNDLE.PUT](#bundle-put) command puts `"key1"` and the value `1.2` into that bundle. If there is no bundle pointer of the value of `b`, `BUNDLE.PUT` creates a new bundle, puts `"key1"` and the value `1.2` into the new bundle, and stores the bundle pointer inside the variable `b`.

In the second example, if there are at least ten bundles, then the `BUNDLE.PUT` command tries to put the key of the value of `key2$` with the value of `value2` into bundle #10. If there is no bundle #10, then the command does nothing. It cannot create a new variable because you did not provide a variable to store the bundle pointer.

In the third example, the bundle pointer is the value of the expression `c+d`. If there is no such bundle, the command does nothing. To create a new bundle, the bundle pointer expression must be a single [numeric variable](#variables).

**See also:**
* [Bundle Operations](#bundle-operations)

Back to [Array, List, Stack and Bundle](#array-list-stack-and-bundle)

<!------------------------------------------------------------------------------->
# Bundle Operations
The following functions can be used to manipulate and manage bundles:
* [BUNDLE.CLEAR](#bundle-clear)
* [BUNDLE.CONTAIN](#bundle-contain)
* [BUNDLE.CREATE](#bundle-create)
* [BUNDLE.GET](#bundle-get)
* [BUNDLE.KEYS](#bundle-keys)
* [BUNDLE.PUT](#bundle-put)
* [BUNDLE.REMOVE](#bundle-remove)
* [BUNDLE.TYPE](#bundle-type)

**See also:**
* [Bundle Structure](#bundle-structure)

Back to [Array, List, Stack and Bundle](#array-list-stack-and-bundle)

<!------------------------------------------------------------------------------->
# Queue structure
"Queues" are like the line that forms at your bank. When you arrive, you get in the back of the line or queue. When a teller becomes available the person at the head of the line or queue is removed from the queue to be serviced by the teller. The whole line moves forward by one person. Eventually, you get to the head of the line and will be serviced by the next available teller.

A queue is something like a [stack](#stack-structure) except the processing order is First In First Out (FIFO) rather than LIFO.

Using our customer order processing analogy, you could create a queue of order [bundles](#bundle-structure) for the order processing department. New order bundles would be placed at the end of the queue. The top-of-the-queue bundle would be removed by the order processing department when it was ready to service a new order.

There are no special commands in basica for queue operations. If you want to make a queue, create a [list](#list-structure).

Use [LIST.ADD](#list-add) to add new elements to the end of the queue.

Use [LIST.GET](#list-get) to get the element at the top of the queue and use [LIST.REMOVE](#list-remove) to remove that top of queue element. You should, of course, use [LIST.LEN](#list-len) before using [LIST.GET](#list-get) to ensure that there is a queued element remaining.

See:
* [List structure](#list-structure)
* [Stack structure](#stack-structure)

Back to [Array, List, Stack and Bundle](#array-list-stack-and-bundle)

<!------------------------------------------------------------------------------->
# Stack Structure
A stack is a collection of [string](#variable-types) or [numeric](#variable-types) values stacked on top of each other, which makes it easy to take an item off the top of the stack, while getting to an item deeper in the stack may require taking off multiple other items first.

The order in which elements come off a stack gives rise to its alternative name, LIFO (for last in, first out).
[Queues](#queue-structure) are something like a stack except the processing order is First In First Out (FIFO) rather than LIFO.

An example of the use of a stack is basica's [GOSUB](#gosub) command. When a `GOSUB` command is executed the line number to return to is "pushed" on the top of a stack. When a `RETURN` command is executed the return line number is "popped" off of the stack. This methodology allows `GOSUB` to be nested to any level. Any `RETURN` statement will always return to the line after the last `GOSUB` executed.

There is no fixed limit on the size or number of stacks. You are limited only by the memory of your device.

There are two types of stacks like there are two types of lists or arrays: [string](#variable-types) stacks and [numeric](#variable-types) stacks.

**See also:**
* [Stack Operations](#stack-operations)

Back to [Array, List, Stack and Bundle](#array-list-stack-and-bundle)

<!------------------------------------------------------------------------------->
# Stack Operations
The following functions can be used to manipulate and manage stacks:
* [STACK.CLEAR](#stack-clear)
* [STACK.CREATE](#stack-create)
* [STACK.ISEMPTY](#stack-isempty)
* [STACK.PEEK](#stack-peek)
* [STACK.POP](#stack-pop)
* [STACK.PUSH](#stack-push)
* [STACK.TYPE](#stack-type)

**See also:**
* [Stack Structure](#stack-structure)

Back to [Array, List, Stack and Bundle](#array-list-stack-and-bundle)

<!------------------------------------------------------------------------------->
# List Structure
A list is similar to a single-dimension [array](#array-structure). The difference is in the way a list is built and used. An array must be [dimensioned](#array-dimensions) before being used. The number of elements to be placed in the array must be predetermined. You can redimension an array but not easily remove one of its elements, or insert an element somewhere. Lists are much more flexible: a list starts out empty and grows as needed. Elements can be removed, replaced and inserted anywhere within the list.

There is no fixed limit on the size or number of lists. You are limited only by the memory of your device.

Another important difference is that a list is not a [variable type](#variable-types). A numeric [pointer](#pointers) is returned when a list is created. All further access to the list is by means of that numeric pointer. One implication of this is that it is easy to make a list of lists. A list of lists is nothing more than a [numeric](#variable-types) list containing numeric pointers to other lists.

Lists may be copied into new arrays. Arrays may be added to lists.

There are two types of lists like there are two types of arrays: [string](#variable-types) lists and [numeric](#variable-types) lists.

[Queues](#queue-structure), which are a special kind of structure, can be treated by the mean of lists.

**See also:**
* [List Operations](#list-operations)

Back to [Array, List, Stack and Bundle](#array-list-stack-and-bundle)

<!------------------------------------------------------------------------------->
# List Operations
The following functions can be used to manipulate and manage lists:
* [LIST.ADD](#list-add)
* [LIST.ADD.ARRAY](#list-add-array)
* [LIST.ADD.LIST](#list-add-list)
* [LIST.CLEAR](#list-clear)
* [LIST.CREATE](#list-create)
* [LIST.GET](#list-get)
* [LIST.INSERT](#list-insert)
* [LIST.REMOVE](#list-remove)
* [LIST.REPLACE](#list-replace)
* [LIST.SEARCH](#list-search)
* [LIST.LEN](#list-len)
* [LIST.TOARRAY](#list-toarray)
* [LIST.TYPE](#list-type)

**See also:**
* [List Structure](#list-structure)

Back to [Array, List, Stack and Bundle](#array-list-stack-and-bundle)

<!------------------------------------------------------------------------------->
# Array Structure
An array is a group of [string](#variable-types) or [numeric](#variable-types) data sharing the same variable name. In basica, array variable names always finish with brackets, e.g. `item[]` or `string$[]`. The individual values that make up an array are called elements. An element of an array can be used in a statement or expression wherever you would use a regular string or numeric variable. In other words, each element of an array is itself a [variable](#variables).

You can think of an array as a row of boxes, numbered from one to a predetermined number (set with the [DIM](#dim) or [REDIM](#redim) statements). Each box holds a distinct value, which may or may not differ from the values in the other boxes. If you wanted to keep a list of ten animals, you could use a [string array](#string-arrays) called `Animals$[]`. The boxes and their numbers are represented by brackets surrounding a number; for example, `Animals$[5]` represents box number five of the array `Animals$[]`. Thus, if the value held within box number 5 is `"Cat"`, the statement `pet$=Animals$[5]` would place the value `"Cat"` into the variable `pet$`.

Dimensioning a dynamic array with [DIM](#dim) or [REDIM](#redim) also clears each element, unless the [PRESERVE](#redim) option is present. Each element of each numeric array is set to zero; [string arrays](#string-arrays) are set to the null string ("", length zero). Declaring the name and type of an array, as well as the number of its elements, is performed by the DIM statement. For example:

```vb
DIM Animals$[10]
Animals$[5] = "Cat"
```

...creates an array variable `Animals$[]`, consisting of 10 string elements, numbered 1 through 10, and fills its fifth element with the value "Cat". Array `Animals$[]` and a string variable also named `Animals$` are of course separate variables, that is why array variables are always written with their ending brackets `[]` in basica.

**See also:**
* [Array dimensions](#array-dimensions)
* [Subscripts and Segments](#subscripts-and-segments)
* [String arrays](#string-arrays)
* [Internal representation of arrays](#internal-representation-of-arrays)
* [Array operations](#array-operations)

Back to [Array, List, Stack and Bundle](#array-list-stack-and-bundle)

<!------------------------------------------------------------------------------->
# Array Dimensions
[Arrays](#array-structure) can have more than one index or dimension. An array with two dimensions can be thought of as an array of array. Let’s assume that we wanted to assign a list of three traits to every animal in the list of animals. Such a list for a "Cat" might be "Purrs", "Has four legs" and "Has Tail". We could set up the `Traits$[]` [string array](#string-arrays) to have two dimensions like so:

```vb
DIM Traits$[10, 3]
```

Then we could fill this two-dimension array as such:

```vb
Traits$[5, 1] = "Purrs" ' first index 5 corresponds to "Cat"
Traits$[5, 2] = "Has four legs"
Traits$[5, 3] = "Has Tail"
```

If someone asked what are the traits of cat, we could search `Animals$[index]` until `"Cat"` is found at `index=5`. `index=5` can then be used to access `Traits$[index, 1|2|3]`.
This full working example illustrates what we have been talking so far:

```vb
DIM Animals$[10]
Animals$[5] = "Cat"

DIM Traits$[10, 3] ' 10 animals, 3 traits for each
Traits$[5, 1] = "Purrs"
Traits$[5, 2] = "Has four legs"
Traits$[5, 3] = "Has Tail"

searched$ = "Cat"
FOR index=1 TO 10 ' search all Animals$[]
  IF Animals$[index] = searched$ THEN ' we found "Cat"
    PRINT "Cat found at index "; index; " of Animals$[]"
    PRINT "These are the three traits of a cat:"
    FOR trait=1 TO 3 ' print all 3 traits for the cat
      PRINT "Traits$["; index; ", "; trait; "] = "; Traits$[index, trait]
    NEXT trait
    EXIT FOR ' no need to search for "Cat" anymore -> exit the search loop
  END IF
NEXT index
```

basica arrays can have any number of dimensions of any size: `DIM ComplexArray[10, 20, 5, 3, 9]` is supported (although we really do not recommend using such a complex array).

**See also:**
* [Array structure](#array-structure)
* [Subscripts and Segments](#subscripts-and-segments)
* [String arrays](#string-arrays)
* [Internal representation of arrays](#internal-representation-of-arrays)
* [Array operations](#array-operations)

Back to [Array, List, Stack and Bundle](#array-list-stack-and-bundle)

<!------------------------------------------------------------------------------->
# Subscripts and Segments
Individual [array](#array-structure) elements are selected with subscripts or index numbers, which are [numeric expressions](#numeric-expressions) within brackets to the right of an array variable's name. For example, `Animals$[3]` and `Animals$[7]` are two of `Animals$[]` 10 elements. The first element of an array always has a subscript value of one, this cannot be changed and it is a fundamental difference with Visual Basic, PowerBasic and FreeBasic. Some examples follow:

```vb
' This DIM statement declares a 10-element array
' with subscript bounds of 1 TO 10.
' You can know the upper bound of the array by
' calling the UBOUND() function.
DIM Animals$[10]
PRINT UBOUND(Animals$[]) ' will print 10
```

```vb
' This DIM statement redimensions the array to contain
' 30 elements with subscript bounds of 1 TO 30.
' Another way to know the upper bound of the array is
' to use the ARRAY.LEN statement.
REDIM Animals$[30]
ARRAY.LEN Animals$[], upper
PRINT upper ' will print 30
```

You must [DIM](#dim) all arrays before you can use them. This is the same behaviour as other BASIC dialects such as Visual Basic, PowerBasic or FreeBasic. But unlike these dialects, basica only allow you to set the upper limit ([UBOUND](#ubound)) of an array rather than define a range of subscript values.

Some basica commands take an array as an input parameter. If the array is specified with nothing in the brackets (for example `Animals$[]`), then the command reads the entire array.

Most of these commands allow you to limit their operation to a segment of the array by using the notation `Array[start, length]`, where both `start` and `length` are [numeric expressions](#numeric-expressions).

For example, you can write `Animals$[2,3]`. Usually that means "the animal at row 2 and column 3 of a two-dimensional array called Animals$[]". When used to specify an array segment, it has a different meaning: "read only the segment of the Animals$[] array that starts at index 2 and includes 3 elements". Notice that this notation applies only to one-dimensional arrays. See [Internal representation of arrays](#internal-representation-of-arrays) to know why.

Both of the expressions in the `[start, length]` pair are optional. If the `start` value is omitted: `Animals$[,3]` the default starting index is `1`. If the `length` value is omitted: `Animals$[2,]` the default is the whole length of the array (or "upper bound"). If both are omitted: `Animals$[,]` (although this is not recommended for clarity) the default is to use the entire array.

**See also:**
* [Array structure](#array-structure)
* [Array dimensions](#array-dimensions)
* [String arrays](#string-arrays)
* [Internal representation of arrays](#internal-representation-of-arrays)
* [Array operations](#array-operations)

**Examples:**
```vb
DIM Numbers[10]
FOR i=1 TO 10
  Numbers[i] = i
NEXT

ARRAY.AVERAGE Numbers[], avg
PRINT avg ' will display 5.5 (1+2+..+9+10)/10

ARRAY.AVERAGE Numbers[5,3], avg ' restrict to Numbers[5]..Numbers[7] (3 elements)
PRINT avg ' will display 6 (5+6+7)/3

ARRAY.FILL Numbers[2,5], 9 ' fill Numbers[2]..Numbers[6] (5 elements) with the value 9
ARRAY.AVERAGE Numbers[2,5], avg
PRINT avg ' will display 9
```

Back to [Array, List, Stack and Bundle](#array-list-stack-and-bundle)

<!------------------------------------------------------------------------------->
# String arrays
The elements of [string](#variable-types) arrays hold strings instead of [numbers](#variable-types). Each string can be a different length. For example `DIM words$[50]` creates a sequence of 50 independent string variables:

```vb
DIM words$[50]
words$[1] = "Daniel likes cats."      ' 18-character string
words$[2] = ""                        ' a null string
words$[3] = "Nicki is a sweet child." ' 23-character string
' assign more array values here
words$[50] = SPACE$(200)              ' 200-character string
```

**See also:**
* [Array structure](#array-structure)
* [Array dimensions](#array-dimensions)
* [Subscripts and Segments](#subscripts-and-segments)
* [Internal representation of arrays](#internal-representation-of-arrays)
* [Array operations](#array-operations)

Back to [Array, List, Stack and Bundle](#array-list-stack-and-bundle)

<!------------------------------------------------------------------------------->
# Internal representation of arrays
basica stores arrays in row-major order: `A[1,1]` is first (lowest) in memory, then `A[1,2]`, then `A[1,3]`, and so on through all the columns of the array.  After the columns are taken care of, the next row is stored.
Another way to view it is that the first subscript (the row) has the more weight, the following subscripts have smaller weight: `A[ROW_HEAVY, column_light]`.

Consider this snippet:
```vb
ROWS = 2
COLUMNS = 4
DIM A[ROWS, COLUMNS] ' 2D array of dimensions 2 X 4
FOR row = 1 TO ROWS ' 1 to 2
  FOR column = 1 TO COLUMNS ' 1 to 4
    A[row, column] = (row - 1) * 10 + column
  NEXT column
NEXT row
```

Visually this 2-dimension array `A[]` is represented as follows:

          |  column=1   |  column=2   |  column=3   |  column=4
----------|-------------|-------------|-------------|------------
**row=1** | A[1,1] = 1  | A[1,2] = 2  | A[1,3] = 3  | A[1,4] = 4
**row=2** | A[2,1] = 11 | A[2,2] = 12 | A[2,3] = 13 | A[2,4] = 14

In basica internal memory however, `A[]` is similar to a 1-dimension array composed of the following values: `1, 2, 3, 4, 11, 12, 13, 14`.

This can be checked by using `DEBUG` commands to dump the array:

```vb
DEBUG.ON
DEBUG.DUMP.ARRAY A[]
```

...will display `1  2  3  4  11  12  13  14`.

As [previously seen](#array-dimensions), basica lower boundary value is always `1`.

Upper boundary value can be obtained at run-time via the [UBOUND](#ubound) function or the [ARRAY.LEN](#array-len) statement. Dimensions of an array can be retrieved with the [ARRAY.DIMS](#array-dims) function.

**See also:**
* [Array structure](#array-structure)
* [Array dimensions](#array-dimensions)
* [Subscripts and Segments](#subscripts-and-segments)
* [String arrays](#string-arrays)
* [Array operations](#array-operations)

Back to [Array, List, Stack and Bundle](#array-list-stack-and-bundle)

<!------------------------------------------------------------------------------->
# Array Operations
The following functions can be used to manipulate and manage arrays:
* [ARRAY.AVERAGE](#array-average)
* [ARRAY.COPY](#array-copy)
* [ARRAY.DELETE](#array-delete)
* [ARRAY.DIMS](#array-dims)
* [ARRAY.FILL](#array-fill)
* [ARRAY.LEN](#array-len)
* [ARRAY.LOAD](#array-load)
* [ARRAY.MAX](#array-max)
* [ARRAY.MIN](#array-min)
* [ARRAY.REVERSE](#array-reverse)
* [ARRAY.SEARCH](#array-search)
* [ARRAY.SHUFFLE](#array-shuffle)
* [ARRAY.SORT](#array-sort)
* [ARRAY.STDDEV](#array-stddev)
* [ARRAY.SUM](#array-sum)
* [ARRAY.VARIANCE](#array-variance)
* [DEBUG.DUMP.ARRAY](#debug-dump-array)
* [DEBUG.SHOW.ARRAY](#debug-show-array)
* [DIM](#dim)
* [JOIN](#join)
* [JOIN.ALL](#join-all)
* [LIST.ADD.ARRAY](#list-add-array)
* [LIST.TOARRAY](#list-toarray)
* [REDIM](#redim)
* [UNDIM](#undim)

**See also:**
* [Array structure](#array-structure)
* [Array dimensions](#array-dimensions)
* [Subscripts and Segments](#subscripts-and-segments)
* [String arrays](#string-arrays)
* [Internal representation of arrays](#internal-representation-of-arrays)

Back to [Array, List, Stack and Bundle](#array-list-stack-and-bundle)

<!------------------------------------------------------------------------------->
# Communication Control
The following functions can be used for external communications:
* [Bluetooth Commands](#bluetooth-commands) (sub-group)
* [EMAIL.SEND](#email-send)
* [FTP Commands](#ftp-commands) (sub-group)
* [GRABURL](#graburl)
* [HTTP.POST](#http-post)
* [PHONE.CALL](#phone-call)
* [PHONE.DIAL](#phone-dial)
* [PHONE.RCV.INIT](#phone-rcv-init)
* [PHONE.RCV.NEXT](#phone-rcv-next)
* [Socket (TCP/IP) Commands](#socket-tcp-ip-commands) (sub-group)
* [WIFI.INFO](#wifi-info)
* [WIFI.LOCK](#wifi-lock)

Back to [Command summary](#command-summary)

<!------------------------------------------------------------------------------->
# Bluetooth Commands
The following commands can be used to communicate with a device by bluetooth:
* [BT.CLOSE](#bt-close)
* [BT.CONNECT](#bt-connect)
* [BT.DEVICE.NAME](#bt-device-name)
* [BT.DISCONNECT](#bt-disconnect)
* [BTREADREADY.RESUME](#btreadready-resume)
* [BT.OPEN](#bt-open)
* [BT.READ.BYTES](#bt-read-bytes)
* [BT.READ.READY](#bt-read-ready)
* [BT.RECONNECT](#bt-reconnect)
* [BT.SET.UUID](#bt-set-uuid)
* [BT.STATUS](#bt-status)
* [BT.WRITE](#bt-write)
* [ON.BTREADREADY](#on-btreadready)

Back to [Communication Control](#communication-control)

<!------------------------------------------------------------------------------->
# FTP Commands
The following commands can be used to operate the File Transfer Protocol (FTP):
* [FTP.CD](#ftp-cd)
* [FTP.CLOSE](#ftp-close)
* [FTP.DELETE](#ftp-delete)
* [FTP.DIR](#ftp-dir)
* [FTP.GET](#ftp-get)
* [FTP.MKDIR](#ftp-mkdir)
* [FTP.OPEN](#ftp-open)
* [FTP.PUT](#ftp-put)
* [FTP.RENAME](#ftp-rename)
* [FTP.RMDIR](#ftp-rmdir)

Back to [Communication Control](#communication-control)

<!------------------------------------------------------------------------------->
# Socket (TCP/IP) Commands
The following commands can be used to handle TCP/IP sockets:
* [SOCKET.CLIENT.CLOSE](#socket-client-close)
* [SOCKET.CLIENT.CONNECT](#socket-client-connect)
* [SOCKET.CLIENT.READ.FILE](#socket-client-read-file)
* [SOCKET.CLIENT.READ.LINE](#socket-client-read-line)
* [SOCKET.CLIENT.READ.READY](#socket-client-read-ready)
* [SOCKET.CLIENT.SERVER.IP](#socket-client-server-ip)
* [SOCKET.CLIENT.STATUS](#socket-client-status)
* [SOCKET.CLIENT.WRITE.BYTES](#socket-client-write-bytes)
* [SOCKET.CLIENT.WRITE.FILE](#socket-client-write-file)
* [SOCKET.CLIENT.WRITE.LINE](#socket-client-write-line)
* [SOCKET.MYIP](#socket-myip)
* [SOCKET.SERVER.CLIENT.IP](#socket-server-client-ip)
* [SOCKET.SERVER.CLOSE](#socket-server-close)
* [SOCKET.SERVER.CONNECT](#socket-server-connect)
* [SOCKET.SERVER.CREATE](#socket-server-create)
* [SOCKET.SERVER.DISCONNECT](#socket-server-disconnect)
* [SOCKET.SERVER.READ.FILE](#socket-server-read-file)
* [SOCKET.SERVER.READ.LINE](#socket-server-read-line)
* [SOCKET.SERVER.READ.READY](#socket-server-read-ready)
* [SOCKET.SERVER.STATUS](#socket-server-status)
* [SOCKET.SERVER.WRITE.BYTES](#socket-server-write-bytes)
* [SOCKET.SERVER.WRITE.FILE](#socket-server-write-file)
* [SOCKET.SERVER.WRITE.LINE](#socket-server-write-line)

Back to [Communication Control](#communication-control)

<!------------------------------------------------------------------------------->
# File Commands
The following functions can be used to manipulate files:
* [BROWSE](#browse)
* [CHDIR](#chdir-statement)
* [CLOSE](#close-statement)
* [EOF](#eof-function)
* [FILE.COPY](#filecopy-statement)
* [FILE.DELETE](#filedelete-statement)
* [FILE.DIR](#filedir-statement)
* [FILE.EXISTS statement](#fileexists-statement)
* [FILE.EXISTS function](#fileexists-function)
* [FILE.MKDIR](#filemkdir-statement)
* [FILE.RENAME](#filerename-statement)
* [FILE.ROOT](#fileroot-statement)
* [FILE.SIZE statement](#filesize-statement)
* [FILE.SIZE function](#filesize-function)
* [FILE.TYPE statement](#filetype-statement)
* [FILE.TYPE function](#filetype-function)
* [GET](#get-statement)
* [GET$](#get-statement-1)
* [GRABFILE](#grabfile-statement)
* [KILL](#kill-statement)
* [LINE INPUT](#line-input)
* [MKDIR](#mkdir-statement)
* [OPEN](#open-statement)
* [PRINT#](print-1)
* [PUT](#put-statement)
* [PUT$](#put-statement-1)
* [SEEK](seek-disambiguation)
* [SETBOF](#setbof-statement)
* [SETEOF](#seteof-statement)
* [SETSOF](#setsof-statement)

**See also:**
* [Working with resources](#working-with-resources)
* [Paths explained](#paths-explained)

Back to [Command summary](#command-summary)

<!------------------------------------------------------------------------------->
# Memory Management
The following functions manipulate memory and its allocation/deallocation:
* [ARRAY.COPY](#array-copy)
* [ARRAY.DELETE](#array-delete)
* [ARRAY.DIMS](#array-dims)
* [ARRAY.LOAD](#array-load)
* [AUDIO.LOAD](#audio-load)
* [AUDIO.RELEASE](#audio-release)
* [BUNDLE.CLEAR](#bundle-clear)
* [BUNDLE.CREATE](#bundle-create)
* [DIM](#dim)
* [FONT.CLEAR](#font-clear)
* [FONT.DELETE](#font-delete)
* [FONT.LOAD](#font-load)
* [GLOBAL](#global-statement)
* [GR.BITMAP.CREATE](#gr-bitmap-create)
* [GR.BITMAP.CROP](#gr-bitmap-crop)
* [GR.BITMAP.DELETE](#gr-bitmap-delete)
* [GR.BITMAP.LOAD](#gr-bitmap-load)
* [GR.BITMAP.SCALE](#gr-bitmap-scale)
* [LET](#let)
* [LIST.CLEAR](#list-clear)
* [LIST.CREATE](#list-create)
* [LOCAL](#local-statement)
* [LOWMEMORY.RESUME](#lowmemory-resume)
* [ON.LOWMEMORY](#on-lowmemory)
* [REDIM](#redim)
* [SOUNDPOOL.LOAD](#soundpool-load)
* [SOUNDPOOL.RELEASE](#soundpool-release)
* [SOUNDPOOL.UNLOAD](#soundpool-unload)
* [STACK.CLEAR](#stack-clear)
* [STACK.CREATE](#stack-create)
* [STATIC](#static-statement)
* [SWAP](#swap)
* [UNDIM](#undim)

Back to [Command summary](#command-summary)

<!------------------------------------------------------------------------------->
# GLOBAL statement
**Purpose:**
Declare one or more global [variables](#variables) accessible from anywhere in the program, including inside user-defined [SUB](#sub) and [FUNCTION](#function) procedures.

**Syntax:**
> GLOBAL *var1*{$}[{*dims*}] {, *var2*{$}[{*dims*}]} ...

**Remarks:**
By default in basica, variables created at the main program level are not visible inside a `SUB` or `FUNCTION` unless declared with `GLOBAL` (or passed as parameters).

You can declare multiple variables of mixed types—numeric scalars, string scalars, and arrays—on a single `GLOBAL` line separated by commas. Arrays may be declared with empty brackets `[]` (to be dimensioned later with [DIM](#dim)) or dimensioned inline (e.g., `GLOBAL table[10]`).

Re-declaring an already existing global variable in the same scope is safely ignored and preserves its current value.

**Restrictions:**
`GLOBAL` must be used at the main program level (outside any `SUB` or `FUNCTION`).

**See also:**
* [LOCAL](#local-statement)
* [STATIC](#static-statement)
* [DIM](#dim)
* [Variable Scopes](#variable-scopes)

**Examples:**
```vb
#DIM ALL

GLOBAL score, playerName$, table[10]

score = 100
playerName$ = "Alice"
table[1] = 42

SUB PrintStatus()
  PRINT playerName$; " - Score: "; INT(score); " - Table[1]: "; table[1]
END SUB

CALL PrintStatus()
```

<!------------------------------------------------------------------------------->
# LOCAL statement
**Purpose:**
Declare one or more local [variables](#variables) scoped strictly to the current execution level (main program, [SUB](#sub), or [FUNCTION](#function)).

**Syntax:**
> LOCAL *var1*{$}[{*dims*}] {, *var2*{$}[{*dims*}]} ...

**Remarks:**
In basica, variables inside a `SUB` or `FUNCTION` are local by default and are destroyed when the procedure exits. `LOCAL` is primarily used when the [#DIM ALL](#dim-all-metastatement) metastatement is active to satisfy mandatory variable declaration.

You can declare multiple variables of mixed types—numeric scalars, string scalars, and arrays—on a single `LOCAL` line separated by commas. Arrays may be declared with empty brackets `[]` or dimensioned inline.

Re-declaring an already existing local variable in the same scope is safely ignored and preserves its current value.

**See also:**
* [GLOBAL](#global-statement)
* [STATIC](#static-statement)
* [DIM](#dim)
* [Variable Scopes](#variable-scopes)

**Examples:**
```vb
#DIM ALL

FUNCTION AddBonus(baseScore)
  LOCAL bonus, label$
  bonus = 50
  label$ = "Bonus applied"
  PRINT label$
  RETURN baseScore + bonus
END FUNCTION

PRINT AddBonus(200) ' prints "Bonus applied" then 250
```

<!------------------------------------------------------------------------------->
# STATIC statement
**Purpose:**
Declare one or more local [variables](#variables) inside a [SUB](#sub) or [FUNCTION](#function) that retain their values between calls.

**Syntax:**
> STATIC *var1*{$}[{*dims*}] {, *var2*{$}[{*dims*}]} ...

**Remarks:**
Unlike [LOCAL](#local-statement) variables—which are recreated and reset to `0` or `""` every time a procedure is called—`STATIC` variables are initialized only once on the first call and preserve their values across subsequent calls to that same `SUB` or `FUNCTION`. They remain private to that procedure and cannot be accessed from outside it.

You can declare multiple variables of mixed types—numeric scalars, string scalars, and arrays—on a single `STATIC` line separated by commas.

Re-declaring an already existing static variable in the same procedure is safely ignored and preserves its current value.

**Restrictions:**
`STATIC` can only be used inside a `SUB` or `FUNCTION`.

**See also:**
* [GLOBAL](#global-statement)
* [LOCAL](#local-statement)
* [Variable Scopes](#variable-scopes)

**Examples:**
```vb
#DIM ALL

FUNCTION NextId()
  STATIC counter
  counter = counter + 1
  RETURN counter
END FUNCTION

PRINT NextId() ' prints 1
PRINT NextId() ' prints 2
PRINT NextId() ' prints 3
```

<!------------------------------------------------------------------------------->
# BIN function
**Purpose:**
Convert a binary string to a numeric value.

**Syntax:**
> number = BIN(*base2$*)

**Remarks:**
The characters of *base2$* can be only binary digits (0 or 1), with an optional leading sign ("+" or "-"), or the function generates a runtime error.

**See also:**
* [BIN$](#bin-function-1)
* [HEX](#hex) and [HEX$](#hex-1)
* [OCT](#oct) and [OCT$](#oct-1)

**Examples:**
```vb
PRINT "Value of binary string '10101010':"
PRINT BIN("10101010") ' will print 170
```

<!------------------------------------------------------------------------------->
# BIN$ function
**Purpose:**
Convert a numeric value to a binary string.

**Syntax:**
> s$ = BIN$(*number*)

**Remarks:**
*number* is a numeric expression in the range of a 64-bit integer (-9223372036854775808 to +9223372036854775807). Any fractional part of the value is rounded. The result string is always formatted as an integral number using all the significant digits in *number*. It is never expressed in scientific notation.

**See also:**
* [BIN](#bin-function)
* [HEX](#hex) and [HEX$](#hex-1)
* [OCT](#oct) and [OCT$](#oct-1)

**Examples:**
```vb
PRINT "Binary string for number 170:"
PRINT BIN$(170) ' will print "10101010"
```

<!------------------------------------------------------------------------------->
# Files
basica offers three distinct ways to store and retrieve information from the file system: BINARY, TEXT, and ZIP file read and write. Each has its advantages and disadvantages; the one that works best for you will depend on your application.

**See:**
* [Text Files](#text-files)
* [Binary Files](#binary-files)
* [Zip Files](#zip-files)

<!------------------------------------------------------------------------------->
# Variables
A basica variable is a container for some number or string value. The value of a variable can change during program execution.

## Variable Names
A variable name in basica must start with an alphabetic character (`a` through `z`) or an underscore `_`. The remaining characters must be composed of alphabetic characters (`a` through `z`), digits (`0` through `9`), or underscores `_`. A variable name may be as long as needed.

There is no case sensitivity in basica variable names: to basica, the variable `gLoP` is the same as `glop` or `GLOP`.

> **Note:** The dot `.` character cannot be part of a regular variable name; it is reserved for accessing keys inside a [Bundle](#bundle-structure) (e.g., `person.age` or `person.first_name$`).

## Variable Types
basica has only two types of variables: variables that hold numbers and variables that hold strings. Variables that hold strings end with the character "$". Variables that hold numbers do not end in "$".

A numeric variable can contain either an integer (1, 2, -3...) or a decimal (0.1, -4.20). When writing a decimal lower than 1 in basica, the programmer can ommit the leading "0":
```vb
dec = .2
' is the same as:
dec = 0.2
```

These are all numeric variable names:
```vb
Age = 20
amount = agE * 2      ' 40
HEIGHT = AMouNT + aGe ' 60
```

And these are all string variable names:
```vb
First_Name$ = "Nicolas"
Street$ = FIRST_name$ + " St."    ' "Nicolas St."
A$ = "Welcome to " + sTReeT$      ' "Welcome to Nicolas St."
```

In technical detail, basica numbers are double-precision 64-bit IEEE 754 floating point numbers. Their range of values is 4.94065645841246544e-324d to 1.79769313486231570e+308d (positive or negative). basica strings are a series of 0 or more bytes (ASCII value 0-255) and can be encoded with different [charsets](#string-encoding), for different uses. By default basica strings can either be UTF-16 `TEXT` strings or ISO-8859-1 `BINARY` buffers.

There are two classes of variables: [Scalars](#scalars) and [Arrays](#arrays).

## Variable Scopes

basica variables need to be declared if and only if the [#DIM ALL](#dim-all-metastatement) metastatement is used at the top of the program.
Same as in Visual Basic, PowerBasic and FreeBasic, you can force basica to enforce mandatory declaration of all new variables  by using `#DIM ALL`: in this case, scalars must be declared using `GLOBAL`, `LOCAL`, `STATIC` (inside a SUB or FUNCTION), or the `DIM` commands.
Default basica behavior (without implicit `#DIM ALL`) is that any new variable name is considered a valid variable.
If you want a variable [GLOBAL](#global-statement), you always have to declare it with the `GLOBAL var|var$` statement.

## Scalars

A scalar is a variable that can hold only one value.
New numeric scalars, before being assigned a value, have the value `0` (zero).
New string scalars, before being assigned a value, have the value `""` (empty string).

## Arrays

See [Array structure](#array-structure).

<!------------------------------------------------------------------------------->
# Text Files
Text [files](#files) provide a straightforward way to read and write human readable data. basica's text file commands manipulate strings of characters that are separated by carriage-return and/or line-feed, used to separate records.

Quite possibly, the best reason for using text files is their degree of portability to other programs, programming languages, and OSes. Because of this, you can often look at text files as the common denominator of data processing, since they can be read by word-processing programs and editors (such as basica's), absorbed by other applications (such as database managers), and sent over the Internet to other computers.

The idea behind text files is simplicity itself: write to them as though they were the screen and read from them as though they were the keyboard.

Create a text file using the following steps:

1. Create the file in `TEXT` mode. To create a file in basica, you must use the [OPEN](#open-statement) statement.
`TEXT` mode has two access options to prepare a file for output:
  * `TEXT WRITE`: If a file does not exist, a new file is created. If a file already exists, its contents are erased, and the file is then treated as a new file.
  * `TEXT APPEND`: If a file does not exist, a new file is created. If a file already exists, basica appends (adds) data at the end of that file.
2. Output data to the file. Use [PRINT#](#print-statement) to write data to a text file.
3. Close the file. The [CLOSE](#close-statement) statement closes a file after the program has completed all I/O operations.

To read a text file:

1. First, [OPEN](#open-statement) the file in `TEXT READ` mode/access. This prepares the file for reading.
2. Read data in from the file. Use basica's [LINE INPUT](#line-input) statement.
3. Close the file. The [CLOSE](#close-statement) statement closes a file after the program has completed all I/O operations.

The drawback to text files is that you only have sequential access to your data. You access one line at a time, starting with the first line. This means if you want to get to the last line in a text file of 23,000 lines, you will have to read the preceding 22,999 lines.

Text files, therefore, are best suited to applications that perform sequential processing (for example, counting words, checking spelling, printing mailing labels in file order) or in which all the data can be held in memory simultaneously. This allows you to read the entire file in one fell swoop at the start of a program and to write it all back at the end. In between, the information can be stored in an array or a list (in memory) which can be accessed randomly.

The [SEEK](#seek-statement) statement can be used to change the position of the next line to be read. A position value of 1 will read the first line in the text file. You can use this trick to read an entire file, then use SEEK to reposition the file pointer to the start of the file, in order to process the data a second time. This is certainly quicker than closing and re-opening the file.

Reading or writing very large text files can cause Out of Memory errors. The reason is that basica allocates a buffer the size of the whole file to `OPEN` by default. If you want to operate on very large files you need to use the option `LEN = bufferSize` of the [OPEN](#open-statement) statement. To navigate in the file, you will then move the **BOF** (or **SOF**, they are synonymous: one meaning **B**eginning **O**f **F**ile the other **S**tart **O**f **F**ile) carret thanks to [SETBOF](#setbof-statement)/[SETSOF](#setsof-statement).

Text files lend themselves to database situations in which the length of individual records is variable. For example, suppose an alumni list had a comments field. Some people may have 100 bytes or more of comments. Others, perhaps most, will have none. Text files handle this problem without wasting disk space.

The `OPEN` statement also provides an optional charset parameter `CHR = charSet$`. This specifies the encoding charset for this file: "UTF-8", "UTF-16" (basica's default), "UTF-16BE", "UTF-16LE", "US-ASCII" or "ISO-8859-1". Since text files consist of text alone, the selected charset is enforced by basica. All data read or written to the file is automatically forced to the selected charset, regardless of the type of variables or expressions used. With binary or zip files, this specification has no effect.

**See also:**
* [OPEN](#open-statement)
* [Binary Files](#binary-files)
* [Zip Files](#zip-files)

Back to [Files](#files)

<!------------------------------------------------------------------------------->
# Binary Files
Binary [files](#files) allow you to treat any file as a numbered sequence of bytes without regard to anything, including the following: charset encoding (ASCII, Unicode), number versus string considerations, record length, carriage returns. With the binary approach to a file problem, you read and write a file by specifying exactly which bytes to read or write.

Flexibility always comes at a price. Binary files require that you do all the work to decide what goes where. Binary may be the best option when dealing with alien files that aren't in [Text](#text-files) format; for example, a file created by a spreadsheet or database product. Of course, you will have to know the precise structure of the file before you can even attempt to break it down into numbers and strings agreeable to basica.

Every file opened in binary mode has an associated position indicator that points to the place in the file that will be read or written to next. Use the [SEEK](#seek-statement) statement to set the position indicator, and the [SEEK](#seek-statement) function to read it.

Data read from or written to binary files can either be [numerals](#variables) (a 64-bit number) or [strings](#variables) which are a collection of 0 or more bytes (a byte has an ASCII value of 0 to 255).

Binary files can be created in the following way:

1. Create the file in `BINARY` mode. To create a file in basica, you must use the [OPEN](#open-statement) statement.
`BINARY` mode has two access options to prepare a file for output:
  * `BINARY WRITE`: If a file does not exist, a new file is created. If a file already exists, its contents are erased, and the file is then treated as a new file.
  * `BINARY APPEND`: If a file does not exist, a new file is created. If a file already exists, basica appends (adds) data at the end of that file.
2. Output data to the file. Use [PUT](#put-statement) to write a numeric or [PUT$](#put-statement-1) to write a string (series of bytes) to a binary file. See [Variables](#variables) for details on numeric Vs string.
3. Close the file. The [CLOSE](#close-statement) statement closes a file after the program has completed all I/O operations.

To read a binary file:

1. First, [OPEN](#open-statement) the file in `BINARY READ` mode/access. This prepares the file for reading.
2. Read data in from the file. Use basica's [GET](#get-statement) or [GET$](#get-statement-1) statements to respectively read a number or a string.
3. Close the file. The [CLOSE](#close-statement) statement closes a file after the program has completed all I/O operations.

**See also:**
* [OPEN](#open-statement)
* [Text Files](#text-files)
* [Zip Files](#zip-files)

Back to [Files](#files)

<!------------------------------------------------------------------------------->
# Zip Files
Zip is an archive [file](#files) format that supports lossless data compression. A zip file may contain one or more files or directories, called "entries", that may have been compressed. Zip files usually have the extension .zip, .gzip, .zip64 (pkware zip), .jar or .apk (Android PacKage, the official format for Android apps). The zip format has been completely standardized, and is used by many programs on many different OSes.

Unlike [text files](#text-files) and [binary files](#binary-files), you can only read or write entries (or "files") to a zip file. Also, a zip file does not support the `APPEND` access method on Android (this is an OS limitation), you can only use `READ` or `WRITE`.

basica has two groups of commands to manipulate zip files:

## zip entries access commands

Zip files are created in the following way:

1. Create the file in `ZIP WRITE` mode thanks to the [OPEN](#open-statement) statement.
2. Output entries to the zip file. Use [ZWRITE](#zwrite-statement) to store a [string](#variables) buffer to an entry.
3. Close the file. The [CLOSE](#close-statement) statement closes a file after the program has completed all I/O operations.

To read a zip file:

1. First, [OPEN](#open-statement) the file in `ZIP READ` mode/access. This prepares the file for reading.
2. Read entries in from the file. Use basica's [ZREAD](#zread-statement) to read an entry into a [string](#variables) buffer.
3. Close the file with [CLOSE](#close-statement).

## zip file descriptor commands

These commands are useful if you want to access a zip file that you did not create (thus its content is unknown to you).

* You can count the number of entries in a zip file with the [ZCOUNT](#zcount-statement) statement.
* And/or you can list the entries inside a zip file with the [ZDIR](#zdir-statement) statement.

With the result of these commands, you can then open the zip file for `ZIP READ` and get each entry's content as desired.

**See also:**
* [OPEN](#open-statement)
* [Text Files](#text-files)
* [Binary Files](#binary-files)

Back to [Files](#files)

<!------------------------------------------------------------------------------->
# OPEN statement
**Purpose:**
Prepare a [file](#files) for reading or writing.

**Syntax:**
> OPEN *file$* FOR **Mode** **Access** AS {#}*fileNum* {LEN = *bufferSize*} {CHR = *charSet$*}

**Remarks:**
The main function of `OPEN` is to associate a file number (*fileNum*) with a file and to prepare that file for reading or writing. This file number is then used, rather than its name, in every statement that refers to the file.

Unlike VB PowerBasic and FreeBasic, there is no `FREEFILE` function to use before calling `OPEN`. In basica, the `OPEN` statement determines alone if the operation failed -in this case *fileNum* will contain `0`- or if it succeeded -in this case *fileNum* will contain the next unused file number. You cannot pick a file number yourself in basica.

An `OPEN` statement is usually balanced by a matching [CLOSE](#close-statement) statement.

The `OPEN` statement comprises the following elements:
* *file$* is a [string expression](#variables) specifying the name of the file to be opened, and may optionally include a path specification. *file$* must respect the exact case of the path + filename. E.g. trying to open "/sdcard/MyFile.PNG" with `OPEN "/SdCard/myfile.png" ...` will **NOT** work. If *file$* is a URL starting with "http://" then an Internet file is opened, else a local file is opened. If no path is specified, the default path ("/sdcard") is used (see [Paths explained](#paths-explained)).

* **Mode** specifies the file organization and style of access (text, binary, or zip) for reading, writing, or appending. **Mode** needs to be specified as one of the following:

Mode | File type | Action
-----|-----------|-------
BINARY | Binary | can be used to read and write any type of file (.txt, .jpg, .pdf, .mp3, etc.). Each command reads or writes one byte or a sequence of bytes as binary data.
TEXT | Text | exclusively used for text (.txt) files. Text files are made up of lines of characters that end in `CHR$(13)` (Carriage Return) and/or `CHR$(10)` (New Line). Each command reads or writes entire lines.
ZIP | Archive | used to read and write archives: .zip, .gzip, .zip64 (pkware zip), .jar and .apk. Each command counts/lists/reads or writes entire files (known as "entries") in the archive.

* **Access** specifies the type of access this process will have to the file, among the following:

Access | Description | Modes concerned
-------|-------------|----------------
READ | Open the file for read operations only | BINARY, TEXT, ZIP
WRITE | Erase the content of the file (file is 0 byte) and opens it for write operations | BINARY, TEXT, ZIP
APPEND | Add data in write mode to an existing file | BINARY, TEXT
**Note that APPEND access is not supported in ZIP mode. This is an Android OS limitation.**

* *fileNum* is a [numeric variable](#variables) destined to store the unique integer value identifying the file.

* *bufferSize* (optional, `BINARY` or `TEXT` modes only) specifies the size of the buffer to be used by basica. The default buffer size, if not specified, is the whole size of the file to `OPEN`. Changing *bufferSize* is an advanced technique that you will rarely need to use. You should only do it when the file is very large, to avoid Out Of Memory errors. In this case you should use a smaller buffer size (minimum size available is 8096 bytes) and move the **BOF**/**SOF** carret (**B**eginning/**S**tart **O**f **F**ile) accordingly. See [SETBOF](#setbof-statement)/[SETSOF](#setsof-statement) statements.

* *charSet$* (optional, `TEXT` mode only) is a string expression specifying the charset encoding to be used. Default is "UTF-16". You can choose among: "UTF-8", "UTF-16", "UTF-16BE", "UTF-16LE", "US-ASCII" and "ISO-8859-1". See [String encoding](#string-encoding).

**Restrictions:**
Attempting to `OPEN` a file for `READ` that does not exist returns a *fileNum* of `0`. It is always a good idea to test that *fileNum* is true (not zero) before proceeding to do read or write operations.

If you try to `OPEN` a nonexistent file for `WRITE` or `APPEND`, a new file is automatically created. For this reason, Internet files may only be opened in `READ` mode.

**See also:**
* [File Commands](#file-commands)
* [Files](#files)

**Examples:**
This program is divided into five procedures. The difference between each procedure is the mode in which the file is opened, and the way the data in the file is manipulated:
```vb
SUB TextWrite()
  ' The file is opened for text write, and some data is
  ' written to it.  If the file exists, it is over-written.
  OPEN "basica.data" FOR TEXT WRITE AS #fileNum
  IF NOT fileNum THEN END "Error opening file for text write"
  IntegerVar = 12345
  TempStr$ = "History is made at night."
  PRINT #fileNum, TempStr$, IntegerVar * 2, TempStr$, IntegerVar \ 2
  CLOSE #fileNum
  PRINT "Text write ok"
END SUB  ' end procedure Text Write

SUB TextAppend()
  ' The file is opened for text append, and data in this case is
  ' added to the end of file. If the file does not exist, it is created.
  OPEN "basica.data" FOR TEXT APPEND AS #fileNum
  IF NOT fileNum THEN END "Error opening file for text append"
  IntegerVar = 32123
  TempStr$ = "I am not a number!"
  PRINT #fileNum, TempStr$, IntegerVar * 0.2
  CLOSE #fileNum
  PRINT "Text append ok"
END SUB  ' end procedure Text Append

SUB TextRead()
  ' The file is opened for text read, and data is read from the file.
  OPEN "basica.data" FOR TEXT READ AS #fileNum
  IF NOT fileNum THEN END "Error opening file for text read"
  LINE INPUT #fileNum, TempStr$
  TempStr$ = ""
  WHILE NOT EOF(#fileNum)  ' check if at end of file
    LINE INPUT #fileNum, a$
    TempStr$ = TempStr$ + a$
  WEND
  PRINT TempStr$
  CLOSE #fileNum
  PRINT "Text read ok"
END SUB  ' end procedure Text Read

SUB BinaryIO()
  ' The file is opened for binary read. SEEK explicitly moves the file pointer
  ' to the end of file to get the last 3 bytes using GET$.
  OPEN "basica.data" FOR BINARY READ AS #fileNum
  IF NOT fileNum THEN END "Error opening file for binary read"
  SEEK #fileNum, LOF(#fileNum) - 2  ' To get bytes 'LOF-2', 'LOF-1' and 'LOF' (3 bytes)
  GET$ #fileNum, 3, ThreeLastChars$
  CLOSE #fileNum
  ' The file is then opened for binary append and the same data is written back
  ' at the end of the file.
  OPEN "basica.data" FOR BINARY APPEND AS #fileNum
  IF NOT fileNum THEN END "Error opening file for binary append"
  FOR i = 1 TO LEN(ThreeLastChars$)
    PUT$ #fileNum, MID$(ThreeLastChars$, i, 1)
  NEXT i
  CLOSE #fileNum
  PRINT "Binary I/O ok"
END SUB  ' end procedure Binary IO

SUB ZipIO()
  ' We open a new archive file for zip write and we put "basica.data" in it.
  GRABFILE basicaData$, "basica.data"
  OPEN "basica.zip" FOR ZIP WRITE AS #fileNum
  IF NOT fileNum THEN END "Error opening file for zip write"
  ZWRITE basicaData$ TO #fileNum, "basica.data"
  CLOSE #fileNum
  ' Then we count the entries in the archive, and we list them.
  ZCOUNT "basica.zip", n_entries : PRINT n_entries ; " entries in basica.zip"
  ZDIR "basica.zip", entries$[]
  FOR i=1 TO UBOUND(entries$[])
    PRINT entries$[i]
  NEXT
  ' Finally we open the archive for zip read and we extract the content of "basica.data"
  OPEN "basica.zip" FOR ZIP READ AS #fileNum
  IF NOT fileNum THEN END "Error opening file for zip read"
  ZREAD #fileNum, "basica.data" TO basicaData$
  PRINT basicaData$
  CLOSE #fileNum
  PRINT "Zip I/O ok"
END SUB  ' end procedure Zip IO

CALL TextWrite()
CALL TextAppend()
CALL TextRead()
CALL BinaryIO()
CALL ZipIO()
```

<!------------------------------------------------------------------------------->
# RETURN (disambiguation)
See:
* [GOSUB/RETURN](#gosub)
* [RETURN result{$}](#function) in a FUNCTION

<!------------------------------------------------------------------------------->
# ITERATE (disambiguation)
See:
* [ITERATE DO](#do) to iterate a DO/{LOOP} UNTIL loop
* [ITERATE FOR](#for) to iterate a FOR/NEXT loop
* [ITERATE WHILE](#while) to iterate a WHILE/WEND loop

<!------------------------------------------------------------------------------->
# INPUT (disambiguation)
See:
* [INPUT](#input-statement) to input text from the console
* [INPUT.BOX](#inputbox-statement) to show a box-input (notepad) dialog
* [INPUT.LINE](#inputline-statement) to show a line-input dialog
* [LINE INPUT](#line-input) to read a line from a TEXT file

<!------------------------------------------------------------------------------->
# END (disambiguation)
See:
* [END](#end) to end the current program and display the console
* [END FUNCTION](#function) to end a FUNCTION declaration
* [END IF](#if-end-if-block) to end an IF block
* [END SELECT](#select-case) to end a SELECT CASE block
* [END SUB](#sub) to end a SUB declaration

<!------------------------------------------------------------------------------->
# EXIT (disambiguation)
See:
* [EXIT](#exit) to exit the program and go back to the Home screen
* [EXIT DO](#do) to exit a DO/UNTIL loop
* [EXIT FOR](#for) to exit a FOR/NEXT loop
* [EXIT FUNCTION](#function) to exit a FUNCTION
* [EXIT SUB](#sub) to exit a SUB
* [EXIT WHILE](#while) to exit a WHILE/WEND loop

<!------------------------------------------------------------------------------->
# PRINT (disambiguation)
See:
* [PRINT](#print-statement) to print a number or string to console
* [PRINT#](#print-statement) to write in a TEXT file

<!------------------------------------------------------------------------------->
# #PERM metastatement
**Purpose:**
Give a certain permission to your compiled program.

**Syntax:**
> #PERM *perm1$*{, *perm2$*{, ...}}

**Remarks:**
*perm1$* and *perm2$* are strings describing the permissions.

Android apps need to request permissions to do sensitive operations, like write to external SD Card, make phone call, access GPS, etc.

As long as you use basica editor to run your programs, you do not need to care about `#PERM` nor any permission, as they were already granted by you, the programmer, to basica at first start.
But if you want to compile your basica program to an APK, you must request each permission the compiled program will need to exercise.
This is done thanks to the `#PERM` metastatement. You can use as many `#PERM` instructions as needed or place several permissions separated by comas on a single `#PERM` line. Usually the metastatements like `#PERM` are placed at the top of your program.

> Use the editor Menu-&gt;`Code`-&gt;`Insert #APP...` to add all compiler metastatements at the top of your program, including all the `#PERM` permissions, then delete the permissions you do not want exercised in your compiled program.

At the time of writing, the permission strings are:

`#PERM` string | Permission detail
---------------|------------------
`"write external storage"` | write files to shared storage
`"read external storage"` | read files from shared storage
`"camera"` | capture photos or video
`"record audio"` | record audio via microphone or STT
`"modify audio settings"` | alter audio volume and routing
`"access fine location"` | read precise GPS coordinates
`"access coarse location"` | read approximate network location
`"body sensors"` | access device sensor data
`"internet"` | open network sockets and HTTP/FTP connections
`"access network state"` | query network connectivity status
`"access wifi state"` | read Wi-Fi connection details
`"change wifi state"` | toggle Wi-Fi state or locks
`"bluetooth"` | connect and communicate over Bluetooth
`"bluetooth admin"` | discover and pair Bluetooth devices
`"call phone"` | initiate phone calls directly
`"read phone state"` | read phone number and call state
`"vibrate"` | trigger device vibration
`"wake lock"` | keep CPU or screen awake
`"system alert window"` | display overlays above other apps

**See also:**
* [Metastatements](#metastatements)

**Examples:**
```vb
' No permission at all needed:
FOR i=1 TO 10
  PRINT i
NEXT
```

```vb
' Write to SD permission needed:
#PERM "write external storage"
OPEN "readme.txt" FOR TEXT WRITE AS #fileNum
PUT$ #fileNum, "Hello, world!"
CLOSE #fileNum
```

<!------------------------------------------------------------------------------->
# CHDIR statement

**Purpose:** Change the current working directory.

**Syntax:**
> CHDIR *path$*

**Remarks:** Sets the current default directory to *path$* for subsequent relative file operations.

**Restrictions:** *path$* must match the exact case of the directory on disk.

**See also:**

* [FILE.ROOT](#fileroot-statement)
* [FILE.DIR](#filedir-statement)
* [FILE.MKDIR](#filemkdir-statement)

**Examples:**

```vb
CHDIR "/sdcard/basica/projects"
```

<!------------------------------------------------------------------------------->
# CLOSE statement

**Purpose:** Close one or more open files.

**Syntax:**
> CLOSE {{#} *fileNum1* {, {#} *fileNum2*} ...}

**Remarks:** Closes the file(s) associated with the specified *fileNum* identifiers and flushes any buffered write data to storage. If no file numbers are given, all currently open files are closed. Replaces RFO BASIC!'s `BYTE.CLOSE`, `TEXT.CLOSE`, and `ZIP.CLOSE`.

**See also:**

* [OPEN](#open-statement)
* [EOF](#eof-function)
* [LOF](#lof-function)
* [SEEK](#seek-statement)

**Examples:**

```vb
OPEN "notes.txt" FOR TEXT READ AS #f1
CLOSE #f1
```

<!------------------------------------------------------------------------------->
# EOF function

**Purpose:** Check whether the file pointer has reached the end of an open file.

**Syntax:**
> isEof = EOF( {#} *fileNum* )

**Remarks:** Returns `1` (true) when the read pointer for *fileNum* has reached the end of the file, or `0` (false) if unread data remains. Replaces RFO BASIC!'s `BYTE.EOF` and `TEXT.EOF`.

**Restrictions:** *fileNum* must refer to a file opened in `BINARY` or `TEXT` mode.

**See also:**

* [OPEN](#open-statement)
* [LOF](#lof-function)
* [SEEK](#seek-statement)
* [LINE INPUT](#line-input-statement)
* [GET](#get-statement)
* [GET$](#get-statement-1)

**Examples:**

```vb
OPEN "notes.txt" FOR TEXT READ AS #f1
WHILE NOT EOF(#f1)
  LINE INPUT #f1, txt$
  PRINT txt$
WEND
CLOSE #f1
```

<!------------------------------------------------------------------------------->
# FILE.COPY statement

**Purpose:** Copy one or more files to a target file or directory.

**Syntax:**
> FILE.COPY *sourceFile$*, *targetFile$*

**Remarks:** Copies *sourceFile$* to *targetFile$*. Supports `*` and `?` wildcards in *sourceFile$* when copying multiple files into a target directory. Replaces RFO BASIC!'s `BYTE.COPY`. *sourceFile$* can be a file hosted on the internet, in this case use its full url.

**Restrictions:** Path and filenames must match exact case. Requires `"write external storage"` permission when writing to shared storage.

**See also:**

* [FILE.RENAME](#filerename-statement)
* [FILE.DELETE](#filedelete-statement)
* [FILE.EXISTS](#fileexists-statement)
* [FILE.EXISTS()](#fileexists-function)

**Examples:**

```vb
FILE.COPY "report.txt", "report_backup.txt"
FILE.COPY "*.txt", "/sdcard/backup/"
```

<!------------------------------------------------------------------------------->
# FILE.DELETE statement

**Purpose:** Delete one or more files or an empty directory.

**Syntax:**
> FILE.DELETE *file$* {, *delete_ok*}

**Remarks:** Follows Dogma 2 by placing the target *file$* before the optional status variable *delete_ok*. Supports `*` and `?` wildcards. If *delete_ok* is provided, it is set to `1` on success or `0` on failure (Dogma 4). Can also be invoked via the `KILL` alias.

**Restrictions:** Directories must be empty before deletion. Path and filenames must match exact case.

**See also:**

* [KILL](#kill-statement)
* [FILE.EXISTS](#fileexists-statement)
* [FILE.EXISTS()](#fileexists-function)
* [FILE.RENAME](#filerename-statement)

**Examples:**

```vb
FILE.DELETE "temp.dat", ok
IF NOT ok THEN PRINT "Delete failed"
```

<!------------------------------------------------------------------------------->
# FILE.DIR statement

**Purpose:** List files and subdirectories matching a path or wildcard pattern.

**Syntax:**
> FILE.DIR *path$*, *entries$[]*

**Remarks:** Populates the 1-based string array *entries$[]* with the names of files and folders found in *path$*. Subdirectory names end with a trailing `"/"` (or `"(d)"` depending on directory flags). Supports `*` and `?` wildcards.

**Restrictions:** *entries$[]* does not need to be pre-dimensioned; `FILE.DIR` allocates it automatically. Path matching is case-sensitive.

**See also:**

* [FILE.EXISTS](#fileexists-statement)
* [FILE.TYPE](#filetype-statement)
* [FILE.ROOT](#fileroot-statement)
* [ZDIR](#zdir-statement)

**Examples:**

```vb
FILE.DIR "/sdcard/*.bas", list$[]
FOR i = 1 TO UBOUND(list$[])
  PRINT list$[i]
NEXT
```

<!------------------------------------------------------------------------------->
# FILE.EXISTS statement

**Purpose:** Check whether a file or directory exists on disk.

**Syntax:**
> FILE.EXISTS *file$*, *exists*

**Remarks:** Follows Dogma 2 by placing the target *file$* before the output variable *exists*. Sets *exists* to `1` if the file or directory exists, or `0` otherwise. Supports `*` and `?` wildcards.

**Restrictions:** Path and filename matching is case-sensitive.

**See also:**

* [FILE.SIZE](#filesize-statement)
* [FILE.TYPE](#filetype-statement)
* [FILE.DIR](#filedir-statement)
* [OPEN](#open-statement)

**Examples:**

```vb
FILE.EXISTS "myData.txt", ok
IF ok THEN PRINT "File exists!"
```

<!------------------------------------------------------------------------------->
# FILE.EXISTS function

**Purpose:** Check whether a file or directory exists on disk.

**Syntax:**
> *exists* = FILE.EXISTS(*file$*)

<!-- TODO: refer to FILE.EXISTS statement -->

<!------------------------------------------------------------------------------->
# FILE.MKDIR statement

**Purpose:** Create a new directory (including any missing parent directories).

**Syntax:**
> FILE.MKDIR *path$*

**Remarks:** Creates the directory specified by *path$*. Can also be invoked via the `MKDIR` alias.

**Restrictions:** Requires `#PERM "write external storage"` permission when creating directories on shared storage.

**See also:**

* [MKDIR](#mkdir-statement)
* [CHDIR](#chdir-statement)
* [FILE.DELETE](#filedelete-statement)
* [FILE.EXISTS](#fileexists-statement)

**Examples:**

```vb
FILE.MKDIR "/sdcard/basica/exports"
```

<!------------------------------------------------------------------------------->
# FILE.RENAME statement

**Purpose:** Rename or move a file or directory.

**Syntax:**
> FILE.RENAME *oldPath$*, *newPath$*

**Remarks:** Renames *oldPath$* to *newPath$*. If *newPath$* specifies a different directory on the same storage volume, the file or directory is moved.

**Restrictions:** Both paths must match exact case.

**See also:**

* [FILE.COPY](#filecopy-statement)
* [FILE.DELETE](#filedelete-statement)
* [FILE.EXISTS](#fileexists-statement)

**Examples:**

```vb
FILE.RENAME "draft.txt", "final.txt"
```

<!------------------------------------------------------------------------------->
# FILE.ROOT statement

**Purpose:** Retrieve the root base directory path used by basica for relative file operations.

**Syntax:**
> FILE.ROOT *root$*

**Remarks:** Stores the current default root path string in *root$*.

**See also:**

* [CHDIR](#chdir-statement)
* [FILE.DIR](#filedir-statement)

**Examples:**

```vb
FILE.ROOT r$
PRINT "Current root: "; r$
```

<!------------------------------------------------------------------------------->
# FILE.SIZE statement

**Purpose:** Retrieve the size of a file in bytes.

**Syntax:**
> FILE.SIZE *file$*, *size*

**Remarks:** Follows Dogma 2 by placing *file$* before the output variable *size*. Sets *size* to the file length in bytes, or `0` if the file does not exist or is empty.

**Restrictions:** *file$* must match exact case. For open files, see `LOF`.

**See also:**

* [LOF](#lof-function)
* [FILE.EXISTS](#fileexists-statement)
* [FILE.TYPE](#filetype-statement)

**Examples:**

```vb
FILE.SIZE "archive.zip", sz
PRINT "Size in bytes: "; sz
```

<!------------------------------------------------------------------------------->
# FILE.SIZE function

**Purpose:** Retrieve the size of a file in bytes.

**Syntax:**
> *size* = FILE.SIZE( *file$* )

**Remarks:** Returns the length of *file$* in bytes, or `0` if the file does not exist or is empty (Dogma 4).

**Restrictions:** *file$* must match exact case. For open files, see [LOF](#lof-function).

**See also:**

* [FILE.SIZE statement](#filesize-statement)
* [LOF](#lof-function)
* [FILE.EXISTS()](#fileexists-function)
* [FILE.TYPE()](#filetype-function)

**Examples:**

```vb
sz = FILE.SIZE("archive.zip")
PRINT "Size in bytes: "; sz
```

<!------------------------------------------------------------------------------->
# FILE.TYPE statement

**Purpose:** Determine whether a path refers to a file, a directory, or does not exist.

**Syntax:**
> FILE.TYPE *file$*, *type*

**Remarks:** Follows Dogma 2 by placing *file$* before the output variable *type*. Returns:
* `0`: path does not exist (Dogma 4)
* `1`: regular file
* `2`: directory

**Restrictions:** *file$* must match exact case.

**See also:**

* [FILE.TYPE function](#filetype-function)
* [FILE.EXISTS](#fileexists-statement)
* [FILE.SIZE](#filesize-statement)
* [FILE.DIR](#filedir-statement)

**Examples:**

```vb
FILE.TYPE "notes", t
IF t = 2 THEN PRINT "It is a directory"
```

<!------------------------------------------------------------------------------->
# FILE.TYPE function

**Purpose:** Determine whether a path refers to a file, a directory, or does not exist.

**Syntax:**
> *type* = FILE.TYPE( *file$* )

**Remarks:** Returns:
* `0`: path does not exist (Dogma 4)
* `1`: regular file
* `2`: directory

**Restrictions:** *file$* must match exact case.

**See also:**

* [FILE.TYPE statement](#filetype-statement)
* [FILE.EXISTS()](#fileexists-function)
* [FILE.SIZE()](#filesize-function)
* [FILE.DIR](#filedir-statement)

**Examples:**

```vb
IF FILE.TYPE("notes") = 1 THEN PRINT "It is a file"
```

<!------------------------------------------------------------------------------->
# GET statement

**Purpose:** Read one or more 64-bit numeric values from an open binary file.

**Syntax:**
> GET {#} *fileNum*, *num1* {, *num2*} ...

**Remarks:** Reads 8-byte IEEE 754 double-precision floating-point numbers sequentially from the current file pointer of *fileNum* and advances the pointer by 8 bytes per number. Replaces RFO BASIC!'s `BYTE.READ.NUMBER`.

**Restrictions:** *fileNum* must be opened in `BINARY READ` mode.

**See also:**

* [OPEN](#open-statement)
* [GET$](#get-statement-1)
* [PUT](#put-statement)
* [SEEK](#seek-statement)

**Examples:**

```vb
OPEN "scores.bin" FOR BINARY READ AS #f1
GET #f1, highScore, lastScore
CLOSE #f1
```

<!------------------------------------------------------------------------------->
# GET$ statement

**Purpose:** Read a fixed number of bytes from an open binary file into a string buffer.

**Syntax:**
> GET$ {#} *fileNum*, *count*, *buffer$*

**Remarks:** Reads *count* bytes starting at the current file pointer of *fileNum* into *buffer$* (ISO-8859-1 byte string) and advances the pointer by *count* bytes. Replaces RFO BASIC!'s `BYTE.READ.BUFFER` and `BYTE.READ.BYTE` (to read individual bytes, inspect `ASCII(MID$(buffer$, i, 1))`).

**Restrictions:** *fileNum* must be opened in `BINARY READ` mode.

**See also:**

* [OPEN](#open-statement)
* [GET](#get-statement)
* [PUT$](#put-statement-1)
* [SEEK](#seek-statement)

**Examples:**

```vb
OPEN "header.bin" FOR BINARY READ AS #f1
GET$ #f1, 4, magic$
CLOSE #f1
```

<!------------------------------------------------------------------------------->
# GRABFILE statement

**Purpose:** Read the entire contents of a file into a single string variable.

**Syntax:**
> GRABFILE *result$*, *path$*{, *unicode_flag*}

**Remarks:** Opens *path$*, reads all of its contents into *result$*, and closes the file in one step.

* If *unicode_flag* is omitted or `0` (default), the file is read as a raw binary/ASCII byte string (`ISO-8859-1`).
* If *unicode_flag* is non-zero, the file is decoded as UTF-8 text.
* If the file cannot be found or read, *result$* is set to `""` and an error message is recorded in [ERROR$()](#error).

**Restrictions:** *path$* must match the exact case of the file on disk. Reading very large files may exhaust available memory.

**See also:**

* [OPEN](#open-statement)
* [GRABURL](#graburl-statement)
* [ZREAD](#zread-statement)

**Examples:**

```vb
GRABFILE content$, "config.txt", 1
PRINT content$
```

<!------------------------------------------------------------------------------->
# KILL statement

**Purpose:** Delete one or more files.

**Syntax:**
> KILL *file$*

**Remarks:** Standard BASIC alias for `FILE.DELETE`. Deletes the file(s) matching *file$*. Supports `*` and `?` wildcards.

**Restrictions:** *file$* must match exact case.

**See also:**
* [FILE.DELETE](#filedelete-statement)
* [FILE.EXISTS](#fileexists-statement)

**Examples:**
```vb
KILL "*.tmp"
```

<!------------------------------------------------------------------------------->
# LINE INPUT statement

**Purpose:** Read a single line of text from an open TEXT file.

**Syntax:**
> LINE INPUT # *fileNum*, *line$*

**Remarks:** Replaces RFO BASIC!'s `TEXT.READLN`. Reads characters from the current file pointer position of *fileNum* up to the next line terminator (`CHR$(10)`, `CHR$(13)`, or `CHR$(10,13)`), stores the resulting string (without the line terminator) into *line$*, and advances the file pointer past the terminator.

**Restrictions:** *fileNum* must refer to a file opened with `OPEN ... FOR TEXT READ`. The `#` prefix before *fileNum* is required.

**See also:**

* [OPEN](#open-statement)
* [CLOSE](#close-statement)
* [EOF](#eof-function)
* [PRINT#](#print-statement)
* [INPUT](#input-statement)

**Examples:**

```vb
OPEN "notes.txt" FOR TEXT READ AS #f
IF f THEN
  WHILE NOT EOF(#f)
    LINE INPUT #f, txt$
    PRINT txt$
  WEND
  CLOSE #f
END IF
```

<!------------------------------------------------------------------------------->
# LOF function

**Purpose:** Return the total length (in bytes) of an open file.

**Syntax:**
> length = LOF( {#} *fileNum* )

**Remarks:** Returns the total byte size of the file associated with *fileNum*. Unlike `FILE.SIZE` (which queries a file path on disk), `LOF` operates on an already open file handle and reflects any data written during the current session.

**Restrictions:** *fileNum* must refer to an open `BINARY` or `TEXT` file. Not supported for `ZIP` archives.

**See also:**

* [OPEN](#open-statement)
* [SEEK](#seek-function)
* [EOF](#eof-function)
* [FILE.SIZE](#filesize-statement)

**Examples:**

```vb
OPEN "data.bin" FOR BINARY READ AS #f
PRINT "File length: "; LOF(#f); " bytes"
CLOSE #f
```

<!------------------------------------------------------------------------------->
# MKDIR statement

**Purpose:** Create a new directory (folder) on the file system.

**Syntax:**
> MKDIR *dir$*

**Remarks:** Alias for `FILE.MKDIR`. Creates the directory specified by *dir$*, including any missing parent directories along the path. Path names are case-sensitive (Dogma 5).

**Restrictions:** Requires `#PERM "write external storage"` when creating directories outside the app's private storage.

**See also:**

* [FILE.MKDIR](#filemkdir-statement)
* [CHDIR](#chdir-statement)
* [FILE.DELETE](#filedelete-statement)
* [FILE.EXISTS](#fileexists-statement)

**Examples:**

```vb
#PERM "write external storage"
MKDIR "MyApp/Saves"
```

<!------------------------------------------------------------------------------->
# PRINT# statement

**Purpose:** Write text or numeric data as a line to an open TEXT file.

**Syntax:**
> PRINT # *fileNum* {, *expr1* { , | ; *expr2* } ... }

**Remarks:** Replaces RFO BASIC!'s `TEXT.WRITELN`. Converts numeric expressions to strings and writes all expressions to *fileNum* using the file's configured charset (default `"UTF-16"`).

- Separating items with a comma `,` inserts a tab character (`CHR$(9)`) between values.
- Separating items with a semicolon `;` concatenates values directly without spaces.
- Ending the statement with a trailing `;` suppresses the automatic newline (`CHR$(10)`) at the end of the line.

**Restrictions:** *fileNum* must refer to a file opened with `OPEN ... FOR TEXT WRITE` or `TEXT APPEND`. The `#` prefix is required.

**See also:**

* [OPEN](#open-statement)
* [CLOSE](#close-statement)
* [LINE INPUT](#line-input-statement)
* [PRINT](#print-disambiguation)

**Examples:**

```vb
OPEN "log.txt" FOR TEXT WRITE AS #f
PRINT #f, "Score:"; 100
PRINT #f, "Player", "Alice"
CLOSE #f
```

<!------------------------------------------------------------------------------->
# PUT statement

**Purpose:** Write one or more 64-bit numeric values to an open BINARY file.

**Syntax:**
> PUT {#} *fileNum*, *num1* {, *num2*} ...

**Remarks:** Replaces RFO BASIC!'s `BYTE.WRITE.NUMBER`. Writes each numeric value in big-endian 64-bit IEEE 754 double-precision format (8 bytes per number) at the current file pointer position, advancing the pointer by 8 bytes per number.

**Restrictions:** *fileNum* must refer to a file opened with `OPEN ... FOR BINARY WRITE` or `BINARY APPEND`.

**See also:**

* [OPEN](#open-statement)
* [GET](#get-statement)
* [PUT$](#put-statement-1)
* [SEEK](#seek-statement)

**Examples:**

```vb
OPEN "scores.bin" FOR BINARY WRITE AS #f
PUT #f, 42, 3.14159
CLOSE #f
```

<!------------------------------------------------------------------------------->
# PUT$ statement

**Purpose:** Write a string (sequence of raw bytes) to an open BINARY file.

**Syntax:**
> PUT$ {#} *fileNum*, *buffer$*

**Remarks:** Replaces RFO BASIC!'s `BYTE.WRITE.BUFFER` (and `BYTE.WRITE.BYTE` when combined with `CHR$()`). Writes the raw byte content of *buffer$* starting at the current file pointer position and advances the pointer by `LEN(buffer$)` bytes.

**Restrictions:** *fileNum* must refer to a file opened with `OPEN ... FOR BINARY WRITE` or `BINARY APPEND`.

**See also:**

* [OPEN](#open-statement)
* [GET$](#get-statement-1)
* [PUT](#put-statement)
* [CHR$](#chr-function)

**Examples:**

```vb
OPEN "header.bin" FOR BINARY WRITE AS #f
PUT$ #f, "MAG" + CHR$(1, 0)
CLOSE #f
```

<!------------------------------------------------------------------------------->
# SEEK statement

**Purpose:** Move the read/write file pointer to a specific byte position in an open file.

**Syntax:**
> SEEK {#} *fileNum*, *position*

**Remarks:** Replaces RFO BASIC!'s `BYTE.POSITION.SET` and `TEXT.POSITION.SET`. Following Dogma 4, *position* is 1-based (`1` moves the pointer to the very first byte of the file). Moving past the current end of file extends the file when writing.

**Restrictions:** *fileNum* must refer to an open `BINARY` or `TEXT` file. *position* must be `>= 1`.

**See also:**

* [SEEK (function)](#seek-function)
* [LOF](#lof-function)
* [SETBOF](#setbof-statement)
* [SETEOF](#seteof-statement)

**Examples:**

```vb
OPEN "data.bin" FOR BINARY READ AS #f
SEEK #f, 1 ' Rewind to start of file
CLOSE #f
```

<!------------------------------------------------------------------------------->
# SEEK function

**Purpose:** Return the current byte position of the file pointer in an open file.

**Syntax:**
> position = SEEK( {#} *fileNum* )

**Remarks:** Replaces RFO BASIC!'s `BYTE.POSITION.GET` and `TEXT.POSITION.GET`. Returns a 1-based byte offset (`1` indicates the start of the file).

**Restrictions:** *fileNum* must refer to an open `BINARY` or `TEXT` file.

**See also:**

* [SEEK (statement)](#seek-statement)
* [LOF](#lof-function)
* [EOF](#eof-function)

**Examples:**

```vb
OPEN "data.bin" FOR BINARY READ AS #f
GET$ #f, 10, chunk$
PRINT "Current pointer: "; SEEK(#f) ' Prints 11
CLOSE #f
```

<!------------------------------------------------------------------------------->
# SETBOF statement

**Purpose:** Set the Beginning-Of-File (Start-Of-File) sliding window offset for large buffered files.

**Syntax:**
> SETBOF {#} *fileNum*, *position*

**Remarks:** Replaces RFO BASIC!'s `BYTE.POSITION.MARK` and `TEXT.POSITION.MARK`. `SETSOF` is an exact synonym for `SETBOF`. When opening very large files with `OPEN ... LEN = bufferSize`, `SETBOF` shifts the active memory buffer window so that *position* (1-based) becomes the start of the loaded buffer, preventing Out Of Memory errors.

**Restrictions:** *fileNum* must refer to an open `BINARY` or `TEXT` file. *position* must be `>= 1`.

**See also:**

* [SETSOF](#setsof-statement)
* [SETEOF](#seteof-statement)
* [OPEN](#open-statement)
* [SEEK](#seek-statement)

**Examples:**

```vb
OPEN "huge.dat" FOR BINARY READ AS #f LEN = 16384
SETBOF #f, 65537 ' Slide buffer window to byte 65537
GET$ #f, 100, chunk$
CLOSE #f
```

<!------------------------------------------------------------------------------->
# SETEOF statement

**Purpose:** Truncate an open file at the current file pointer position.

**Syntax:**
> SETEOF {#} *fileNum*

**Remarks:** Replaces RFO BASIC!'s `BYTE.TRUNCATE`. Cuts off all data after the current `SEEK(#fileNum)` position, setting the new end-of-file to the current pointer. Use `SEEK` first to position the pointer at the desired new length.

**Restrictions:** *fileNum* must refer to a file opened for `WRITE` or `APPEND`.

**See also:**

* [SEEK](#seek-statement)
* [LOF](#lof-function)
* [SETBOF](#setbof-statement)

**Examples:**

```vb
OPEN "data.bin" FOR BINARY APPEND AS #f
SEEK #f, 51 ' Keep the first 50 bytes
SETEOF #f
CLOSE #f
```

<!------------------------------------------------------------------------------->
# SETSOF statement

**Purpose:** Set the Start-Of-File sliding window offset for large buffered files.

**Syntax:**
> SETSOF {#} *fileNum*, *position*

**Remarks:** Exact synonym for `SETBOF` (Start-Of-File vs. Beginning-Of-File). See `SETBOF` for full details.

**Restrictions:** *fileNum* must refer to an open `BINARY` or `TEXT` file. *position* must be `>= 1`.

**See also:**

* [SETBOF](#setbof-statement)
* [SETEOF](#seteof-statement)
* [OPEN](#open-statement)

**Examples:**

```vb
OPEN "huge.dat" FOR BINARY READ AS #f LEN = 16384
SETSOF #f, 1
CLOSE #f
```

<!------------------------------------------------------------------------------->
# UNZIP statement

**Purpose:** Extract all entries from a ZIP archive into a destination folder.

**Syntax:**
> UNZIP *zipFile$* TO *folder$*

**Remarks:** Extracts the entire contents of *zipFile$* into *folder$*, preserving internal subdirectory paths and creating *folder$* if it does not already exist. File paths are case-sensitive (Dogma 5).

**Restrictions:** Requires `#PERM "write external storage"` when extracting outside app-private storage. *zipFile$* must exist and be a valid ZIP archive.

**See also:**

* [ZIP](#zip-statement)
* [ZCOUNT](#zcount-statement)
* [ZDIR](#zdir-statement)
* [ZREAD](#zread-statement)
* [OPEN](#open-statement)

**Examples:**

```vb
#PERM "write external storage"
UNZIP "assets.zip" TO "MyApp/Assets"
```

<!------------------------------------------------------------------------------->
# ZCOUNT statement

**Purpose:** Count the number of entries inside a ZIP archive.

**Syntax:**
> ZCOUNT *zip$*, *n_entries*

**Remarks:** Replaces RFO BASIC!'s `ZIP.COUNT`. Opens *zip$* briefly to count all files and directory entries within the archive and stores the total in *n_entries*. Follows Dogma 2 by placing the target file *zip$* before the output variable *n_entries*.

**Restrictions:** *zip$* must exist and be a valid ZIP archive. Path matching is case-sensitive (Dogma 5).

**See also:**

* [ZDIR](#zdir-statement)
* [ZREAD](#zread-statement)
* [ZWRITE](#zwrite-statement)
* [ZIP](#zip-statement)
* [UNZIP](#unzip-statement)

**Examples:**

```vb
ZCOUNT "pack.zip", count
PRINT "Archive contains "; count; " entries."
```

<!------------------------------------------------------------------------------->
# ZDIR statement

**Purpose:** List all entry names inside a ZIP archive into a string array.

**Syntax:**
> ZDIR *zip$*, *entries$[]*

**Remarks:** Replaces RFO BASIC!'s `ZIP.DIR`. Dynamically dimensions (or redimensions) *entries$[]* starting at index 1 (Dogma 4) and fills it with the relative path/filename of every entry in *zip$*. Follows Dogma 2 by placing the target file *zip$* before the output array *entries$[]*.

**Restrictions:** *entries$[]* must be a 1-dimensional string array variable. If the archive is empty or invalid, *entries$[]* is not populated.

**See also:**

* [ZCOUNT](#zcount-statement)
* [ZREAD](#zread-statement)
* [ZWRITE](#zwrite-statement)
* [OPEN](#open-statement)

**Examples:**

```vb
ZDIR "pack.zip", items$[]
FOR i = 1 TO UBOUND(items$[])
  PRINT items$[i]
NEXT i
```

<!------------------------------------------------------------------------------->
# ZIP statement

**Purpose:** Compress an entire folder into a ZIP archive.

**Syntax:**
> ZIP *folder$* TO *zipFile$*

**Remarks:** Recursively archives all files and subdirectories inside *folder$* into *zipFile$*. If *zipFile$* already exists, it is overwritten. Paths are case-sensitive (Dogma 5).

**Restrictions:** Requires `#PERM "write external storage"` when writing outside app-private storage. *folder$* must exist.

**See also:**

* [UNZIP](#unzip-statement)
* [ZWRITE](#zwrite-statement)
* [ZCOUNT](#zcount-statement)
* [ZDIR](#zdir-statement)
* [OPEN](#open-statement)

**Examples:**

```vb
#PERM "write external storage"
ZIP "MyApp/Saves" TO "backup.zip"
```

<!------------------------------------------------------------------------------->
# ZREAD statement

**Purpose:** Extract a single named entry from an open ZIP archive into a string buffer.

**Syntax:**
> ZREAD {#} *fileNum*, *entry$* TO *buffer$*

**Remarks:** Replaces RFO BASIC!'s `ZIP.READ` with a clearer source-to-destination syntax. Reads the uncompressed data of *entry$* from the archive opened as *fileNum* into *buffer$*.

**Restrictions:** *fileNum* must be opened with `OPEN ... FOR ZIP READ`. *entry$* must match the exact case and internal path of the entry inside the archive.

**See also:**

* [OPEN](#open-statement)
* [CLOSE](#close-statement)
* [ZWRITE](#zwrite-statement)
* [ZCOUNT](#zcount-statement)
* [ZDIR](#zdir-statement)
* [UNZIP](#unzip-statement)

**Examples:**

```vb
OPEN "pack.zip" FOR ZIP READ AS #z
IF z THEN
  ZREAD #z, "config.ini" TO cfg$
  PRINT cfg$
  CLOSE #z
END IF
```

<!------------------------------------------------------------------------------->
# ZWRITE statement

**Purpose:** Write a string buffer as a named entry into an open ZIP archive.

**Syntax:**
> ZWRITE *buffer$* TO {#} *fileNum*, *entry$*

**Remarks:** Replaces RFO BASIC!'s `ZIP.WRITE` with a clearer source-to-destination syntax. Compresses the bytes in *buffer$* and stores them under the entry name *entry$* inside the ZIP archive associated with *fileNum*.

**Restrictions:** *fileNum* must be opened with `OPEN ... FOR ZIP WRITE`. Note that Android does not support `ZIP APPEND`.

**See also:**

* [OPEN](#open-statement)
* [CLOSE](#close-statement)
* [ZREAD](#zread-statement)
* [ZIP](#zip-statement)

**Examples:**

```vb
OPEN "pack.zip" FOR ZIP WRITE AS #z
IF z THEN
  ZWRITE "Hello ZIP!" TO #z, "readme.txt"
  CLOSE #z
END IF
```

<!------------------------------------------------------------------------------->
# INSTR function
**Purpose:**
Search a [string](#variable-types) for the existence of a second string.

**Syntax:**
> y = INSTR( {*Position*,} *main$*, *sub$* )

**Remarks:**
`INSTR` returns the position of *sub$* within *main$* starting at *Position*. `INSTR` has a (clearer) refactor: the [IS_IN](#is_in-function) function.

Appart from the different name and order of parameters, `INSTR` behaves exactly the same as `IS_IN`, so please refer to the [IS_IN](#is_in-function) function for details of use.

**See also:**
* [IS_IN](#is_in-function) (refactor)
* [JOIN](#join) and [JOIN.ALL](#join-all)
* [LCASE$](#lcase) and [UCASE$](#ucase)
* [LEFT$](#left), [RIGHT$](#right) and [MID$](#mid)
* [SPLIT](#split) and [SPLIT.ALL](#split-all)
* [TALLY](#tally-function)
* [TRIM$](#trim), [LTRIM$](#ltrim) and [RTRIM$](#rtrim)
* [WORD$](#word)

**Examples:**
```vb
e$ = "abc123def456def456abc123"
PRINT "e$ = " + e$
p$ = "1  4  7  0  3  6  9  2"
PRINT "     " + p$

i = INSTR(e$, "def")
PRINT "INSTR(e$, ""def"") = "; i

i = INSTR(-1, e$, "def")
PRINT "INSTR(-1, e$, ""def"") = "; i

i = INSTR(6, e$, "3")
PRINT "INSTR(6, e$, ""3"") = "; i

i = INSTR(7, e$, "3")
PRINT "INSTR(7, e$, ""3"") = "; i

i = INSTR(-1, e$, "3")
PRINT "INSTR(-1, e$, ""3"") = "; i

i = INSTR(-2, e$, "3")
PRINT "INSTR(-2, e$, ""3"") = "; i
```

<!------------------------------------------------------------------------------->
# IS_IN function
**Purpose:**
Search a [string](#variable-types) for the existence of a second string.

**Syntax:**
> y = IS_IN( sub$, main$ {,*Position*} )

**Remarks:**
`IS_IN` returns the position of *sub$* within *main$*. The return value is indexed to `1`, while `0` means "not found". `IS_IN` is a more easy-to-read refactor of [INSTR](#instr-function) because it complies with basica's second [dogma](#dogmata):

> the command names should always indicate the order of the parameters

`IS_IN(sub$, main$)` must be read "IS `sub$` IN `main$` ?".
The answer is either "no" (`IS_IN` returns `0`) or "yes" (`IS_IN` returns the index of the match.)

`IS_IN(sub$, main$, Position)` must be read "IS `sub$` IN `main$`, STARTING AT `Position` ?".

* *Position* specifies the character position to begin the search. If *Position* is `1` or greater, *main$* is searched left to right. The value `1` starts at the first character, `2` the second, etc. If *Position* is `-1` or less, *main$* is searched from right to left. The value `-1` starts at the last character, `-2` the second to last, etc. If *Position* is not given, the default value of `+1` is assumed.

```vb
x = IS_IN("y", "xyz")  ' returns 2
x = IS_IN("a", "xyz")  ' returns 0
a$ = "My Dog" : b$ = " "
x = IS_IN(b$, a$)      ' returns 3
```

**It is important to note that in all cases, even when *Position* is negative, the return value of `IS_IN` is the absolute position of the match, from left to right, starting with the first character.**

`IS_IN` is case-sensitive, meaning that upper-case and lower-case letters must match exactly in *sub$* and *main$*. If you want to do a case-**in**sensitive search, use `IS_IN(LCASE$(sub$), LCASE$(main$))`.

**Restrictions:**
Special search terms are evaluated in this sequence:

1. If *Position* is zero, or beyond the length of *main$*, the value `0` is returned.
2. If *main$* is an empty string `""`, the value `0` is returned.
3. If *sub$* is an empty string `""`, the absolute *Position* value (default of `1`) is returned.

**See also:**
* [INSTR](#instr-function) (legacy)
* [JOIN](#join) and [JOIN.ALL](#join-all)
* [LCASE$](#lcase) and [UCASE$](#ucase)
* [LEFT$](#left), [RIGHT$](#right) and [MID$](#mid)
* [SPLIT](#split) and [SPLIT.ALL](#split-all)
* [TALLY](#tally-function)
* [TRIM$](#trim), [LTRIM$](#ltrim) and [RTRIM$](#rtrim)
* [WORD$](#word)

**Examples:**
```vb
e$ = "abc123def456def456abc123"
PRINT "e$ = " + e$
p$ = "1  4  7  0  3  6  9  2"
PRINT "     " + p$

i = IS_IN("def", e$)
PRINT "IS_IN(""def"", e$) = "; i

i = IS_IN("def", e$, -1)
PRINT "IS_IN(""def"", e$, -1) = "; i

i = IS_IN("3", e$, 6)
PRINT "IS_IN(""3"", e$, 6) = "; i

i = IS_IN("3", e$, 7)
PRINT "IS_IN(""3"", e$, 7) = "; i

i = IS_IN("3", e$, -1)
PRINT "IS_IN(""3"", e$, -1) = "; i

i = IS_IN("3", e$, -2)
PRINT "IS_IN(""3"", e$, -2) = "; i
```
<!------------------------------------------------------------------------------->
# PARSE$ function
**Purpose:**
Extract a delimited field from a [string](#variable-types) by its 1-based position.

**Syntax:**
> field$ = PARSE$( *string$* {, *delimiter$*}, *index* )

**Remarks:**
`PARSE$` splits *string$* using any character found in *delimiter$* (default `","` if omitted or empty) and returns the *index*-th field (1-based). Unlike [WORD$](#word) (which skips consecutive whitespace by default), `PARSE$` preserves empty fields between adjacent delimiters—making it ideal for CSV and structured records.

* If *index* is positive (`1`, `2`, ...), fields are counted from left to right.
* If *index* is negative (`-1`, `-2`, ...), fields are counted from right to left (`-1` returns the last field).
* If *string$* is empty, *index* is `0`, or *index* is out of range, `PARSE$` returns `""`.

**See also:**
* [PARSECOUNT](#parsecount-function)
* [TALLY](#tally-function)
* [WORD$](#word)
* [SPLIT](#split)

**Examples:**
```vb
csv$ = "Alice,,Paris,France"
PRINT PARSE$(csv, 1)      ' "Alice"
PRINT PARSE$(csv, 2)      ' ""
PRINT PARSE$(csv, -1)     ' "France"

rec$ = "a=10;b=20"
PRINT PARSE$(rec, "=;", 2) ' "10"
```

<!------------------------------------------------------------------------------->
# PARSECOUNT function
**Purpose:**
Count the number of delimited fields in a [string](#variable-types).

**Syntax:**
> count = PARSECOUNT( *string$* {, *delimiter$*} )

**Remarks:**
`PARSECOUNT` returns the total number of fields separated by any character in *delimiter$* (default `","` if omitted or empty). If *string$* is empty `""`, `PARSECOUNT` returns `0`.

**See also:**
* [PARSE$](#parse-function)
* [TALLY](#tally-function)
* [SPLIT](#split)

**Examples:**
```vb
csv$ = "Alice,,Paris,France"
PRINT PARSECOUNT(csv$)      ' prints 4
PRINT PARSECOUNT("")        ' prints 0
```

<!------------------------------------------------------------------------------->
# TALLY function
**Purpose:**
Count how many times a substring occurs inside a [string](#variable-types).

**Syntax:**
> count = TALLY( *main$*, *sub$* )

**Remarks:**
`TALLY` counts non-overlapping occurrences of *sub$* inside *main$* (case-sensitive). Returns `0` if either *main$* or *sub$* is empty `""`.

**See also:**
* [IS_IN](#is_in-function)
* [INSTR](#instr-function)
* [PARSECOUNT](#parsecount-function)
* [REPLACE$](#replace)

**Examples:**
```vb
PRINT TALLY("banana", "an")   ' prints 2
PRINT TALLY("aaaa", "aa")     ' prints 2 (non-overlapping)
```

<!------------------------------------------------------------------------------->
# CON.COLORS statement
**Purpose:**
Set the text foreground, text background, and empty-area colors of the [console](#console-commands).

**Syntax:**
> CON.COLORS {*fg$*} {, *bg$*} {, *void$*}

**Remarks:**
Each color string can be a named color (e.g., `"white"`, `"black"`, `"#FF00FF00"`) or omitted to keep its current value.
* *fg$*: foreground text color.
* *bg$*: background color behind printed text lines.
* *void$*: background color of the unused console area below printed text.

**See also:**
* [CON.SHOW.EMPTY](#conshowempty-statement)
* [CON.SHOW.LINES](#conshowlines-statement)
* [CON.SET](#con-set)

**Examples:**
```vb
CON.COLORS "lime", "black", "black"
PRINT "Matrix console ready!"
```

<!------------------------------------------------------------------------------->
# CON.FONT.SIZE statement
**Purpose:**
Set the font size (in points) of the [console](#console-commands).

**Syntax:**
> CON.FONT.SIZE *size*

**Remarks:**
Changes the text size used for subsequent [PRINT](#print) output on the console.

**See also:**
* [CON.FONT.TYPE](#confonttype-statement)
* [CON.SET](#con-set)

**Examples:**
```vb
CON.FONT.SIZE 18
PRINT "Larger console text"
```

<!------------------------------------------------------------------------------->
# CON.FONT.TYPE statement
**Purpose:**
Set the font typeface of the [console](#console-commands).

**Syntax:**
> CON.FONT.TYPE *typeface$* | *fontPtr*

**Remarks:**
*typeface$* can be `"default"`, `"monospace"`, `"sans"`, or `"serif"`, or a numeric *fontPtr* loaded with [FONT.LOAD](#font-load).

**See also:**
* [CON.FONT.SIZE](#confontsize-statement)
* [FONT.LOAD](#font-load)

**Examples:**
```vb
CON.FONT.TYPE "monospace"
PRINT "Aligned columns: 12345"
```

<!------------------------------------------------------------------------------->
# CON.HIDE_NAVBAR statement
**Purpose:**
Hide or show the Android system navigation bar in [console](#console-commands) mode.

**Syntax:**
> CON.HIDE_NAVBAR {*flag*}

**Remarks:**
Replaces hBasic's `@@hide_navbar` directive. If *flag* is omitted or non-zero, the system navigation bar is hidden. Pass `0` to restore the navigation bar.

**See also:**
* [CON.HIDE_STATUSBAR](#conhide_statusbar-statement)
* [CON.HIDE_TITLE](#conhide_title-statement)
* [CON.IMMERSIVE](#conimmersive-statement)

**Examples:**
```vb
CON.HIDE_NAVBAR
PRINT "Navigation bar hidden"
```

<!------------------------------------------------------------------------------->
# CON.HIDE_STATUSBAR statement
**Purpose:**
Hide or show the Android top status bar in [console](#console-commands) mode.

**Syntax:**
> CON.HIDE_STATUSBAR {*flag*}

**Remarks:**
Replaces hBasic's `@@hide_statusbar` directive. If *flag* is omitted or non-zero, the status bar is hidden. Pass `0` to show it again.

**See also:**
* [CON.HIDE_NAVBAR](#conhide_navbar-statement)
* [CON.HIDE_TITLE](#conhide_title-statement)
* [CON.IMMERSIVE](#conimmersive-statement)

**Examples:**
```vb
CON.HIDE_STATUSBAR
PRINT "Full-height console"
```

<!------------------------------------------------------------------------------->
# CON.HIDE_TITLE statement
**Purpose:**
Hide or show the top title bar (action bar) in [console](#console-commands) mode.

**Syntax:**
> CON.HIDE_TITLE {*flag*}

**Remarks:**
Replaces hBasic's `@@hide_actionbar` directive. If *flag* is omitted or non-zero, the console header bar is hidden. Pass `0` (or call [CON.TITLE](#con-title)) to show it again.

**See also:**
* [CON.TITLE](#con-title)
* [CON.HIDE_STATUSBAR](#conhide_statusbar-statement)
* [CON.HIDE_NAVBAR](#conhide_navbar-statement)
* [CON.IMMERSIVE](#conimmersive-statement)

**Examples:**
```vb
CON.HIDE_TITLE
PRINT "Title bar hidden"
```

<!------------------------------------------------------------------------------->
# CON.IMMERSIVE statement
**Purpose:**
Enable or disable full-screen immersive mode in [console](#console-commands) mode.

**Syntax:**
> CON.IMMERSIVE {*flag*}

**Remarks:**
Replaces hBasic's `@@immersive` directive. When enabled (*flag* omitted or non-zero), both the status bar and navigation bar are hidden and the console expands edge-to-edge. Pass `0` to exit immersive mode.

**See also:**
* [CON.HIDE_STATUSBAR](#conhide_statusbar-statement)
* [CON.HIDE_NAVBAR](#conhide_navbar-statement)
* [CON.HIDE_TITLE](#conhide_title-statement)

**Examples:**
```vb
CON.IMMERSIVE
CON.HIDE_TITLE
PRINT "True full-screen console!"
```

<!------------------------------------------------------------------------------->
# CON.ORIENTATION statement
**Purpose:**
Set the screen orientation in [console](#console-commands) mode.

**Syntax:**
> CON.ORIENTATION *orientation*

**Remarks:**
Sets the screen orientation mode:
* `-1`: automatic (follow device sensor)
* `0`: landscape
* `1`: portrait
* `2`: reverse landscape
* `3`: reverse portrait

**See also:**
* [GR.ORIENTATION](#gr-orientation)
* [HTML.ORIENTATION](#html-orientation)

**Examples:**
```vb
CON.ORIENTATION 0 ' force landscape
```

<!------------------------------------------------------------------------------->
# CON.SHOW.EMPTY statement
**Purpose:**
Choose whether the unused area of the [console](#console-commands) uses the text background color or the divider line color.

**Syntax:**
> CON.SHOW.EMPTY *flag*

**Remarks:**
If *flag* is non-zero, the empty area below printed lines matches the text background color. If *flag* is `0`, it matches the divider line color.

**See also:**
* [CON.COLORS](#concolors-statement)
* [CON.SHOW.LINES](#conshowlines-statement)

**Examples:**
```vb
CON.SHOW.EMPTY 1
```

<!------------------------------------------------------------------------------->
# CON.SHOW.LINES statement
**Purpose:**
Show or hide horizontal divider lines between [console](#console-commands) rows, optionally setting their color.

**Syntax:**
> CON.SHOW.LINES *flag* {, *lineColor$*}

**Remarks:**
If *flag* is non-zero, 1-pixel horizontal dividers are drawn between console lines; `0` hides them. Optionally specify *lineColor$* to change the divider color.

**See also:**
* [CON.COLORS](#concolors-statement)
* [CON.SHOW.EMPTY](#conshowempty-statement)

**Examples:**
```vb
CON.SHOW.LINES 1, "gray"
```

<!------------------------------------------------------------------------------->
# REMOVE$ function
**Purpose:**
Remove all occurrences of a substring from a [string](#variable-types).

**Syntax:**
> result$ = REMOVE$( *main$*, *sub$* )

**Remarks:**
`REMOVE$` returns a copy of *main$* with every occurrence of *sub$* removed. This is equivalent to calling `REPLACE$(main$, sub$, "")`.

* Matching is case-sensitive.
* If *sub$* is empty `""` or not found in *main$*, *main$* is returned unchanged.

**See also:**
* [REPLACE$](#replace)
* [TRIM$](#trim), [LTRIM$](#ltrim) and [RTRIM$](#rtrim)
* [TALLY](#tally-function)

**Examples:**
```vb
PRINT REMOVE$("Hello, World!", "o")     ' prints "Hell, Wrld!"
PRINT REMOVE$("123-456-789", "-")       ' prints "123456789"
PRINT REMOVE$("Test", "")               ' prints "Test"
```

<!------------------------------------------------------------------------------->
# SPACE$ function
**Purpose:**
Create a [string](#variable-types) consisting of a specified number of space characters.

**Syntax:**
> result$ = SPACE$( *count* )

**Remarks:**
`SPACE$` returns a string of *count* ASCII space characters (`CHR$(32)`). If *count* is `0`, an empty string `""` is returned.

**Restrictions:**
*count* must be greater than or equal to `0`, or a runtime error is generated.

**See also:**
* [CHR$](#chr)
* [LEN](#len)
* [STRING$](#string)

**Examples:**
```vb
s$ = "Left" + SPACE$(5) + "Right"
PRINT "["; s$; "]"              ' prints "[Left     Right]"
PRINT LEN(SPACE$(10))           ' prints 10
```

<!------------------------------------------------------------------------------->
# INPUT statement
**Purpose:**
Prompt the user to enter a string or numeric value directly on the [console](#console-commands).

**Syntax:**
> INPUT {*prompt$* ,|;} *result*{$} {, *title$*} {, *backkey*}

**Remarks:**
`INPUT` displays an optional *prompt$* at the bottom of the console, opens the soft keyboard, and waits until the user confirms their entry. The prompt and entered text are then appended to the console output.

* *prompt$* (optional): a string expression displayed before the input field.
  * If followed by a comma `,`, *prompt$* is displayed exactly as given.
  * If followed by a semicolon `;`, `"? "` is automatically appended to *prompt$* (matching QBasic, PowerBasic, and FreeBasic behavior).
* *result*{$}: a string or numeric [variable](#variables) that receives the entered value.
  * If *result* is numeric, the numeric keypad is shown automatically and non-numeric or empty input evaluates to `0` (consistent with [VAL](#val)).
* *title$* (optional): temporarily overrides the console title bar text while waiting for input.
* *backkey* (optional): a numeric variable set to `1` if the user pressed the Back key to cancel input, or `0` otherwise.

**See also:**
* [INPUT.BOX](#inputbox-statement)
* [INPUT.LINE](#inputline-statement)
* [INPUT.TEXT](#inputtext-statement), [INPUT.NUM](#inputnum-statement), [INPUT.INT](#inputint-statement), [INPUT.PASS](#inputpass-statement)
* [LINE INPUT](#line-input-statement)
* [INKEY$](#inkey)

**Examples:**
```vb
INPUT "Enter your name: ", name$
INPUT "Enter your age"; age
PRINT "Hello "; name$; ", next year you will be "; (age + 1)
```

<!------------------------------------------------------------------------------->
# INPUT.BOX statement
**Purpose:**
Open a full-screen multi-line text editor dialog to enter or edit text.

**Syntax:**
> INPUT.BOX *result$* {, *initialText$*} {, *title$*} {, *canceled*}

**Remarks:**
`INPUT.BOX` opens a multi-line text box activity (similar to a notepad editor) and waits until the user confirms or cancels.

* *result$*: a string [variable](#variables) that receives the edited text. If the user cancels, *result$* keeps its previous value (or *initialText$* if provided).
* *initialText$* (optional): pre-fills the editor box with initial text.
* *title$* (optional): sets the header title displayed at the top of the editor screen.
* *canceled* (optional): a numeric variable set to `1` if the user pressed the Back key to cancel, or `0` if the user confirmed the input.

**See also:**
* [INPUT](#input-statement)
* [INPUT.LINE](#inputline-statement)
* [INPUT.TEXT](#inputtext-statement)

**Examples:**
```vb
note$ = "Line 1" + CHR$(10) + "Line 2"
INPUT.BOX note$, note$, "Edit Notes", canceled
IF NOT canceled THEN PRINT note$
```

<!------------------------------------------------------------------------------->
# INPUT.INT statement
**Purpose:**
Prompt the user to enter an integer value using an overlay input field with an integer keypad.

**Syntax:**
> INPUT.INT {*prompt$*,} *result* {, *title$*} {, *backkey*}

**Remarks:**
`INPUT.INT` displays an overlay input bar (without scrolling or appending to the console output) and configures the soft keyboard for signed integer entry (no decimal point).

* *prompt$* (optional): a string expression displayed as a label above the input field.
* *result*: a numeric [variable](#variables) that receives the entered integer. If *result* already holds a non-zero value, the input field is pre-filled with that value. Empty or non-numeric input evaluates to `0`.
* *title$* (optional): temporarily overrides the title bar text while waiting for input.
* *backkey* (optional): a numeric variable set to `1` if the user pressed the Back key to cancel, or `0` otherwise.

**See also:**
* [INPUT](#input-statement)
* [INPUT.NUM](#inputnum-statement)
* [INPUT.TEXT](#inputtext-statement)
* [INPUT.PASS](#inputpass-statement)

**Examples:**
```vb
count = 10
INPUT.INT "How many items?", count
PRINT "Selected count: "; count
```

<!------------------------------------------------------------------------------->
# INPUT.LINE statement
**Purpose:**
Show a modal single-line input dialog box to enter a string or numeric value.

**Syntax:**
> INPUT.LINE {*prompt$*,} *result*{$} {, *default*{$}} {, *canceled*}

**Remarks:**
`INPUT.LINE` displays a Material Design pop-up dialog containing a single-line text field and an **Ok** button, and waits until the user submits or cancels. Replaces RFO BASIC!'s `INPUT` dialog command.

* *prompt$* (optional): a string expression displayed as the dialog title/prompt.
* *result*{$}: a string or numeric [variable](#variables) that receives the entered value. If *result* is numeric, the dialog restricts input to signed decimal numbers and validates the entry before closing.
* *default*{$} (optional): pre-fills the dialog input field with a default value (must match the type of *result*{$}).
* *canceled* (optional): a numeric variable set to `1` if the user dismissed/canceled the dialog, or `0` otherwise. If *canceled* is omitted and the user cancels, a runtime error is raised (trappable via [ON.ERROR](#on-error)).

**See also:**
* [INPUT](#input-statement)
* [INPUT.BOX](#inputbox-statement)
* [INPUT.TEXT](#inputtext-statement)
* [DIALOG.MESSAGE](#dialog-message)

**Examples:**
```vb
INPUT.LINE "Enter player name:", player$, "Player 1", canceled
IF NOT canceled THEN PRINT "Welcome, "; player$
```

<!------------------------------------------------------------------------------->
# INPUT.NUM statement
**Purpose:**
Prompt the user to enter a decimal or integer numeric value using an overlay input field.

**Syntax:**
> INPUT.NUM {*prompt$*,} *result* {, *title$*} {, *backkey*}

**Remarks:**
`INPUT.NUM` displays an overlay input bar (without scrolling or appending to the console output) and opens the soft keyboard in signed decimal numeric mode. Works in [console](#console-commands), [graphic](#graphic-commands), and [HTML](#html-commands) display modes.

* *prompt$* (optional): a string expression displayed as a label above the input field.
* *result*: a numeric [variable](#variables) that receives the entered number. If *result* already holds a value, the input field is pre-filled with it. Empty or non-numeric input evaluates to `0`.
* *title$* (optional): temporarily overrides the title bar text while waiting for input.
* *backkey* (optional): a numeric variable set to `1` if the user pressed the Back key to cancel, or `0` otherwise.

**See also:**
* [INPUT](#input-statement)
* [INPUT.INT](#inputint-statement)
* [INPUT.TEXT](#inputtext-statement)
* [INPUT.PASS](#inputpass-statement)

**Examples:**
```vb
price = 19.95
INPUT.NUM "Enter price:", price
PRINT "Total with tax: "; ROUND(price * 1.2, 2)
```

<!------------------------------------------------------------------------------->
# INPUT.PASS statement
**Purpose:**
Prompt the user to enter a password with masked characters using an overlay input field.

**Syntax:**
> INPUT.PASS {*prompt$*,} *result$* {, *title$*} {, *backkey*}

**Remarks:**
`INPUT.PASS` displays an overlay input bar (without appending the typed text to the console) and configures the input field as a password box so typed characters are masked.

* *prompt$* (optional): a string expression displayed as a label above the input field.
* *result$*: a string [variable](#variables) that receives the entered password.
* *title$* (optional): temporarily overrides the title bar text while waiting for input.
* *backkey* (optional): a numeric variable set to `1` if the user pressed the Back key to cancel, or `0` otherwise.

**See also:**
* [INPUT](#input-statement)
* [INPUT.TEXT](#inputtext-statement)
* [ENCRYPT](#encrypt) and [DECRYPT](#decrypt)

**Examples:**
```vb
INPUT.PASS "Enter PIN or password:", pwd$
IF pwd$ = "1234" THEN PRINT "Access granted" ELSE PRINT "Access denied"
```

<!------------------------------------------------------------------------------->
# INPUT.TEXT statement
**Purpose:**
Prompt the user to enter a single line of text using an overlay input field without printing to the console.

**Syntax:**
> INPUT.TEXT {*prompt$*,} *result$* {, *title$*} {, *backkey*}

**Remarks:**
Unlike [INPUT](#input-statement) (which appends the prompt and user entry at the bottom of the console), `INPUT.TEXT` displays a floating overlay input bar and leaves the console output untouched. It also works on top of [graphic](#graphic-commands) and [HTML](#html-commands) screens.

* *prompt$* (optional): a string expression displayed as a label above the input field.
* *result$*: a string [variable](#variables) that receives the entered text. If *result$* already contains text, the input field is pre-filled with that text for editing.
* *title$* (optional): temporarily overrides the title bar text while waiting for input.
* *backkey* (optional): a numeric variable set to `1` if the user pressed the Back key to cancel, or `0` otherwise.

**See also:**
* [INPUT](#input-statement)
* [INPUT.LINE](#inputline-statement)
* [INPUT.BOX](#inputbox-statement)
* [INPUT.NUM](#inputnum-statement), [INPUT.INT](#inputint-statement), [INPUT.PASS](#inputpass-statement)

**Examples:**
```vb
city$ = "Paris"
INPUT.TEXT "Confirm your city:", city$
PRINT "City set to: "; city$
```

<!------------------------------------------------------------------------------->
# MENU.DISABLE statement
**Purpose:**
Disable (gray out) one or more items in the custom overflow menu.

**Syntax:**
> MENU.DISABLE *item1* | *title1$* {, *item2* | *title2$*} ...

**Remarks:**
Disables one or more user menu items previously defined with [MENU.SET](#menuset-statement) so they appear dimmed and cannot be tapped.

* Each argument can be either a **1-based numeric index** (*item*) or a **string** (*title$*) matching the item's label (or a comma-separated list of labels within a single string).
* System items (such as `"$stop"`) are ignored and cannot be disabled.

**See also:**
* [MENU.ENABLE](#menuenable-statement)
* [MENU.SET](#menuset-statement)
* [MENU.SHOW](#menushow-statement)

**Examples:**
```vb
MENU.SET "New,Open,Save,Quit"
MENU.DISABLE 3, "Open"   ' disables "Save" (index 3) and "Open"
```

<!------------------------------------------------------------------------------->
# MENU.ENABLE statement
**Purpose:**
Enable one or more previously disabled items in the custom overflow menu.

**Syntax:**
> MENU.ENABLE *item1* | *title1$* {, *item2* | *title2$*} ...

**Remarks:**
Re-enables one or more user menu items defined with [MENU.SET](#menuset-statement) so they become selectable again.

* Each argument can be either a **1-based numeric index** (*item*) or a **string** (*title$*) matching the item's label (or a comma-separated list of labels within a single string).

**See also:**
* [MENU.DISABLE](#menudisable-statement)
* [MENU.SET](#menuset-statement)
* [MENU.SHOW](#menushow-statement)

**Examples:**
```vb
MENU.SET "~Save,~Export,Quit"
MENU.ENABLE 1, "Export"   ' enables "Save" (index 1) and "Export"
```

<!------------------------------------------------------------------------------->
# MENU.GET statement
**Purpose:**
Retrieve the label and/or 1-based index of the last tapped menu item.

**Syntax:**
> MENU.GET {*label$*} {, *index*}

**Remarks:**
Usually called inside an [ON.MENUTAP](#onmenutap-interrupt) interrupt handler to inspect which item the user selected from the menu. At least one output variable (*label$* or *index*) must be provided.

* *label$* (optional): a string [variable](#variables) receiving the text of the tapped menu item, or `""` if the user dismissed the menu without selecting an item.
* *index* (optional): a numeric [variable](#variables) receiving the **1-based** position of the tapped menu item (Dogma 4), or `0` if the menu was dismissed without a selection.

**See also:**
* [MENU.SET](#menuset-statement)
* [MENU.SHOW](#menushow-statement)
* [ON.MENUTAP](#onmenutap-interrupt)
* [MENUTAP.RESUME](#menutapresume-statement)

**Examples:**
```vb
ON.MENUTAP:
  MENU.GET label$, idx
  IF idx > 0 THEN PRINT "Selected #"; idx; ": "; label$
MENUTAP.RESUME
```

<!------------------------------------------------------------------------------->
# MENU.SET statement
**Purpose:**
Define or clear the items displayed in the custom overflow menu.

**Syntax:**
> MENU.SET *items$*

**Remarks:**
`MENU.SET` replaces the current overflow menu with a comma-separated list of items specified in *items$* (up to 100 items). When at least one user item is defined, the overflow menu button (`⋮`) appears in the title bar.

* **Plain text** (e.g., `"Open"`): adds an enabled menu item.
* **Leading tilde `~`** (e.g., `"~Save"` or `"~Header"`): adds the item initially **disabled** (useful for section headers or unavailable actions).
* **System item `"$stop"`**: adds the built-in Stop/Exit action (at most once).
* **Empty string `""`**: clears all items and hides the overflow menu button.

**See also:**
* [MENU.GET](#menuget-statement)
* [MENU.ENABLE](#menuenable-statement)
* [MENU.DISABLE](#menudisable-statement)
* [MENU.SHOW](#menushow-statement)
* [ON.MENUTAP](#onmenutap-interrupt)

**Examples:**
```vb
MENU.SET "~Actions,Start,Pause,~Reset,Quit"
```

<!------------------------------------------------------------------------------->
# MENU.SHOW statement
**Purpose:**
Programmatically open the custom overflow menu on screen.

**Syntax:**
> MENU.SHOW

**Remarks:**
Opens the overflow popup menu in the active display mode ([console](#console-commands), [graphic](#graphic-commands), or [HTML](#html-commands)), provided items have been configured with [MENU.SET](#menuset-statement) and the title bar is visible.

**See also:**
* [MENU.SET](#menuset-statement)
* [MENU.GET](#menuget-statement)
* [ON.MENUTAP](#onmenutap-interrupt)

**Examples:**
```vb
MENU.SET "Option A,Option B"
MENU.SHOW
```

<!------------------------------------------------------------------------------->
# ON.MENUTAP interrupt
**Purpose:**
Trap user selections (or dismissals) from the custom overflow menu.

**Syntax:**
> ON.MENUTAP:

**Remarks:**
When the user taps an item in the menu created with [MENU.SET](#menuset-statement)—or taps outside the menu to dismiss it—program execution jumps to the `ON.MENUTAP:` label.

Inside the interrupt service routine, call [MENU.GET](#menuget-statement) to read the tapped item's label and index, and terminate the handler with [MENUTAP.RESUME](#menutapresume-statement).

**See also:**
* [MENUTAP.RESUME](#menutapresume-statement)
* [MENU.SET](#menuset-statement)
* [MENU.GET](#menuget-statement)
* [ON.MENUKEY](#on-menukey)

**Examples:**
```vb
MENU.SET "Say Hi,Quit"
DO : SLEEP 100 : UNTIL done
END

ON.MENUTAP:
  MENU.GET choice$, idx
  IF choice$ = "Say Hi" THEN PRINT "Hello!"
  IF choice$ = "Quit" THEN done = 1
MENUTAP.RESUME
```

<!------------------------------------------------------------------------------->
# MENUTAP.RESUME statement
**Purpose:**
Return from an [ON.MENUTAP](#onmenutap-interrupt) interrupt handler to normal program execution.

**Syntax:**
> MENUTAP.RESUME

**Remarks:**
Must be executed at the end of an [ON.MENUTAP](#onmenutap-interrupt) interrupt service routine to resume execution where the program was interrupted. Calling `MENUTAP.RESUME` outside an active `ON.MENUTAP` interrupt generates a runtime error.

**See also:**
* [ON.MENUTAP](#onmenutap-interrupt)
* [MENU.GET](#menuget-statement)

<!------------------------------------------------------------------------------->
# DIALOG.SET statement
**Purpose:**
Customize the visual appearance (colors, fonts, alignment, and text sizes) of `basica` dialogs and full-screen selection lists.

**Syntax:**
> DIALOG.SET *setting1$* {, *setting2$*} ...

**Remarks:**
Each string argument contains one or more comma-separated `keyword value` (or `keyword=value`) pairs. Settings apply to subsequent [DIALOG.MESSAGE](#dialog-message), [DIALOG.SELECT](#dialog-select), [CON.SELECT](#con-select), and [SELECT.*](#select-file-statement) dialogs.

Common keywords include:
* `window_bg`: background color of the dialog or full-screen selection window.
* `highcolor`: highlight color for selected items.
* `title_align`, `text_align`: text alignment (`"left"`, `"center"`, or `"right"`).
* `title_font`, `text_font`: typeface name (`"default"`, `"monospace"`, `"serif"`, `"sans-serif"`, or a font number loaded via [FONT.LOAD](#font-load)).
* `title_color`, `text_color`: foreground text colors.
* `title_size`, `text_size`: font sizes in points.

**See also:**
* [DIALOG.MESSAGE](#dialog-message)
* [DIALOG.SELECT](#dialog-select)
* [CON.SELECT](#con-select)
* [SELECT.FILE](#selectfile-statement)

**Examples:**
```vb
DIALOG.SET "title_align center, window_bg black, highcolor blue"
```

<!------------------------------------------------------------------------------->
# SELECT.DIR statement
**Purpose:**
Display a full-screen directory browser dialog allowing the user to select a folder.

**Syntax:**
> SELECT.DIR *rc*, *path$* {, *title$*} {, *dirLock*} {, *editable*}

**Remarks:**
Opens a full-screen directory picker starting at *path$* and waits until the user selects a directory or presses the Back key.

* *rc*: a numeric [variable](#variables) set to `1` if a directory was selected, or `0` if the user canceled (Dogma 4).
* *path$*: a string [variable](#variables) specifying the initial directory path on entry, and updated with the selected directory path on return.
* *title$* (optional): header title displayed at the top of the picker (default `"Select Directory"`).
* *dirLock* (optional): if non-zero, locks navigation so the user cannot browse above the initial *path$*.
* *editable* (optional): if non-zero, allows creating or renaming folders inside the picker.

**See also:**
* [SELECT.FILE](#selectfile-statement)
* [SELECT.MULTIFILE](#selectmultifile-statement)
* [FILE.DIR](#filedir-statement)
* [DIALOG.SET](#dialogset-statement)

**Examples:**
```vb
folder$ = ""
SELECT.DIR ok, folder$, "Choose Output Folder"
IF ok THEN PRINT "Selected folder: "; folder$
```

<!------------------------------------------------------------------------------->
# SELECT.FILE statement
**Purpose:**
Display a full-screen file browser dialog allowing the user to select a single file.

**Syntax:**
> SELECT.FILE *rc*, *path$* {, *title$*} {, *dirLock*} {, *editable*} {, *endFilter$*}

**Remarks:**
Opens a full-screen file picker starting at *path$* and waits until the user picks a file or presses the Back key.

* *rc*: a numeric [variable](#variables) set to `1` if a file was selected, or `0` if the user canceled (Dogma 4).
* *path$*: a string [variable](#variables) specifying the starting directory on entry, and updated with the selected file's path on return.
* *title$* (optional): header title displayed at the top of the picker.
* *dirLock* (optional): if non-zero, prevents navigating above the initial *path$*.
* *editable* (optional): if non-zero, enables file/folder management options in the picker.
* *endFilter$* (optional): case-insensitive file extension filter (e.g., `".bas"` or `".txt"`).

**See also:**
* [SELECT.MULTIFILE](#selectmultifile-statement)
* [SELECT.DIR](#selectdir-statement)
* [FILE.DIR](#filedir-statement)
* [DIALOG.SET](#dialogset-statement)

**Examples:**
```vb
file$ = ""
SELECT.FILE ok, file$, "Open BASIC Script", 0, 0, ".bas"
IF ok THEN PRINT "Selected file: "; file$
```

<!------------------------------------------------------------------------------->
# SELECT.MULTI statement
**Purpose:**
Display a full-screen multi-selection list allowing the user to check multiple items from a string array or list.

**Syntax:**
> SELECT.MULTI *rc*, *items$[]* | *listId* {, *title$*} {, *msg$*}

**Remarks:**
Displays all elements of *items$[]* (or string list *listId*) in a full-screen selectable list and waits for confirmation.

* *rc*: a numeric [variable](#variables) receiving the number of selected items, or `0` if none were selected or the user canceled (Dogma 4).
* *items$[]* | *listId*: a 1-based string [array](#array-structure) or string [list](#list-structure) supplying the choices on entry. When *rc* > `0`, the array or list is overwritten with only the selected items (indexed `1` to *rc*).
* *title$* (optional): header title displayed at the top of the screen.
* *msg$* (optional): subtitle/instruction message displayed below the title.

**See also:**
* [CON.SELECT](#con-select)
* [DIALOG.SELECT](#dialog-select)
* [SELECT.MULTIFILE](#selectmultifile-statement)
* [DIALOG.SET](#dialogset-statement)

**Examples:**
```vb
ARRAY.LOAD toppings$[], "Cheese", "Mushrooms", "Olives", "Peppers"
SELECT.MULTI count, toppings$[], "Pick Toppings"
FOR i = 1 TO count
  PRINT "Selected: "; toppings$[i]
NEXT i
```

<!------------------------------------------------------------------------------->
# SELECT.MULTIFILE statement
**Purpose:**
Display a full-screen file browser dialog allowing the user to select multiple files at once.

**Syntax:**
> SELECT.MULTIFILE *rc*, *path$*, *files$[]* | *listId* {, *title$*} {, *dirLock*} {, *endFilter$*}

**Remarks:**
Opens a multi-select file browser starting at *path$* and returns all chosen file paths.

* *rc*: a numeric [variable](#variables) receiving the count of selected files, or `0` if canceled or nothing was selected (Dogma 4).
* *path$*: a string [variable](#variables) holding the initial directory on entry and the final browsed directory on return.
* *files$[]* | *listId*: a 1-based string [array](#array-structure) or string [list](#list-structure) populated with the selected file paths (indexed `1` to *rc*).
* *title$* (optional): header title displayed at the top of the picker (default `"Select File(s)"`).
* *dirLock* (optional): if non-zero, prevents navigating above the initial *path$*.
* *endFilter$* (optional): case-insensitive file extension filter (e.g., `".png"`).

**See also:**
* [SELECT.FILE](#selectfile-statement)
* [SELECT.DIR](#selectdir-statement)
* [SELECT.MULTI](#selectmulti-statement)
* [DIALOG.SET](#dialogset-statement)

**Examples:**
```vb
folder$ = ""
SELECT.MULTIFILE count, folder$, picked$[], "Select Images", 0, ".png"
FOR i = 1 TO count
  PRINT picked$[i]
NEXT i
```

<!------------------------------------------------------------------------------->
# CON.LINE.CLEAR statement
**Purpose:**
Clear an entire line—or truncate it starting from a given column—in the [console](#console-commands) output.

**Syntax:**
> CON.LINE.CLEAR *lineNum* {, *startCol*}

**Remarks:**
`CON.LINE.CLEAR` erases text on the specified console line without removing the line itself.

* *lineNum*: the 1-based line number to clear.
  * Positive values count downward from the top of the console (`1` is the first line).
  * Negative values count upward from the bottom of the console (`-1` is the last line).
  * `0` is ignored.
  * If *lineNum* is greater than the current line count, blank lines are padded up to *lineNum*.
* *startCol* (optional): the 1-based column at which to begin clearing (default `1`, clearing the entire line). Characters before *startCol* are preserved.

**See also:**
* [CLS](#cls)
* [CON.LINE.COUNT](#con-line-count)
* [CON.LINE.TEXT](#con-line-text)
* [PRINT.AT](#print-at)

**Examples:**
```vb
PRINT "Status: Loading..."
SLEEP 1000
CON.LINE.CLEAR -1, 9        ' keeps "Status: ", clears "Loading..."
PRINT.AT -1, 9; "Ready!"
```

<!------------------------------------------------------------------------------->
# GWI.CLOSE statement

**Purpose:**
Close the active [GWI](#gwi) screen and return to the [console](#console-commands).

**Syntax:**
> GWI.CLOSE

**Remarks:**
Closes the GWI WebView activity, releases all in-memory GWI pages and widgets, and clears any pending GWI events. Calling `GWI.CLOSE` when GWI mode is not open has no effect.

**See also:**
* [GWI.OPEN](#gwiopen-statement)
* [GWI.PAGE](#gwipage-statement)
* [GWI.SHOW](#gwishow-statement)

**Examples:**
```vb
GWI.OPEN
GWI.PAGE pg, "Hello", "v1"
GWI.SHOW pg
SLEEP 2000
GWI.CLOSE
PRINT "Back to console!"
```

<!------------------------------------------------------------------------------->
# GWI.DOM$ function

**Purpose:**
Return the underlying HTML DOM `id` attribute of a GWI page or widget.

**Syntax:**
> domId$ = GWI.DOM$( *ctrlId* )

**Remarks:**
Every GWI page, container, and control is assigned a unique 1-based numeric handle (`ctrlId`) at creation time (Dogma 4). `GWI.DOM$` converts that numeric handle into its internal HTML element ID string (for example `"gwi_12"`) so you can target it directly with custom JavaScript via [GWI.EXEC](#gwiexec-statement).

**Restrictions:**
If *ctrlId* is `0` or does not refer to an existing GWI object, `GWI.DOM$` returns `""` (Dogma 4).

**See also:**
* [GWI.EXEC](#gwiexec-statement)
* [GWI.STYLE.ID](#gwistyleid-statement)

**Examples:**
```vb
GWI.OPEN
GWI.PAGE pg, "Custom JS"
GWI.CARD card, pg, "Card"
GWI.BUTTON btn, card, "Pulse Button", "b-pri"
GWI.SHOW pg

' Add a custom CSS border via JavaScript
js = "document.getElementById('" + GWI.DOM(btn) + "').style.border='3px solid #f59e0b';"
GWI.EXEC js$
```

<!------------------------------------------------------------------------------->
# GWI.EXEC statement

**Purpose:**
Execute custom JavaScript code inside the active [GWI](#gwi) page.

**Syntax:**
> GWI.EXEC *jsCode$*

**Remarks:**
Runs *jsCode$* asynchronously inside the GWI WebView context. This provides an escape hatch for advanced DOM manipulation, custom animations, or invoking helper functions in `GW2.html` that are not exposed as dedicated `GWI.*` statements.

Use [GWI.DOM$](#gwidom-function) to resolve any numeric widget handle into its HTML `id` string before building *jsCode$*.

**Restrictions:**
GWI mode must be opened with [GWI.OPEN](#gwiopen-statement) before calling `GWI.EXEC`, otherwise a runtime error occurs.

**See also:**
* [GWI.DOM$](#gwidom-function)
* [GWI.STYLE.ID](#gwistyleid-statement)
* [GWI.OPEN](#gwiopen-statement)

**Examples:**
```vb
GWI.OPEN
GWI.PAGE pg, "JS Bridge"
GWI.TEXT txt, pg, "Initial text"
GWI.SHOW pg

GWI.EXEC "document.getElementById('" + GWI.DOM$(txt) + "').textContent = 'Updated via JS!';"
```

<!------------------------------------------------------------------------------->
# GWI.OPEN statement

**Purpose:**
Initialize and open the [GWI](#gwi) (Graphical Widgets Interface) display mode.

**Syntax:**
> GWI.OPEN {*decors*} {, *orientation*} {, *window_bg$*}

**Remarks:**
`GWI.OPEN` opens the GWI WebView screen and loads the built-in Material UI engine (`GW2.html`). It shares the same optional display parameters as [HTML.OPEN](#html-open):

* *decors* (optional): bitmask controlling system bars (`1` = show status bar, default `1`; `0` = fullscreen).
* *orientation* (optional): screen orientation mode (`-1` = automatic per sensor [default], `0` = landscape, `1` = portrait, `2` = reverse landscape, `3` = reverse portrait).
* *window_bg$* (optional): background color name or hex string (e.g. `"black"`, `"#FF1E293B"`) shown while the page initializes.

**Restrictions:**
Calling `GWI.OPEN` when GWI or HTML mode is already open generates a runtime error. Close the active session first with [GWI.CLOSE](#gwiclose-statement).

**See also:**
* [GWI.CLOSE](#gwiclose-statement)
* [GWI.PAGE](#gwipage-statement)
* [GWI.SHOW](#gwishow-statement)
* [GWI.THEME](#gwitheme-statement)

**Examples:**
```vb
GWI.OPEN 1, 1 ' show status bar, lock portrait
GWI.PAGE pgHome, "My App", "v1.0"
GWI.SHOW pgHome
```

<!------------------------------------------------------------------------------->
# GWI.PAGE statement

**Purpose:**
Create a new independent in-memory UI page and return its numeric handle.

**Syntax:**
> GWI.PAGE *pageId*, *title$* {, *badge$*}

**Remarks:**
Allocates a new hidden page container in the DOM with its own header *title$* and optional *badge$* text, and stores its 1-based numeric handle in *pageId* (Dogma 4).

Unlike legacy `GW2.bas`—which required clearing and rebuilding the entire screen on every navigation step—multiple pages created with `GWI.PAGE` stay alive in memory simultaneously. Widget states, typed input values, and scroll positions are preserved automatically when switching between pages with [GWI.SHOW](#gwishow-statement).

* *pageId*: a numeric [variable](#variables) receiving the new page handle (`0` on failure).
* *title$*: title text displayed in the top titlebar whenever this page is active.
* *badge$* (optional): short badge text displayed beside the title (e.g. `"v1.0"`, `"PRO"`).

**See also:**
* [GWI.SHOW](#gwishow-statement)
* [GWI.PAGE.DELETE](#gwipagedelete-statement)
* [GWI.TITLE](#gwititle-statement)
* [GWI.CARD](#gwicard-statement)

**Examples:**
```vb
GWI.OPEN
GWI.PAGE pgMain, "Dashboard", "LIVE"
GWI.PAGE pgSettings, "Settings"

GWI.CARD c1, pgMain, "Overview"
GWI.TEXT c1, "Welcome to the main page."

GWI.CARD c2, pgSettings, "Preferences"
GWI.TEXT c2, "Your settings are preserved across page switches."

GWI.SHOW pgMain
```

<!------------------------------------------------------------------------------->
# GWI.PAGE.DELETE statement

**Purpose:**
Destroy an in-memory GWI page and remove all of its child containers and widgets from the DOM.

**Syntax:**
> GWI.PAGE.DELETE *pageId*

**Remarks:**
Frees the DOM nodes and internal handle entries associated with *pageId* (including any cards, shelves, widgets, and page-bound panels or tabs attached to that page). Useful for dynamic wizards or temporary detail views that do not need to stay cached in memory.

**Restrictions:**
*pageId* must be a valid handle created by [GWI.PAGE](#gwipage-statement). Deleting the currently visible page clears the active viewport until [GWI.SHOW](#gwishow-statement) is called on another page.

**See also:**
* [GWI.PAGE](#gwipage-statement)
* [GWI.SHOW](#gwishow-statement)

**Examples:**
```vb
GWI.PAGE pgTemp, "Temporary Details"
GWI.CARD c, pgTemp, "Info"
GWI.SHOW pgTemp
SLEEP 1500
GWI.SHOW pgMain
GWI.PAGE.DELETE pgTemp
```

<!------------------------------------------------------------------------------->
# GWI.SHOW statement

**Purpose:**
Display a GWI page on screen and make it the active page.

**Syntax:**
> GWI.SHOW *pageId*

**Remarks:**
Reveals the GWI interface (on the first call) or switches smoothly from the currently displayed page to *pageId*, applying any transition configured via [GWI.TRANSITION](#gwitransition-statement) or [GWI.TRANSITION.ONCE](#gwitransitiononce-statement).

When *pageId* becomes active:
1. The top titlebar updates automatically to that page's `title$` and `badge$`.
2. Any page-bound titlebar buttons, footbar tabs, or side panels attached to *pageId* are shown, while those bound to other pages are hidden (global items with `parentId = 0` remain visible).

**Restrictions:**
*pageId* must be a valid handle created by [GWI.PAGE](#gwipage-statement).

**See also:**
* [GWI.PAGE](#gwipage-statement)
* [GWI.TITLE](#gwititle-statement)
* [GWI.TRANSITION](#gwitransition-statement)
* [GWI.TRANSITION.ONCE](#gwitransitiononce-statement)

**Examples:**
```vb
GWI.OPEN
GWI.PAGE pg1, "Page 1"
GWI.PAGE pg2, "Page 2"
GWI.SHOW pg1
SLEEP 1000
GWI.TRANSITION.ONCE "slideleft", "0.3"
GWI.SHOW pg2
```

<!------------------------------------------------------------------------------->
# GWI.TITLE statement

**Purpose:**
Update the titlebar text and optional badge of the active page (or a specific page).

**Syntax:**
> GWI.TITLE *title$* {, *badge$*} {, *pageId*}

**Remarks:**
Changes the stored title and badge for a page and immediately updates the top titlebar if that page is currently visible.

* *title$*: new title text.
* *badge$* (optional): new badge text (pass `""` to clear the badge, or omit to keep the current badge).
* *pageId* (optional): target page handle. If omitted or `0`, updates the currently active page.

**See also:**
* [GWI.PAGE](#gwipage-statement)
* [GWI.SHOW](#gwishow-statement)
* [GWI.BAR.BUTTON](#gwibarbutton-statement)

**Examples:**
```vb
GWI.TITLE "Inbox (3)", "NEW"
GWI.TITLE "Background Sync Done", "", pgSync
```

<!------------------------------------------------------------------------------->
# IS_APK function

**Purpose:**
Determine whether the program is running as a compiled standalone Android APK or inside the `basica` IDE/interpreter.

**Syntax:**
> compiled = IS_APK()

**Remarks:**
Returns `1` when executed from a compiled standalone APK, or `0` when executed from the `basica` editor. Useful for adapting exit behavior (for example closing cleanly vs. returning to the editor) or selecting bundled resource paths.

**See also:**
* [PROGRAM.INFO](#program-info)
* [#RES](#res-metastatement)

**Examples:**
```vb
IF IS_APK() THEN
  PRINT "Running as standalone APK"
ELSE
  PRINT "Running inside basica IDE"
END IF
```

<!------------------------------------------------------------------------------->
# GWI.BAR.BUTTON statement

**Purpose:**
Add an icon and/or text button to the top titlebar.

**Syntax:**
> GWI.BAR.BUTTON {*btnId*,} *parentId*, *side$*, *icon$* {, *label$*}

**Remarks:**
Creates a button in the top titlebar and optionally stores its 1-based numeric handle in *btnId* (Dogma 4). Tapping the button emits a `"BAR"` event whose numeric ID matches *btnId* (via [GWI.EV.ID()](#gwievid-function)) and whose value is *label$* (or *icon$* if *label$* is empty).

* *btnId* (optional): numeric [variable](#variables) receiving the new button handle. Omit (with a leading comma) if you do not need to reference the handle.
* *parentId*: `0` to create a **global** titlebar button visible across all pages, or a *pageId* created with [GWI.PAGE](#gwipage-statement) to show the button only when that specific page is active.
* *side$*: `"left"` or `"right"` placement in the titlebar.
* *icon$*: built-in GWI icon name (e.g. `"menu"`, `"settings"`, `"plus"`, `"power"`, `"search"`) or `""` for a text-only button.
* *label$* (optional): button text, or `""` (default) for a compact square icon-only button.

**See also:**
* [GWI.TITLE](#gwititle-statement)
* [GWI.PANEL.SHOW](#gwipanelshow-statement)
* [GWI.WAIT$](#gwiwait-function)

**Examples:**
```vb
GWI.OPEN
GWI.PAGE pgHome, "Home"

' Global left drawer button and right power button (parentId = 0)
GWI.BAR.BUTTON btnDrawer, 0, "left", "menu"
GWI.BAR.BUTTON btnPower, 0, "right", "power"

' Page-specific "Save" button shown only on pgHome
GWI.BAR.BUTTON btnSave, pgHome, "right", "check", "Save"

GWI.SHOW pgHome
```

<!------------------------------------------------------------------------------->
# GWI.FOOT.TAB statement

**Purpose:**
Add a navigation tab to the bottom footbar.

**Syntax:**
> GWI.FOOT.TAB {*tabId*,} *parentId*, *icon$*, *label$* {, *isActive*}

**Remarks:**
Adds a tab button to the fixed bottom navigation bar and automatically displays the footbar. Tapping a tab emits a `"TAB"` event whose numeric ID matches *tabId* (via [GWI.EV.ID()](#gwievid-function)) and whose value is *label$*.

* *tabId* (optional): numeric [variable](#variables) receiving the new tab handle.
* *parentId*: `0` for a **global** tab shared across all pages, or a *pageId* to show the tab only when that page is active.
* *icon$*: built-in GWI icon name (e.g. `"home"`, `"edit"`, `"star"`, `"settings"`).
* *label$*: short text label displayed beneath the icon.
* *isActive* (optional): `1` to highlight the tab initially, or `0` (default).

**See also:**
* [GWI.TAB.ACTIVE](#gwitabactive-statement)
* [GWI.FOOTBAR.SHOW](#gwifootbarshow-statement)
* [GWI.FOOTBAR.CLEAR](#gwifootbarclear-statement)

**Examples:**
```vb
GWI.OPEN
GWI.PAGE pgHome, "Home"
GWI.PAGE pgPrefs, "Settings"

GWI.FOOT.TAB tabHome, 0, "home", "Home", 1
GWI.FOOT.TAB tabPrefs, 0, "settings", "Settings", 0
GWI.SHOW pgHome

DO
  ev = GWI.WAIT()
  IF GWI.EV.CMD(ev) = "TAB" THEN
    t = GWI.EV.ID(ev$)
    GWI.TAB.ACTIVE t
    IF t = tabHome THEN GWI.SHOW pgHome
    IF t = tabPrefs THEN GWI.SHOW pgPrefs
  END IF
UNTIL GWI.EV.CMD(ev) = "BAK"
```

<!------------------------------------------------------------------------------->
# GWI.FOOTBAR.CLEAR statement

**Purpose:**
Remove tabs from the bottom footbar.

**Syntax:**
> GWI.FOOTBAR.CLEAR {*parentId*}

**Remarks:**
Clears navigation tabs from the footbar:
* If *parentId* is omitted or `0`, removes all global tabs (`parentId = 0`).
* If *parentId* is a valid *pageId*, removes only the tabs bound to that specific page.

**See also:**
* [GWI.FOOT.TAB](#gwifoottab-statement)
* [GWI.FOOTBAR.SHOW](#gwifootbarshow-statement)

**Examples:**
```vb
GWI.FOOTBAR.CLEAR ' clear all global footbar tabs
```

<!------------------------------------------------------------------------------->
# GWI.FOOTBAR.SHOW statement

**Purpose:**
Show or hide the bottom footbar navigation bar.

**Syntax:**
> GWI.FOOTBAR.SHOW *isOn*

**Remarks:**
Toggles the visibility of the bottom footbar (`1` = show, `0` = hide) without removing its configured tabs. Adding tabs with [GWI.FOOT.TAB](#gwifoottab-statement) displays the footbar automatically.

**See also:**
* [GWI.FOOT.TAB](#gwifoottab-statement)
* [GWI.FOOTBAR.CLEAR](#gwifootbarclear-statement)

**Examples:**
```vb
GWI.FOOTBAR.SHOW 0 ' temporarily hide footbar during full-screen task
SLEEP 1500
GWI.FOOTBAR.SHOW 1 ' restore footbar
```

<!------------------------------------------------------------------------------->
# GWI.PANEL statement

**Purpose:**
Create a slide-over navigation drawer (side panel).

**Syntax:**
> GWI.PANEL *panelId*, *parentId*, *side$*, *title$* {, *subtitle$*}

**Remarks:**
Creates a slide-over drawer panel and stores its 1-based numeric handle in *panelId* (Dogma 4). Populate the drawer with [GWI.PANEL.ITEM](#gwipanelitem-statement) and open it with [GWI.PANEL.SHOW](#gwipanelshow-statement). Closing the panel via backdrop tap or [GWI.PANEL.CLOSE](#gwipanelclose-statement) emits a `"PANEL_CLOSE"` event with *panelId*.

* *panelId*: numeric [variable](#variables) receiving the new panel handle.
* *parentId*: `0` for a **global** drawer accessible from any page, or a *pageId* to associate the drawer with a specific page.
* *side$*: `"left"` or `"right"` screen edge from which the panel slides in.
* *title$*: header title displayed at the top of the drawer.
* *subtitle$* (optional): secondary description text displayed below *title$*.

**See also:**
* [GWI.PANEL.ITEM](#gwipanelitem-statement)
* [GWI.PANEL.SHOW](#gwipanelshow-statement)
* [GWI.PANEL.CLOSE](#gwipanelclose-statement)

**Examples:**
```vb
GWI.OPEN
GWI.PAGE pgMain, "Main"
GWI.PANEL drawer, pgMain, "left", "Navigation", "Jump to section"
GWI.PANEL.ITEM it1, drawer, "home", "Overview", 1
GWI.PANEL.ITEM it2, drawer, "settings", "Options", 0
GWI.SHOW pgMain
GWI.PANEL.SHOW drawer
```

<!------------------------------------------------------------------------------->
# GWI.PANEL.CLOSE statement

**Purpose:**
Close the currently open slide-over side panel.

**Syntax:**
> GWI.PANEL.CLOSE

**Remarks:**
Slides the active side panel closed and hides its backdrop overlay. Tapping outside an open panel or selecting a panel item closes it automatically.

**See also:**
* [GWI.PANEL](#gwipanel-statement)
* [GWI.PANEL.SHOW](#gwipanelshow-statement)

**Examples:**
```vb
GWI.PANEL.CLOSE
```

<!------------------------------------------------------------------------------->
# GWI.PANEL.ITEM statement

**Purpose:**
Add a clickable navigation item or horizontal divider line to a side panel.

**Syntax:**
> GWI.PANEL.ITEM {*itemId*,} *panelId*, *icon$*, *label$* {, *isActive*} {, *targetId*}

**Remarks:**
Appends an entry to *panelId* (created with [GWI.PANEL](#gwipanel-statement)). Tapping the item closes the panel and emits a `"PANEL"` event whose numeric ID is *itemId* and whose value is *label$*.

* *itemId* (optional): numeric [variable](#variables) receiving the new item handle.
* *panelId*: handle of the parent side panel.
* *icon$*: built-in GWI icon name (e.g. `"star"`, `"info"`, `"settings"`) or `""`.
* *label$*: item label text. Pass `"-"` to insert a non-clickable horizontal divider line.
* *isActive* (optional): `1` to highlight the item as currently selected, or `0` (default).
* *targetId* (optional): handle of a target card/control or page. If provided, tapping the item automatically scrolls smoothly to that control (via [GWI.SCROLL](#gwiscroll-statement)) or switches to that page (via [GWI.SHOW](#gwishow-statement)) in addition to emitting the `"PANEL"` event.

**See also:**
* [GWI.PANEL](#gwipanel-statement)
* [GWI.PANEL.SHOW](#gwipanelshow-statement)
* [GWI.SCROLL](#gwiscroll-statement)

**Examples:**
```vb
GWI.CARD cStats, pgMain, "Statistics"
GWI.CARD cLogs, pgMain, "Activity Logs"

GWI.PANEL drawer, pgMain, "left", "Sections"
GWI.PANEL.ITEM , drawer, "star", "Statistics", 1, cStats
GWI.PANEL.ITEM , drawer, "", "-" ' divider line
GWI.PANEL.ITEM , drawer, "info", "Activity Logs", 0, cLogs
```

<!------------------------------------------------------------------------------->
# GWI.PANEL.SHOW statement

**Purpose:**
Open a slide-over side panel on screen.

**Syntax:**
> GWI.PANEL.SHOW *panelId*

**Remarks:**
Slides *panelId* into view over the active page. Typically called in response to tapping a `"menu"` titlebar button created with [GWI.BAR.BUTTON](#gwibarbutton-statement).

**See also:**
* [GWI.PANEL](#gwipanel-statement)
* [GWI.PANEL.ITEM](#gwipanelitem-statement)
* [GWI.PANEL.CLOSE](#gwipanelclose-statement)

**Examples:**
```vb
IF GWI.EV.CMD(ev) = "BAR" AND GWI.EV.ID(ev$) = btnDrawer THEN
  GWI.PANEL.SHOW drawer
END IF
```

<!------------------------------------------------------------------------------->
# GWI.TAB.ACTIVE statement

**Purpose:**
Set which footbar tab is highlighted as active.

**Syntax:**
> GWI.TAB.ACTIVE *tabId*

**Remarks:**
Highlights *tabId* (created with [GWI.FOOT.TAB](#gwifoottab-statement)) as the active tab and clears the active highlight from all other tabs in the footbar.

**See also:**
* [GWI.FOOT.TAB](#gwifoottab-statement)
* [GWI.SHOW](#gwishow-statement)

**Examples:**
```vb
GWI.TAB.ACTIVE tabPrefs
GWI.SHOW pgPrefs
```

<!------------------------------------------------------------------------------->
# GWI.CARD statement

**Purpose:**
Create a Material Design card container inside a GWI page.

**Syntax:**
> GWI.CARD {*cardId*,} *pageId* {, *title$*}

**Remarks:**
Creates a styled card container inside *pageId* (created with [GWI.PAGE](#gwipage-statement)) and optionally stores its 1-based numeric handle in *cardId* (Dogma 4). Pass *cardId* as the *parentId* of subsequent widget statements to place controls inside the card.

* *cardId* (optional): numeric [variable](#variables) receiving the new card handle. Omit (with a leading comma) if you do not need to reference the card later.
* *pageId*: handle of the parent page.
* *title$* (optional): heading text displayed at the top of the card. Pass `""` or omit for a headerless card.

**See also:**
* [GWI.PAGE](#gwipage-statement)
* [GWI.CARD.LAYOUT](#gwicardlayout-statement)
* [GWI.CARD.SIZE](#gwicardsize-statement)
* [GWI.SHELF](#gwishelf-statement)
* [GWI.COLLAPSIBLE](#gwicollapsible-statement)

**Examples:**
```vb
GWI.OPEN
GWI.PAGE pgHome, "Dashboard"
GWI.CARD cStats, pgHome, "System Status"
GWI.TEXT cStats, "All services operational."
GWI.SHOW pgHome
```

<!------------------------------------------------------------------------------->
# GWI.CARD.LAYOUT statement

**Purpose:**
Configure how cards are arranged on a page (`"stack"` or responsive `"grid"`).

**Syntax:**
> GWI.CARD.LAYOUT *mode$*, *cols* {, *pageId*}

**Remarks:**
Controls the multi-card arrangement on a page:
* *mode$*: `"stack"` (vertical single-column stack, default) or `"grid"` (multi-column responsive grid).
* *cols*: number of grid columns (`1` to `4`) when *mode$* is `"grid"`.
* *pageId* (optional): target page handle. If omitted or `0`, applies to the currently active page (or sets the default layout for pages when called before [GWI.SHOW](#gwishow-statement)).

**See also:**
* [GWI.CARD](#gwicard-statement)
* [GWI.CARD.SIZE](#gwicardsize-statement)
* [GWI.SHELF](#gwishelf-statement)

**Examples:**
```vb
GWI.CARD.LAYOUT "grid", 2, pgDashboard
```

<!------------------------------------------------------------------------------->
# GWI.CARD.SIZE statement

**Purpose:**
Set minimum height and maximum width constraints for cards.

**Syntax:**
> GWI.CARD.SIZE *minH$*, *maxW$* {, *pageId*}

**Remarks:**
Sets CSS sizing bounds on cards:
* *minH$*: minimum card height (e.g. `"240px"` or `"auto"`).
* *maxW$*: maximum card width (e.g. `"100%"` or `"480px"`).
* *pageId* (optional): target page handle. If omitted or `0`, applies to the active page (or globally when called before [GWI.SHOW](#gwishow-statement)).

**See also:**
* [GWI.CARD](#gwicard-statement)
* [GWI.CARD.LAYOUT](#gwicardlayout-statement)
* [GWI.STYLE](#gwistyle-statement)

**Examples:**
```vb
GWI.CARD.SIZE "180px", "600px"
```

<!------------------------------------------------------------------------------->
# GWI.COLLAPSIBLE statement

**Purpose:**
Create an expandable/collapsible accordion section inside a card or container.

**Syntax:**
> GWI.COLLAPSIBLE {*collapsId*,} *parentId*, *title$* {, *isOpen*}

**Remarks:**
Creates a collapsible disclosure panel inside *parentId* (a *cardId*, *pageId*, or *shelfId*) and optionally stores its 1-based numeric handle in *collapsId* (Dogma 4). Pass *collapsId* as the *parentId* of subsequent widget statements to place controls inside the collapsible body.

Tapping the accordion header toggles its open/closed state and emits a `"COLL"` event whose numeric ID is *collapsId* and whose value is `"1"` (opened) or `"0"` (closed).

* *collapsId* (optional): numeric [variable](#variables) receiving the new collapsible handle.
* *parentId*: handle of the parent container.
* *title$*: clickable header label displayed on the accordion bar.
* *isOpen* (optional): `1` to render initially expanded, or `0` (default) to render initially collapsed.

**See also:**
* [GWI.COLLAPSIBLE.OPEN](#gwicollapsibleopen-statement)
* [GWI.CARD](#gwicard-statement)
* [GWI.SHELF](#gwishelf-statement)

**Examples:**
```vb
GWI.CARD card, pgMain, "Options"
GWI.COLLAPSIBLE adv, card, "Advanced Settings", 0
GWI.CHECK adv, "Enable verbose logging", 0
GWI.BUTTON adv, "Reset Cache", "b-amber b-sm"
```

<!------------------------------------------------------------------------------->
# GWI.COLLAPSIBLE.OPEN statement

**Purpose:**
Programmatically expand or collapse a collapsible section.

**Syntax:**
> GWI.COLLAPSIBLE.OPEN *collapsId*, *isOpen*

**Remarks:**
Sets the state of *collapsId* (created with [GWI.COLLAPSIBLE](#gwicollapsible-statement)):
* *isOpen* = `1`: expands the section.
* *isOpen* = `0`: collapses the section.

**See also:**
* [GWI.COLLAPSIBLE](#gwicollapsible-statement)

**Examples:**
```vb
GWI.COLLAPSIBLE.OPEN adv, 1 ' expand section programmatically
```

<!------------------------------------------------------------------------------->
# GWI.SCROLL statement

**Purpose:**
Smoothly scroll the active page to bring a specific card or control into view.

**Syntax:**
> GWI.SCROLL *ctrlId*

**Remarks:**
Scrolls the viewport smoothly to the top edge of *ctrlId* (any card, container, or widget handle). Commonly used when handling [GWI.PANEL](#gwipanel-statement) navigation events.

**See also:**
* [GWI.TOP](#gwitop-statement)
* [GWI.PANEL.ITEM](#gwipanelitem-statement)

**Examples:**
```vb
GWI.SCROLL cStats
```

<!------------------------------------------------------------------------------->
# GWI.SHELF statement

**Purpose:**
Create a horizontal multi-column row container to place controls side-by-side.

**Syntax:**
> GWI.SHELF {*shelfId*,} *parentId*, *cols* {, *align$*}

**Remarks:**
Creates a responsive horizontal grid row inside *parentId* (a *cardId*, *collapsId*, or *pageId*) and stores its 1-based numeric handle in *shelfId* (Dogma 4). Pass *shelfId* as the *parentId* of subsequent widget statements to arrange controls side-by-side instead of stacking vertically.

* *shelfId* (optional): numeric [variable](#variables) receiving the new shelf handle.
* *parentId*: handle of the parent container.
* *cols*: number of equal columns (e.g. `2`, `3`, `4`). Use [GWI.SHELF.WEIGHTS](#gwishelfweights-statement) to customize column proportions.
* *align$* (optional): vertical alignment of items within the row — `"top"`, `"center"`, `"bottom"` (default, aligns inputs and buttons cleanly), or `"stretch"`.

**See also:**
* [GWI.SHELF.WEIGHTS](#gwishelfweights-statement)
* [GWI.CARD](#gwicard-statement)
* [GWI.COLLAPSIBLE](#gwicollapsible-statement)

**Examples:**
```vb
GWI.CARD card, pgMain, "Actions"
GWI.SHELF row, card, 3, "stretch"
GWI.BUTTON b1, row, "Save", "b-pri b-sm"
GWI.BUTTON b2, row, "Export", "b-green b-sm"
GWI.BUTTON b3, row, "Delete", "b-red b-sm"
```

<!------------------------------------------------------------------------------->
# GWI.SHELF.WEIGHTS statement

**Purpose:**
Set custom column width proportions for a horizontal shelf container.

**Syntax:**
> GWI.SHELF.WEIGHTS *shelfId*, *weightsCsv$*

**Remarks:**
Overrides the equal column widths of *shelfId* (created with [GWI.SHELF](#gwishelf-statement)) using a comma-separated list of relative weights (CSS grid `fr` units). For example, `"2,1"` creates a 66% / 33% split, and `"3,1,1"` creates a 60% / 20% / 20% split.

**See also:**
* [GWI.SHELF](#gwishelf-statement)

**Examples:**
```vb
GWI.SHELF searchRow, card, 2, "bottom"
GWI.SHELF.WEIGHTS searchRow, "3,1"
GWI.INPUT searchInp, searchRow, "Search", "text", "Keyword..."
GWI.BUTTON searchBtn, searchRow, "Go", "b-pri"
```

<!------------------------------------------------------------------------------->
# GWI.TOP statement

**Purpose:**
Scroll the active GWI page immediately back to the top.

**Syntax:**
> GWI.TOP

**Remarks:**
Resets the vertical scroll position of the active page to `0`. Often called before switching pages or tabs with [GWI.SHOW](#gwishow-statement).

**See also:**
* [GWI.SCROLL](#gwiscroll-statement)
* [GWI.SHOW](#gwishow-statement)

**Examples:**
```vb
GWI.TOP
GWI.SHOW pgHome
```

<!------------------------------------------------------------------------------->
# GWI.AUDIO statement

**Purpose:**
Embed an HTML5 audio player widget inside a GWI container.

**Syntax:**
> GWI.AUDIO {*audId*,} *parentId*, *src$* {, *controls*}

**Remarks:**
Creates an audio player inside *parentId* (a *cardId*, *shelfId*, *collapsId*, or *pageId*) and optionally stores its 1-based numeric handle in *audId* (Dogma 4). Control playback programmatically with [GWI.MEDIA.PLAY](#gwimediaplay-statement), [GWI.MEDIA.STOP](#gwimediastop-statement), [GWI.MEDIA.RESET](#gwimediareset-statement), or change the stream URL with [GWI.MEDIA.SRC](#gwimediasrc-statement).

* *audId* (optional): numeric [variable](#variables) receiving the new audio player handle.
* *parentId*: handle of the parent container.
* *src$*: local file path in `data/`, remote `http://` or `https://` audio URL, or `data:audio/...;base64,...` URI.
* *controls* (optional): `1` (default) to display the native play/pause/scrub bar, or `0` for a hidden audio player controlled strictly from BASIC.

**Restrictions:**
Loading remote `http://` or `https://` streams in a compiled APK requires `#PERM "internet"`.

**See also:**
* [GWI.VIDEO](#gwivideo-statement)
* [GWI.MEDIA.SRC](#gwimediasrc-statement)
* [GWI.MEDIA.PLAY](#gwimediaplay-statement)
* [GWI.MEDIA.STOP](#gwimediastop-statement)
* [GWI.MEDIA.RESET](#gwimediareset-statement)

**Examples:**
```vb
#PERM "internet"
GWI.OPEN
GWI.PAGE pgMedia, "Media"
GWI.CARD cAud, pgMedia, "Radio Stream"
GWI.AUDIO aud, cAud, "https://cesnet.cz", 1
GWI.BUTTON bPlay, cAud, "Play", "b-green b-sm"
GWI.BUTTON bStop, cAud, "Stop", "b-red b-sm"
GWI.SHOW pgMedia
```

<!------------------------------------------------------------------------------->
# GWI.ICON statement

**Purpose:**
Create a tappable vector icon widget with an optional caption label.

**Syntax:**
> GWI.ICON {*icoId*,} *parentId*, *name$* {, *label$*}

**Remarks:**
Renders a crisp built-in SVG icon inside *parentId* and optionally stores its 1-based numeric handle in *icoId* (Dogma 4). Tapping the icon emits an `"ICON"` event whose numeric ID matches *icoId* (via [GWI.EV.ID()](#gwievid-function)) and whose value is the current glyph *name$*.

* *icoId* (optional): numeric [variable](#variables) receiving the new icon handle.
* *parentId*: handle of the parent container.
* *name$*: built-in glyph name — `"home"`, `"user"`, `"star"`, `"heart"`, `"settings"`, `"search"`, `"bell"`, `"mail"`, `"lock"`, `"edit"`, `"trash"`, `"plus"`, `"close"`, `"check"`, `"menu"`, `"refresh"`, `"info"`, `"warning"`, `"success"`, `"error"`, `"phone"`, or `"power"`.
* *label$* (optional): caption displayed beneath the icon, or `""` (default) for an icon without text.

**See also:**
* [GWI.ICON.SET](#gwiiconset-statement)
* [GWI.IMAGE](#gwiimage-statement)
* [GWI.BUTTON](#gwibutton-statement)

**Examples:**
```vb
GWI.CARD cIcons, pgMain, "Quick Actions"
GWI.ICON icFav, cIcons, "star", "Favorite"
GWI.ICON icDel, cIcons, "trash", "Delete"
```

<!------------------------------------------------------------------------------->
# GWI.ICON.SET statement

**Purpose:**
Change the vector glyph displayed by an existing icon widget.

**Syntax:**
> GWI.ICON.SET *icoId*, *name$*

**Remarks:**
Replaces the SVG glyph of *icoId* (created with [GWI.ICON](#gwiicon-statement)) with *name$* without recreating the widget. Useful for toggleable favorite/bookmark icons.

**See also:**
* [GWI.ICON](#gwiicon-statement)

**Examples:**
```vb
starOn = 1 - starOn
IF starOn THEN
  GWI.ICON.SET icFav, "heart"
ELSE
  GWI.ICON.SET icFav, "star"
END IF
```

<!------------------------------------------------------------------------------->
# GWI.IMAGE statement

**Purpose:**
Embed an image widget inside a GWI container.

**Syntax:**
> GWI.IMAGE {*imgId*,} *parentId*, *src$* {, *clickable*}

**Remarks:**
Displays an image inside *parentId* and optionally stores its 1-based numeric handle in *imgId* (Dogma 4). Update the image dynamically later using [GWI.MEDIA.SRC](#gwimediasrc-statement).

* *imgId* (optional): numeric [variable](#variables) receiving the new image handle.
* *parentId*: handle of the parent container.
* *src$*: local image path relative to `data/` (case-sensitive, Dogma 5), `http://`/`https://` URL, or `data:image/...;base64,...` URI.
* *clickable* (optional): `1` to make the image tappable (emitting an `"IMG"` event with *imgId* and *src$*), or `0` (default) for a static image.

**See also:**
* [GWI.MEDIA.SRC](#gwimediasrc-statement)
* [GWI.ICON](#gwiicon-statement)
* [GWI.VIDEO](#gwivideo-statement)

**Examples:**
```vb
GWI.CARD cImg, pgMain, "Banner"
GWI.IMAGE banner, cImg, "logo.png", 1
```

<!------------------------------------------------------------------------------->
# GWI.LOADING statement

**Purpose:**
Show or hide a full-screen modal busy spinner overlay.

**Syntax:**
> GWI.LOADING *isOn* {, *kind$*} {, *text$*}

**Remarks:**
Displays a translucent full-screen backdrop with an animated spinner and status text, blocking user taps while a long operation runs.

* *isOn*: `1` to show the busy overlay, `0` to dismiss it.
* *kind$* (optional): spinner animation style (`"ring"`, `"dots"`, `"bars"`, `"dotring"`, `"dashed"`, `"spokes"`, `"bubbles"`, `"vdots"`, `"disc"`, or `"gradient"`). Default is `"ring"`.
* *text$* (optional): status message displayed beneath the spinner (e.g. `"Saving..."`).

**See also:**
* [GWI.SPINNER](#gwispinner-statement)
* [GWI.PROGRESS](#gwiprogress-statement)

**Examples:**
```vb
GWI.LOADING 1, "gradient", "Processing request..."
SLEEP 1500
GWI.LOADING 0
```

<!------------------------------------------------------------------------------->
# GWI.MEDIA.PLAY statement

**Purpose:**
Start or resume playback on an audio or video widget.

**Syntax:**
> GWI.MEDIA.PLAY *mediaId*

**Remarks:**
Calls `.play()` on the audio or video element identified by *mediaId* (created with [GWI.AUDIO](#gwiaudio-statement) or [GWI.VIDEO](#gwivideo-statement)).

**See also:**
* [GWI.MEDIA.STOP](#gwimediastop-statement)
* [GWI.MEDIA.RESET](#gwimediareset-statement)
* [GWI.MEDIA.SRC](#gwimediasrc-statement)
* [GWI.AUDIO](#gwiaudio-statement)
* [GWI.VIDEO](#gwivideo-statement)

**Examples:**
```vb
GWI.MEDIA.PLAY aud
```

<!------------------------------------------------------------------------------->
# GWI.MEDIA.RESET statement

**Purpose:**
Pause playback and rewind an audio or video widget back to the beginning (`0:00`).

**Syntax:**
> GWI.MEDIA.RESET *mediaId*

**Remarks:**
Stops playback and resets `currentTime = 0` on *mediaId* (created with [GWI.AUDIO](#gwiaudio-statement) or [GWI.VIDEO](#gwivideo-statement)).

**See also:**
* [GWI.MEDIA.PLAY](#gwimediaplay-statement)
* [GWI.MEDIA.STOP](#gwimediastop-statement)
* [GWI.AUDIO](#gwiaudio-statement)
* [GWI.VIDEO](#gwivideo-statement)

**Examples:**
```vb
GWI.MEDIA.RESET vid
```

<!------------------------------------------------------------------------------->
# GWI.MEDIA.SRC statement

**Purpose:**
Change the media source URL (and optional video poster) of an existing image, audio, or video widget.

**Syntax:**
> GWI.MEDIA.SRC *mediaId*, *src$* {, *poster$*}

**Remarks:**
Updates the `src` attribute of *mediaId* (created with [GWI.IMAGE](#gwiimage-statement), [GWI.AUDIO](#gwiaudio-statement), or [GWI.VIDEO](#gwivideo-statement)) without recreating the widget.

* *mediaId*: handle of the image, audio, or video widget.
* *src$*: new local path, URL, or `data:` URI.
* *poster$* (optional): new preview thumbnail image path or URL (applicable to video widgets).

**See also:**
* [GWI.IMAGE](#gwiimage-statement)
* [GWI.AUDIO](#gwiaudio-statement)
* [GWI.VIDEO](#gwivideo-statement)

**Examples:**
```vb
GWI.MEDIA.SRC banner, "banner_night.png"
```

<!------------------------------------------------------------------------------->
# GWI.MEDIA.STOP statement

**Purpose:**
Pause playback on an audio or video widget while keeping its current playback position.

**Syntax:**
> GWI.MEDIA.STOP *mediaId*

**Remarks:**
Calls `.pause()` on *mediaId* (created with [GWI.AUDIO](#gwiaudio-statement) or [GWI.VIDEO](#gwivideo-statement)). Use [GWI.MEDIA.RESET](#gwimediareset-statement) if you also want to rewind to `0:00`.

**See also:**
* [GWI.MEDIA.PLAY](#gwimediaplay-statement)
* [GWI.MEDIA.RESET](#gwimediareset-statement)
* [GWI.AUDIO](#gwiaudio-statement)
* [GWI.VIDEO](#gwivideo-statement)

**Examples:**
```vb
GWI.MEDIA.STOP aud
```

<!------------------------------------------------------------------------------->
# GWI.PROGRESS statement

**Purpose:**
Create a determinate horizontal progress bar widget (`0` to `100`).

**Syntax:**
> GWI.PROGRESS {*prgId*,} *parentId*, *label$*, *initPct* {, *style$*}

**Remarks:**
Renders a labeled progress bar inside *parentId* and stores its 1-based numeric handle in *prgId* (Dogma 4). Update its fill percentage smoothly with [GWI.PROGRESS.SET](#gwiprogressset-statement).

* *prgId* (optional): numeric [variable](#variables) receiving the new progress bar handle.
* *parentId*: handle of the parent container.
* *label$*: caption text displayed above the bar (or `""` for no label).
* *initPct*: initial completion percentage (`0` to `100`).
* *style$* (optional): color style class — `""` (default theme accent), `"b-green"`, `"b-amber"`, or `"b-red"`.

**See also:**
* [GWI.PROGRESS.SET](#gwiprogressset-statement)
* [GWI.SLIDER](#gwislider-statement)
* [GWI.SPINNER](#gwispinner-statement)

**Examples:**
```vb
GWI.PROGRESS pb, card, "Download Progress", 0, "b-green"
```

<!------------------------------------------------------------------------------->
# GWI.PROGRESS.SET statement

**Purpose:**
Update the completion percentage of an existing progress bar.

**Syntax:**
> GWI.PROGRESS.SET *prgId*, *pct*

**Remarks:**
Sets the fill level of *prgId* (created with [GWI.PROGRESS](#gwiprogress-statement)) to *pct* (clamped between `0` and `100`).

**See also:**
* [GWI.PROGRESS](#gwiprogress-statement)

**Examples:**
```vb
FOR p = 0 TO 100 STEP 20
  GWI.PROGRESS.SET pb, p
  SLEEP 100
NEXT p
```

<!------------------------------------------------------------------------------->
# GWI.SPINNER statement

**Purpose:**
Embed an inline animated activity spinner widget inside a container.

**Syntax:**
> GWI.SPINNER {*spnId*,} *parentId*, *kind$* {, *label$*}

**Remarks:**
Renders an inline CSS/SVG loading indicator inside *parentId* and optionally stores its 1-based numeric handle in *spnId* (Dogma 4). Show or hide the spinner dynamically using [GWI.VISIBLE](#gwivisible-statement).

* *spnId* (optional): numeric [variable](#variables) receiving the new spinner handle.
* *parentId*: handle of the parent container.
* *kind$*: animation style — `"ring"`, `"dots"`, `"bars"`, `"dotring"`, `"dashed"`, `"spokes"`, `"bubbles"`, `"vdots"`, `"disc"`, or `"gradient"`.
* *label$* (optional): text label displayed beside or beneath the spinner (or `""`).

**See also:**
* [GWI.LOADING](#gwiloading-statement)
* [GWI.VISIBLE](#gwivisible-statement)
* [GWI.PROGRESS](#gwiprogress-statement)

**Examples:**
```vb
GWI.SPINNER spn, card, "ring", "Syncing data..."
SLEEP 1500
GWI.VISIBLE spn, 0 ' hide spinner when finished
```

<!------------------------------------------------------------------------------->
# GWI.TEXT statement

**Purpose:**
Add a text paragraph or status label widget inside a container.

**Syntax:**
> GWI.TEXT {*txtId*,} *parentId*, *text$*

**Remarks:**
Renders a text block inside *parentId* and optionally stores its 1-based numeric handle in *txtId* (Dogma 4). Update the displayed text later with [GWI.SET.VAL](#gwisetval-statement) or restyle it with [GWI.STYLE.ID](#gwistyleid-statement).

* *txtId* (optional): numeric [variable](#variables) receiving the new text widget handle. Omit (with a leading comma) if the text is static and will not be updated later.
* *parentId*: handle of the parent container.
* *text$*: text content to display.

**See also:**
* [GWI.SET.VAL](#gwisetval-statement)
* [GWI.STYLE.ID](#gwistyleid-statement)
* [GWI.CARD](#gwicard-statement)

**Examples:**
```vb
GWI.TEXT , card, "Static instructions here."
GWI.TEXT statusTxt, card, "Ready."
GWI.SET.VAL statusTxt, "Completed!"
```

<!------------------------------------------------------------------------------->
# GWI.VIDEO statement

**Purpose:**
Embed an HTML5 video player widget inside a GWI container.

**Syntax:**
> GWI.VIDEO {*vidId*,} *parentId*, *src$* {, *poster$*} {, *controls*}

**Remarks:**
Creates a video player inside *parentId* and optionally stores its 1-based numeric handle in *vidId* (Dogma 4). Control playback programmatically with [GWI.MEDIA.PLAY](#gwimediaplay-statement), [GWI.MEDIA.STOP](#gwimediastop-statement), [GWI.MEDIA.RESET](#gwimediareset-statement), or swap videos with [GWI.MEDIA.SRC](#gwimediasrc-statement).

* *vidId* (optional): numeric [variable](#variables) receiving the new video player handle.
* *parentId*: handle of the parent container.
* *src$*: local video path in `data/` or remote `http://`/`https://` video URL.
* *poster$* (optional): preview image path or URL displayed before playback begins (pass `""` or omit for none).
* *controls* (optional): `1` (default) to display native playback controls, or `0` to hide them.

**Restrictions:**
Streaming remote `http://` or `https://` videos in a compiled APK requires `#PERM "internet"`.

**See also:**
* [GWI.AUDIO](#gwiaudio-statement)
* [GWI.IMAGE](#gwiimage-statement)
* [GWI.MEDIA.SRC](#gwimediasrc-statement)
* [GWI.MEDIA.PLAY](#gwimediaplay-statement)
* [GWI.MEDIA.STOP](#gwimediastop-statement)
* [GWI.MEDIA.RESET](#gwimediareset-statement)

**Examples:**
```vb
#PERM "internet"
GWI.CARD cVid, pgMedia, "Video Player"
GWI.VIDEO vid, cVid, "https://example.com", "poster.png", 1
```

<!------------------------------------------------------------------------------->
# GWI.BUTTON statement

**Purpose:**
Create a Material Design push button inside a GWI container.

**Syntax:**
> GWI.BUTTON {*btnId*,} *parentId*, *label$* {, *style$*}

**Remarks:**
Renders a button inside *parentId* and optionally stores its 1-based numeric handle in *btnId* (Dogma 4). Tapping the button emits a `"BTN"` event whose numeric ID matches *btnId* (via [GWI.EV.ID()](#gwievid-function)) and whose value is *label$*.

* *btnId* (optional): numeric [variable](#variables) receiving the new button handle.
* *parentId*: handle of the parent container (`cardId`, `shelfId`, `collapsId`, or `pageId`).
* *label$*: text displayed on the button.
* *style$* (optional): space-separated semantic color and shape modifiers:
  * **Color:** `"b-pri"` (primary accent, default), `"b-sec"` (outlined secondary), `"b-gray"`, `"b-green"`, `"b-amber"`, or `"b-red"`.
  * **Size/Shape:** `"b-sm"` (compact), `"b-round"` (pill-shaped), or `"b-sq"` (square corners). For example: `"b-green b-sm"`.

**See also:**
* [GWI.ICON](#gwiicon-statement)
* [GWI.BAR.BUTTON](#gwibarbutton-statement)
* [GWI.SHELF](#gwishelf-statement)
* [GWI.WAIT$](#gwiwait-function)

**Examples:**
```vb
GWI.CARD card, pgMain, "Actions"
GWI.BUTTON btnSave, card, "Save Changes", "b-pri"
GWI.BUTTON btnDel, card, "Delete", "b-red b-sm"
```

<!------------------------------------------------------------------------------->
# GWI.CHECK statement

**Purpose:**
Create a checkbox input control with a label.

**Syntax:**
> GWI.CHECK {*chkId*,} *parentId*, *label$* {, *isChecked*}

**Remarks:**
Renders a Material Design checkbox inside *parentId* and optionally stores its 1-based numeric handle in *chkId* (Dogma 4). Tapping the checkbox emits a `"CHECK"` event whose numeric ID is *chkId* and whose value is `"1"` (checked) or `"0"` (unchecked).

* *chkId* (optional): numeric [variable](#variables) receiving the new checkbox handle.
* *parentId*: handle of the parent container.
* *label$*: text label displayed beside the checkbox.
* *isChecked* (optional): `1` for initially checked, or `0` (default) for unchecked.

**See also:**
* [GWI.SWITCH](#gwiswitch-statement)
* [GWI.RADIOS](#gwiradios-statement)
* [GWI.GET.CHECK](#gwigetcheck-statement)
* [GWI.SET.VAL](#gwisetval-statement)

**Examples:**
```vb
GWI.CHECK chkTerms, card, "Accept Terms & Conditions", 1
```

<!------------------------------------------------------------------------------->
# GWI.COLOR statement

**Purpose:**
Create a custom color picker control.

**Syntax:**
> GWI.COLOR {*colId*,} *parentId*, *label$* {, *initHex$*}

**Remarks:**
Renders a labeled color swatch picker inside *parentId* and optionally stores its 1-based numeric handle in *colId* (Dogma 4). Selecting a color emits a `"COLOR"` event whose numeric ID is *colId* and whose value is an uppercase `"#RRGGBB"` hex string.

* *colId* (optional): numeric [variable](#variables) receiving the new color picker handle.
* *parentId*: handle of the parent container.
* *label$*: caption text displayed beside or above the color picker.
* *initHex$* (optional): initial hex color (e.g. `"#2563EB"` or `"2563EB"`). Defaults to `"#2563EB"`.

**See also:**
* [GWI.STYLE](#gwistyle-statement)
* [GWI.STYLE.ID](#gwistyleid-statement)
* [GWI.SET.VAL](#gwisetval-statement)

**Examples:**
```vb
GWI.COLOR colAccent, card, "Theme Accent", "#2563EB"
```

<!------------------------------------------------------------------------------->
# GWI.INPUT statement

**Purpose:**
Create a standard text, number, date, time, password, or multi-line textarea input control.

**Syntax:**
> GWI.INPUT {*inpId*,} *parentId*, *label$*, *kind$* {, *placeholder$*}

**Remarks:**
Renders a labeled input field inside *parentId* and optionally stores its 1-based numeric handle in *inpId* (Dogma 4). Read its value with [GWI.GET.VAL](#gwigetval-statement) or [GWI.FORM.REQUEST](#gwiformrequest-statement), or update it with [GWI.SET.VAL](#gwisetval-statement).

* *inpId* (optional): numeric [variable](#variables) receiving the new input handle.
* *parentId*: handle of the parent container.
* *label$*: field label displayed above the input (or `""` for none).
* *kind$*: HTML input type — `"text"`, `"number"`, `"date"`, `"time"`, `"password"` (includes show/hide toggle), `"email"`, `"tel"`, `"url"`, or `"textarea"` (multi-line text box).
* *placeholder$* (optional): hint text shown when the field is empty.

**See also:**
* [GWI.INPUT.X](#gwiinputx-statement)
* [GWI.GET.VAL](#gwigetval-statement)
* [GWI.SET.VAL](#gwisetval-statement)
* [GWI.CLEAR.VAL](#gwiclearval-statement)
* [GWI.FORM.REQUEST](#gwiformrequest-statement)

**Examples:**
```vb
GWI.INPUT inName, card, "Full Name", "text", "Enter your name"
GWI.INPUT inNotes, card, "Notes", "textarea", "Write multi-line notes..."
```

<!------------------------------------------------------------------------------->
# GWI.INPUT.X statement

**Purpose:**
Create an extended input field with custom visual styling, prefix/suffix adornments, or specialized modes (OTP PIN, international phone, clearable search).

**Syntax:**
> GWI.INPUT.X {*inpId*,} *parentId*, *label$*, *kind$*, *placeholder$*, *style$* {, *prefix$*} {, *suffix$*}

**Remarks:**
Renders a styled input control inside *parentId* and optionally stores its 1-based numeric handle in *inpId* (Dogma 4).

* *inpId* (optional): numeric [variable](#variables) receiving the new input handle.
* *parentId*: handle of the parent container.
* *label$*: field label text (or `""`).
* *kind$*: standard input type (`"text"`, `"number"`, `"password"`, `"email"`, `"tel"`, `"date"`, `"time"`, `"textarea"`) or extended type (`"otp"` for segmented PIN boxes, `"phone-flag"` for international phone selector).
* *placeholder$*: hint text shown when empty (for `"otp"`, pass `""`).
* *style$*: visual preset — `"classic"`, `"outline"`, `"underline"`, `"pill"`, `"soft"`, `"big"`, `"clear"` (adds a clear `×` button), or `"icon-left"`.
* *prefix$* (optional): leading text symbol (e.g. `"$"`) or icon name (when *style$* is `"icon-left"`, e.g. `"search"`), or digit count for `"otp"` (e.g. `"6"`).
* *suffix$* (optional): trailing unit text (e.g. `"%"`, `"USD"`) or trailing icon name (e.g. `"search"`).

**See also:**
* [GWI.INPUT](#gwiinput-statement)
* [GWI.GET.VAL](#gwigetval-statement)
* [GWI.FORM.REQUEST](#gwiformrequest-statement)

**Examples:**
```vb
GWI.INPUT.X inAmt, card, "Deposit Amount", "number", "10000", "big", "$", "USD"
GWI.INPUT.X inPin, card, "Verification PIN", "otp", "", "classic", "6", ""
```

<!------------------------------------------------------------------------------->
# GWI.LOCK statement

**Purpose:**
Create an Android-style N×N dot pattern lock widget.

**Syntax:**
> GWI.LOCK {*lockId*,} *parentId*, *gridSize*

**Remarks:**
Renders an interactive grid of connectable dots inside *parentId* and stores its 1-based numeric handle in *lockId* (Dogma 4). Dots are numbered sequentially starting at `1` from top-left to bottom-right (for example `1` through `9` on a `3×3` grid).

Dragging a pattern across the dots—or tapping dots sequentially and calling [GWI.LOCK.SUBMIT](#gwilocksubmit-statement)—emits a `"LOCK"` event whose numeric ID is *lockId* and whose value is a dash-separated sequence such as `"1-4-7-8-9"`.

* *lockId* (optional): numeric [variable](#variables) receiving the new pattern lock handle.
* *parentId*: handle of the parent container.
* *gridSize*: grid dimension from `2` to `6` (typically `3` for a `3×3` lock).

**See also:**
* [GWI.LOCK.RESULT](#gwilockresult-statement)
* [GWI.LOCK.CLEAR](#gwilockclear-statement)
* [GWI.LOCK.SUBMIT](#gwilocksubmit-statement)

**Examples:**
```vb
GWI.CARD card, pgSecurity, "Unlock"
GWI.LOCK lck, card, 3
```

<!------------------------------------------------------------------------------->
# GWI.LOCK.CLEAR statement

**Purpose:**
Clear any entered dots and reset a pattern lock widget.

**Syntax:**
> GWI.LOCK.CLEAR *lockId*

**Remarks:**
Erases the current dot sequence and line path on *lockId* (created with [GWI.LOCK](#gwilock-statement)) without flashing a success or error state.

**See also:**
* [GWI.LOCK](#gwilock-statement)
* [GWI.LOCK.RESULT](#gwilockresult-statement)
* [GWI.LOCK.SUBMIT](#gwilocksubmit-statement)

**Examples:**
```vb
GWI.LOCK.CLEAR lck
```

<!------------------------------------------------------------------------------->
# GWI.LOCK.RESULT statement

**Purpose:**
Provide visual feedback (green success or red error flash) on a pattern lock widget and reset it.

**Syntax:**
> GWI.LOCK.RESULT *lockId*, *isOk*

**Remarks:**
Flashes the pattern lines and active dots on *lockId* (created with [GWI.LOCK](#gwilock-statement)) green (`1`) or red (`0`) briefly, then clears the pattern automatically.

* *lockId*: handle of the pattern lock widget.
* *isOk*: `1` for valid pattern (green flash), `0` for invalid pattern (red flash).

**See also:**
* [GWI.LOCK](#gwilock-statement)
* [GWI.LOCK.CLEAR](#gwilockclear-statement)

**Examples:**
```vb
IF GWI.EV.CMD\((ev\)) = "LOCK" THEN
  IF GWI.EV.VAL\((ev\)) = "1-4-7-8-9" THEN
    GWI.LOCK.RESULT lck, 1
  ELSE
    GWI.LOCK.RESULT lck, 0
  END IF
END IF
```

<!------------------------------------------------------------------------------->
# GWI.LOCK.SUBMIT statement

**Purpose:**
Submit a tap-by-tap dot sequence on a pattern lock widget.

**Syntax:**
> GWI.LOCK.SUBMIT *lockId*

**Remarks:**
For accessibility or devices where dragging is inconvenient, users can tap individual dots one by one on *lockId* (created with [GWI.LOCK](#gwilock-statement)). Calling `GWI.LOCK.SUBMIT` finalizes the tapped dots and emits the `"LOCK"` event just as if the user had lifted their finger after dragging.

**See also:**
* [GWI.LOCK](#gwilock-statement)
* [GWI.LOCK.CLEAR](#gwilockclear-statement)
* [GWI.LOCK.RESULT](#gwilockresult-statement)

**Examples:**
```vb
GWI.LOCK.SUBMIT lck
```

<!------------------------------------------------------------------------------->
# GWI.RADIOS statement

**Purpose:**
Create a mutually exclusive group of radio button options.

**Syntax:**
> GWI.RADIOS {*radId*,} *parentId*, *optionsCsv$*

**Remarks:**
Renders a vertical list of Material Design radio buttons inside *parentId* and stores the group's 1-based numeric handle in *radId* (Dogma 4). The first option is selected by default unless another option is prefixed with `">"`.

Tapping an option emits a `"RADIO"` event whose numeric ID is *radId* (via [GWI.EV.ID()](#gwievid-function)) and whose value is the selected option's text. You can also query the active choice asynchronously with [GWI.GET.RADIO](#gwigetradio-statement) or read it in a form snapshot via [GWI.FORM.REQUEST](#gwiformrequest-statement).

* *radId* (optional): numeric [variable](#variables) receiving the new radio group handle.
* *parentId*: handle of the parent container.
* *optionsCsv$*: comma-separated list of choice labels (e.g. `"Low,Medium,High"` or `"Low,>Medium,High"` to preselect `"Medium"`).

**See also:**
* [GWI.CHECK](#gwicheck-statement)
* [GWI.SELECT](#gwiselect-statement)
* [GWI.GET.RADIO](#gwigetradio-statement)
* [GWI.FORM.REQUEST](#gwiformrequest-statement)

**Examples:**
```vb
GWI.CARD card, pgMain, "Priority"
GWI.RADIOS radPri, card, "Low,>Medium,High"
```

<!------------------------------------------------------------------------------->
# GWI.SELECT statement

**Purpose:**
Create a custom dropdown selectbox control.

**Syntax:**
> GWI.SELECT {*selId*,} *parentId*, *label$*, *optionsCsv$*

**Remarks:**
Renders a styled dropdown selector inside *parentId* and stores its 1-based numeric handle in *selId* (Dogma 4). Choosing an option emits a `"SELECT"` event whose numeric ID is *selId* and whose value is the selected option text. Replace the available options dynamically at runtime with [GWI.SELECT.OPTIONS](#gwiselectoptions-statement).

* *selId* (optional): numeric [variable](#variables) receiving the new selectbox handle.
* *parentId*: handle of the parent container.
* *label$*: field label displayed above the dropdown (or `""`).
* *optionsCsv$*: comma-separated list of items. Supports classic `GW` prefixes:
  * `">Option"`: preselects this option initially.
  * `"#Hint"`: adds a disabled placeholder prompt (e.g. `"#Choose a fruit...,Apple,Banana,>Cherry"`).

**See also:**
* [GWI.SELECT.OPTIONS](#gwiselectoptions-statement)
* [GWI.RADIOS](#gwiradios-statement)
* [GWI.GET.VAL](#gwigetval-statement)
* [GWI.FORM.REQUEST](#gwiformrequest-statement)

**Examples:**
```vb
GWI.SELECT selFruit, card, "Favorite Fruit", "#Choose...,Apple,Banana,>Cherry,Orange"
```

<!------------------------------------------------------------------------------->
# GWI.SELECT.OPTIONS statement

**Purpose:**
Replace the list of options inside an existing dropdown selectbox.

**Syntax:**
> GWI.SELECT.OPTIONS *selId*, *optionsCsv$*

**Remarks:**
Rebuilds the dropdown menu of *selId* (created with [GWI.SELECT](#gwiselect-statement)) with the new comma-separated *optionsCsv$* list. Supports the same `">Option"` (preselected) and `"#Hint"` (disabled placeholder) prefixes as [GWI.SELECT](#gwiselect-statement).

**See also:**
* [GWI.SELECT](#gwiselect-statement)

**Examples:**
```vb
GWI.SELECT.OPTIONS selFruit, "#Pick a citrus...,Lemon,Lime,>Orange,Grapefruit"
```

<!------------------------------------------------------------------------------->
# GWI.SLIDER statement

**Purpose:**
Create a horizontal range slider control with optional live numeric readout.

**Syntax:**
> GWI.SLIDER {*sldId*,} *parentId*, *label$*, *minVal*, *maxVal*, *stepVal*, *initVal* {, *showVal*}

**Remarks:**
Renders an interactive range slider inside *parentId* and stores its 1-based numeric handle in *sldId* (Dogma 4). Dragging the slider emits `"SLIDER"` events whose numeric ID is *sldId* and whose value is the current numeric reading as a string (convert with `VAL(GWI.EV.VAL$(ev$))`).

* *sldId* (optional): numeric [variable](#variables) receiving the new slider handle.
* *parentId*: handle of the parent container.
* *label$*: caption displayed above the slider (or `""`).
* *minVal*: minimum numeric value.
* *maxVal*: maximum numeric value.
* *stepVal*: step increment (e.g. `1`, `5`, or `0.1`).
* *initVal*: initial slider position (between *minVal* and *maxVal*).
* *showVal* (optional): `1` (default) to display a live numeric readout on the right, or `0` to hide the readout.

**See also:**
* [GWI.PROGRESS](#gwiprogress-statement)
* [GWI.SET.VAL](#gwisetval-statement)
* [GWI.GET.VAL](#gwigetval-statement)

**Examples:**
```vb
GWI.SLIDER sldVol, card, "Volume", 0, 100, 5, 50, 1
```

<!------------------------------------------------------------------------------->
# GWI.SWITCH statement

**Purpose:**
Create an animated toggle flip-switch control.

**Syntax:**
> GWI.SWITCH {*swId*,} *parentId*, *label$*, *isOn* {, *style$*}

**Remarks:**
Renders a labeled flip-switch inside *parentId* and stores its 1-based numeric handle in *swId* (Dogma 4). Tapping the switch emits a `"CHECK"` event whose numeric ID is *swId* and whose value is `"1"` (on) or `"0"` (off).

You can toggle the switch programmatically with [GWI.SET.VAL](#gwisetval-statement) (`"1"` or `"0"`) and query its state with [GWI.GET.CHECK](#gwigetcheck-statement) or [GWI.FORM.REQUEST](#gwiformrequest-statement).

* *swId* (optional): numeric [variable](#variables) receiving the new switch handle.
* *parentId*: handle of the parent container.
* *label$*: text label displayed beside the switch.
* *isOn*: `1` for initially ON, or `0` for initially OFF.
* *style$* (optional): visual color theme — `"glossy-blue"` (default), `"glossy-orange"`, `"glossy-red"`, `"soft-green"`, `"soft-red"`, or `"soft-gray"`.

**See also:**
* [GWI.CHECK](#gwicheck-statement)
* [GWI.GET.CHECK](#gwigetcheck-statement)
* [GWI.SET.VAL](#gwisetval-statement)

**Examples:**
```vb
GWI.SWITCH swDark, card, "Enable Dark Mode", 0, "glossy-blue"
GWI.SWITCH swWifi, card, "Auto-Sync", 1, "soft-green"
```

<!------------------------------------------------------------------------------->
# GWI.CHART.BAR statement

**Purpose:**
Render an interactive vertical SVG bar chart inside a GWI container.

**Syntax:**
> GWI.CHART.BAR {*chartId*,} *parentId*, *labels$*, *values$*, *heightPx* {, *colors$*}

**Remarks:**
Draws a responsive SVG bar chart inside *parentId* and optionally stores its 1-based numeric handle in *chartId* (Dogma 4). Tapping a bar emits a `"CHART"` event whose numeric ID is *chartId* (via [GWI.EV.ID()](#gwievid-function)) and whose value is formatted as `"index~label~value"` (1-based index, parseable with [GWI.PART$](#gwipart-function)).

* *chartId* (optional): numeric [variable](#variables) receiving the new chart handle.
* *parentId*: handle of the parent container.
* *labels$*: comma-separated list of category labels (e.g. `"Q1,Q2,Q3,Q4"`).
* *values$*: comma-separated list of numeric values matching *labels$* (e.g. `"120,190,150,240"`).
* *heightPx*: chart height in pixels (e.g. `180`).
* *colors$* (optional): comma-separated hex/CSS color list, or `""` (default) to cycle through the active palette set with [GWI.PALETTE](#gwipalette-statement).

**See also:**
* [GWI.CHART.PIE](#gwichartpie-statement)
* [GWI.CHART.LINE](#gwichartline-statement)
* [GWI.PALETTE](#gwipalette-statement)

**Examples:**
```vb
GWI.CARD cStats, pgMain, "Quarterly Revenue"
GWI.CHART.BAR chBar, cStats, "Q1,Q2,Q3,Q4", "120,190,150,240", 180
```

<!------------------------------------------------------------------------------->
# GWI.CHART.LINE statement

**Purpose:**
Render an interactive SVG line chart inside a GWI container.

**Syntax:**
> GWI.CHART.LINE {*chartId*,} *parentId*, *labels$*, *values$*, *heightPx* {, *lineColor$*} {, *showDots*}

**Remarks:**
Draws a responsive SVG line graph inside *parentId* and optionally stores its 1-based numeric handle in *chartId* (Dogma 4). Tapping a data point emits a `"CHART"` event whose numeric ID is *chartId* and whose value is formatted as `"index~label~value"` (1-based index).

* *chartId* (optional): numeric [variable](#variables) receiving the new chart handle.
* *parentId*: handle of the parent container.
* *labels$*: comma-separated list of X-axis labels (e.g. `"Mon,Tue,Wed,Thu,Fri"`).
* *values$*: comma-separated list of Y-axis numeric values (e.g. `"12,18,15,24,22"`).
* *heightPx*: chart height in pixels (e.g. `180`).
* *lineColor$* (optional): CSS/hex stroke color (e.g. `"#059669"`), or `""` (default) to use the active theme accent color.
* *showDots* (optional): `1` (default) to display interactive circular markers at each data point, or `0` to draw a smooth line only.

**See also:**
* [GWI.CHART.BAR](#gwichartbar-statement)
* [GWI.CHART.PIE](#gwichartpie-statement)
* [GWI.PALETTE](#gwipalette-statement)

**Examples:**
```vb
GWI.CARD cTrend, pgMain, "Daily Activity"
GWI.CHART.LINE chLine, cTrend, "Mon,Tue,Wed,Thu,Fri", "12,18,15,24,22", 180, "#059669", 1
```

<!------------------------------------------------------------------------------->
# GWI.CHART.PIE statement

**Purpose:**
Render an interactive SVG pie/donut chart with legend inside a GWI container.

**Syntax:**
> GWI.CHART.PIE {*chartId*,} *parentId*, *labels$*, *values$*, *heightPx* {, *colors$*}

**Remarks:**
Draws a responsive SVG pie chart inside *parentId* and optionally stores its 1-based numeric handle in *chartId* (Dogma 4). Tapping a slice emits a `"CHART"` event whose numeric ID is *chartId* and whose value is formatted as `"index~label~value"` (1-based index).

* *chartId* (optional): numeric [variable](#variables) receiving the new chart handle.
* *parentId*: handle of the parent container.
* *labels$*: comma-separated slice labels (e.g. `"Basic,HTML,CSS,SVG"`).
* *values$*: comma-separated positive numeric values (e.g. `"40,30,20,10"`).
* *heightPx*: chart height in pixels (e.g. `180`).
* *colors$* (optional): comma-separated slice colors, or `""` (default) to use the active [GWI.PALETTE](#gwipalette-statement).

**See also:**
* [GWI.CHART.BAR](#gwichartbar-statement)
* [GWI.CHART.LINE](#gwichartline-statement)
* [GWI.PALETTE](#gwipalette-statement)

**Examples:**
```vb
GWI.PALETTE "#2563eb,#059669,#d97706,#e11d48"
GWI.CARD cShare, pgMain, "Language Share"
GWI.CHART.PIE chPie, cShare, "Basic,HTML,CSS,SVG", "40,30,20,10", 180
```

<!------------------------------------------------------------------------------->
# GWI.TABLE statement

**Purpose:**
Create a structured multi-column table populated from a 1-dimensional string array.

**Syntax:**
> GWI.TABLE {*tableId*,} *parentId*, *nCols*, *table$[]* {, *clickable*}

**Remarks:**
Renders a responsive HTML table inside *parentId* with *nCols* columns from the 1-based string array *table$[]* and stores its 1-based numeric handle in *tableId* (Dogma 4). Replace the table contents later (for filtering or adding rows) with [GWI.TABLE.FILL](#gwitablefill-statement).

* *tableId* (optional): numeric [variable](#variables) receiving the new table handle.
* *parentId*: handle of the parent container.
* *nCols*: number of columns per row (must be `>= 1`).
* *table$[]*: 1-based string [array](#array-structure) containing cell values in row-major order (`nCols` elements per row). Prefix the first element (or each header cell) with `">"` to render the first row as a styled table header.
* *clickable* (optional): `1` to make data rows tappable, or `0` (default). When tapped, a clickable row emits a `"TABLE"` event whose numeric ID is *tableId* and whose value is formatted as `"rowIndex~col1~col2..."` (1-based data row index).

**See also:**
* [GWI.TABLE.FILL](#gwitablefill-statement)
* [GWI.LISTVIEW](#gwilistview-statement)
* [ARRAY.LOAD](#array-load)

**Examples:**
```vb
ARRAY.LOAD animals$[], _
  ">Animal", ">Food", ">Nemesis", _
  "Dog",     "Bone",  "Cat", _
  "Cat",     "Mouse", "Dog", _
  "Fish",    "Worm",  "Cat"

GWI.CARD cTbl, pgMain, "Food Chain"
GWI.TABLE tbl, cTbl, 3, animals$[], 1
```

<!------------------------------------------------------------------------------->
# GWI.TABLE.FILL statement

**Purpose:**
Replace the rows of an existing GWI table with new data from a 1-dimensional string array.

**Syntax:**
> GWI.TABLE.FILL *tableId*, *table$[]*

**Remarks:**
Replaces all cells of *tableId* (created with [GWI.TABLE](#gwitable-statement)) using the elements of *table$[]*, preserving the table's column count and clickable state. Supports the same leading `">"` header prefix on the first row as [GWI.TABLE](#gwitable-statement).

**See also:**
* [GWI.TABLE](#gwitable-statement)
* [ARRAY.LOAD](#array-load)

**Examples:**
```vb
ARRAY.LOAD updated$[], _
  ">Animal", ">Food", ">Nemesis", _
  "Owl",     "Mouse", "Hawk"

GWI.TABLE.FILL tbl, updated$[]
```

<!------------------------------------------------------------------------------->
# GWI.DB.CLEAR statement

**Purpose:**
Remove all rows from a GWI database listview.

**Syntax:**
> GWI.DB.CLEAR *lvId*

**Remarks:**
Deletes every row currently stored in *lvId* (created with [GWI.LISTVIEW](#gwilistview-statement)) and emits a `"DB_CLEAR"` event whose numeric ID is *lvId* and whose value is `"ALL"`.

**See also:**
* [GWI.LISTVIEW](#gwilistview-statement)
* [GWI.DB.DELETE](#gwidbdelete-statement)
* [GWI.DB.UPSERT](#gwidbupsert-statement)

**Examples:**
```vb
GWI.DB.CLEAR lvTasks
```

<!------------------------------------------------------------------------------->
# GWI.DB.COUNT statement

**Purpose:**
Asynchronously query the total number of rows stored in a GWI database listview.

**Syntax:**
> GWI.DB.COUNT *lvId*, *tag$*

**Remarks:**
Requests the current row count of *lvId* (including any rows hidden by [GWI.DB.FILTER](#gwidbfilter-statement)). The answer arrives in your [GWI.WAIT$](#gwiwait-function) event loop as a `"VAL"` event whose string ID is *tag$* (via [GWI.EV.ID$()](#gwievid-function-1)) and whose value is the numeric row count as a string.

**See also:**
* [GWI.LISTVIEW](#gwilistview-statement)
* [GWI.GET.VAL](#gwigetval-statement)
* [GWI.WAIT$](#gwiwait-function)

**Examples:**
```vb
GWI.DB.COUNT lvTasks, "ROW_TOTAL"
' In event loop:
' IF GWI.EV.CMD\((ev\)) = "VAL" AND GWI.EV.ID\((ev\)) = "ROW_TOTAL" THEN
'   PRINT "Total rows: "; VAL(GWI.EV.VAL\((ev\)))
' END IF
```

<!------------------------------------------------------------------------------->
# GWI.DB.DELETE statement

**Purpose:**
Delete a single row from a GWI database listview by its logical row key.

**Syntax:**
> GWI.DB.DELETE *lvId*, *rowKey$*

**Remarks:**
Removes the row matching *rowKey$* from *lvId* (created with [GWI.LISTVIEW](#gwilistview-statement)) and emits a `"DB_DELETE"` event whose numeric ID is *lvId* and whose value is *rowKey$*. If no row matches *rowKey$*, the statement has no effect.

**See also:**
* [GWI.DB.UPSERT](#gwidbupsert-statement)
* [GWI.DB.CLEAR](#gwidbclear-statement)
* [GWI.DB.SWIPE](#gwidbswipe-statement)

**Examples:**
```vb
GWI.DB.DELETE lvTasks, "T1"
```

<!------------------------------------------------------------------------------->
# GWI.DB.FILTER statement

**Purpose:**
Filter visible rows in a GWI database listview by a text query.

**Syntax:**
> GWI.DB.FILTER *lvId*, *query$*

**Remarks:**
Shows only rows in *lvId* whose title, subtitle, or tag contains *query$* (case-insensitive) without deleting hidden rows from memory. Pass `""` to clear the filter and display all rows again.

**See also:**
* [GWI.LISTVIEW](#gwilistview-statement)
* [GWI.DB.UPSERT](#gwidbupsert-statement)
* [GWI.DB.COUNT](#gwidbcount-statement)

**Examples:**
```vb
GWI.DB.FILTER lvTasks, "ACTIVE" ' show only active tasks
GWI.DB.FILTER lvTasks, ""       ' restore all rows
```

<!------------------------------------------------------------------------------->
# GWI.DB.LOAD statement

**Purpose:**
Restore rows into a GWI database listview from browser local storage.

**Syntax:**
> GWI.DB.LOAD *lvId*, *key$*

**Remarks:**
Loads rows previously saved under *key$* via [GWI.DB.SAVE](#gwidbsave-statement) into *lvId* and emits a `"DB_STORAGE"` event whose numeric ID is *lvId* and whose value is `"LOADED:" + key$` (or `"ERR"` if no saved data exists for *key$*).

**See also:**
* [GWI.DB.SAVE](#gwidbsave-statement)
* [GWI.LISTVIEW](#gwilistview-statement)

**Examples:**
```vb
GWI.DB.LOAD lvTasks, "DEMO_TASKS"
```

<!------------------------------------------------------------------------------->
# GWI.DB.SAVE statement

**Purpose:**
Persist all rows of a GWI database listview to browser local storage.

**Syntax:**
> GWI.DB.SAVE *lvId*, *key$*

**Remarks:**
Serializes the current rows of *lvId* into WebView `localStorage` under *key$* so they survive app restarts, and emits a `"DB_STORAGE"` event whose numeric ID is *lvId* and whose value is `"SAVED:" + key$` (or `"ERR"` on storage failure).

**See also:**
* [GWI.DB.LOAD](#gwidbload-statement)
* [GWI.LISTVIEW](#gwilistview-statement)

**Examples:**
```vb
GWI.DB.SAVE lvTasks, "DEMO_TASKS"
```

<!------------------------------------------------------------------------------->
# GWI.DB.SWIPE statement

**Purpose:**
Configure left and/or right swipe action buttons on a swipe-enabled database listview.

**Syntax:**
> GWI.DB.SWIPE *lvId*, *leftLabel$*, *rightLabel$*

**Remarks:**
Configures swipe-to-reveal action buttons for rows in *lvId* (requires `"swipe"` enabled via [GWI.LISTVIEW.MODE](#gwilistviewmode-statement)):
* *leftLabel$*: label for the left swipe button (amber accent), or `""` to disable left swipe.
* *rightLabel$*: label for the right swipe button (red accent), or `""` to disable right swipe.

Tapping a revealed swipe button emits a `"DB_SWIPE"` event whose numeric ID is *lvId* and whose value is formatted as `"action~rowKey~title~subtitle~tag"` (parseable with [GWI.PART$](#gwipart-function)).

**See also:**
* [GWI.LISTVIEW.MODE](#gwilistviewmode-statement)
* [GWI.LISTVIEW](#gwilistview-statement)
* [GWI.DB.DELETE](#gwidbdelete-statement)

**Examples:**
```vb
GWI.LISTVIEW lvTasks, card
GWI.LISTVIEW.MODE lvTasks, "sortable,swipe"
GWI.DB.SWIPE lvTasks, "Done", "Delete"
```

<!------------------------------------------------------------------------------->
# GWI.DB.UPSERT statement

**Purpose:**
Insert a new row or update an existing row in a GWI database listview.

**Syntax:**
> GWI.DB.UPSERT *lvId*, *rowKey$*, *title$*, *sub$* {, *tag$*}

**Remarks:**
Adds a row identified by *rowKey$* to *lvId* (created with [GWI.LISTVIEW](#gwilistview-statement)), or replaces the existing row if *rowKey$* already exists, and emits a `"DB_UPSERT"` event. Tapping a row emits a `"DB_SELECT"` event whose numeric ID is *lvId* and whose value is `"rowKey~title~subtitle~tag"`.

* *lvId*: handle of the target database listview.
* *rowKey$*: unique string identifier for the row (e.g. `"T1"`).
* *title$*: primary row text. Supports special prefixes for rich lists:
  * `"@@iconName:Title"`: renders a built-in vector icon beside the title (e.g. `"@@bell:Alerts"`).
  * `"@imagePath:Title"`: renders a thumbnail image beside the title (e.g. `"@avatar.png:Alice"`).
  * `">Section Header"`: renders a non-clickable section divider banner.
* *sub$*: secondary subtitle text displayed beneath *title$* (or `""`).
* *tag$* (optional): badge text displayed on the right edge of the row (e.g. `"ACTIVE"`, `"DONE"`), or `""`.

**See also:**
* [GWI.LISTVIEW](#gwilistview-statement)
* [GWI.DB.DELETE](#gwidbdelete-statement)
* [GWI.DB.FILTER](#gwidbfilter-statement)
* [GWI.DB.CLEAR](#gwidbclear-statement)

**Examples:**
```vb
GWI.LISTVIEW lvTasks, card
GWI.DB.UPSERT lvTasks, "D1", ">Project Tasks", ""
GWI.DB.UPSERT lvTasks, "T1", "@@mail:Write Manual", "Document GWI.* statements", "ACTIVE"
GWI.DB.UPSERT lvTasks, "T2", "@icon.png:Ship Release", "Package APK", "TODO"
```

<!------------------------------------------------------------------------------->
# GWI.LISTVIEW statement

**Purpose:**
Create an interactive database-backed listview widget inside a GWI container.

**Syntax:**
> GWI.LISTVIEW {*lvId*,} *parentId*

**Remarks:**
Renders an empty Material Design listview inside *parentId* and stores its 1-based numeric handle in *lvId* (Dogma 4). Populate rows with [GWI.DB.UPSERT](#gwidbupsert-statement) and optionally enable drag-reordering, numbering, or swipe actions with [GWI.LISTVIEW.MODE](#gwilistviewmode-statement).

Tapping a row emits a `"DB_SELECT"` event whose numeric ID is *lvId* (via [GWI.EV.ID()](#gwievid-function)) and whose value is `"rowKey~title~subtitle~tag"`.

**See also:**
* [GWI.LISTVIEW.MODE](#gwilistviewmode-statement)
* [GWI.DB.UPSERT](#gwidbupsert-statement)
* [GWI.DB.SWIPE](#gwidbswipe-statement)
* [GWI.TABLE](#gwitable-statement)

**Examples:**
```vb
GWI.CARD card, pgMain, "Tasks"
GWI.LISTVIEW lvTasks, card
GWI.DB.UPSERT lvTasks, "T1", "Design UI", "Build GWI layout", "DONE"
```

<!------------------------------------------------------------------------------->
# GWI.LISTVIEW.MODE statement

**Purpose:**
Configure interactive behaviors (drag-to-reorder, automatic numbering, swipe actions) on a database listview.

**Syntax:**
> GWI.LISTVIEW.MODE *lvId*, *flags$*

**Remarks:**
Enables one or more comma-separated behavior flags on *lvId* (created with [GWI.LISTVIEW](#gwilistview-statement)):
* `"sortable"`: adds drag handles so the user can reorder rows by dragging. Reordering emits a `"DB_SORT"` event whose numeric ID is *lvId* and whose value is `"rowKey1~rowKey2~rowKey3..."`.
* `"ordered"`: displays automatic 1-based rank numbers (`1`, `2`, `3`...) beside each item.
* `"swipe"`: enables horizontal swipe gestures to reveal action buttons configured via [GWI.DB.SWIPE](#gwidbswipe-statement).

Pass `""` to disable all special modes.

**See also:**
* [GWI.LISTVIEW](#gwilistview-statement)
* [GWI.DB.SWIPE](#gwidbswipe-statement)
* [GWI.DB.UPSERT](#gwidbupsert-statement)

**Examples:**
```vb
GWI.LISTVIEW lvTasks, card
GWI.LISTVIEW.MODE lvTasks, "sortable,ordered,swipe"
GWI.DB.SWIPE lvTasks, "Done", "Delete"
```

<!------------------------------------------------------------------------------->
# GWI.DIALOG statement

**Purpose:**
Display a customizable modal message dialog box with one or two buttons.

**Syntax:**
> GWI.DIALOG *dlgTag$*, *title$*, *msg$*, *icon$*, *ok$* {, *cancel$*}

**Remarks:**
Opens a non-blocking HTML modal dialog over the active GWI page and returns immediately to your event loop. When the user taps a button (or dismisses the dialog), a `"W11_DLG"` event is emitted whose string ID is *dlgTag$* (via [GWI.EV.ID$()](#gwievid-function-1)) and whose value is `"OK"` or `"CANCEL"`.

* *dlgTag$*: unique string identifier used to recognize this dialog in your `"W11_DLG"` event handler.
* *title$*: dialog header title.
* *msg$*: body message text (use `CHR$(10)` for line breaks).
* *icon$*: semantic icon badge — `"info"`, `"success"`, `"warning"`, `"error"`, or `""` for none.
* *ok$*: label for the primary confirmation button (e.g. `"OK"`, `"Got it"`).
* *cancel$* (optional): label for the secondary cancel button (e.g. `"Cancel"`). Omit or pass `""` for a single-button message box.

**See also:**
* [GWI.DIALOG.INFO](#gwidialoginfo-statement)
* [GWI.DIALOG.SUCCESS](#gwidialogsuccess-statement)
* [GWI.DIALOG.WARN](#gwidialogwarn-statement)
* [GWI.DIALOG.ERROR](#gwidialogerror-statement)
* [GWI.DIALOG.CONFIRM](#gwidialogconfirm-statement)
* [GWI.DIALOG.INPUT](#gwidialoginput-statement)
* [GWI.DIALOG.CHECK](#gwidialogcheck-statement)

**Examples:**
```vb
GWI.DIALOG "dlgCustom", "Notice", "Operation completed.", "info", "OK", "Close"
```

<!------------------------------------------------------------------------------->
# GWI.DIALOG.CHECK statement

**Purpose:**
Display a modal confirmation dialog containing an interactive checkbox option.

**Syntax:**
> GWI.DIALOG.CHECK *dlgTag$*, *title$*, *msg$*, *chkLabel$*, *icon$*, *ok$*, *cancel$*

**Remarks:**
Opens a modal dialog with a message, a checkbox, and two action buttons. When closed, it emits a `"W11_DLG"` event whose string ID is *dlgTag$* and whose value is formatted as `"OK~1"`, `"OK~0"`, `"CANCEL~1"`, or `"CANCEL~0"` (where `1` = checked and `0` = unchecked, parseable with [GWI.PART$](#gwipart-function)).

* *dlgTag$*: unique string tag identifying the dialog in `"W11_DLG"` events.
* *title$*: dialog header title.
* *msg$*: body message text.
* *chkLabel$*: checkbox label text. Prefix with `">"` to render the checkbox initially checked (e.g. `">Don't ask again"`).
* *icon$*: semantic icon — `"info"`, `"success"`, `"warning"`, `"error"`, or `""`.
* *ok$*: primary button label (e.g. `"Delete"`).
* *cancel$*: secondary button label (e.g. `"Keep"`).

**See also:**
* [GWI.DIALOG.CONFIRM](#gwidialogconfirm-statement)
* [GWI.DIALOG.INPUT](#gwidialoginput-statement)
* [GWI.PART$](#gwipart-function)

**Examples:**
```vb
GWI.DIALOG.CHECK "dlgCache", "Delete Cache?", "Temporary files will be removed.", ">Don't ask again", "warning", "Delete", "Keep"
```

<!------------------------------------------------------------------------------->
# GWI.DIALOG.CONFIRM statement

**Purpose:**
Display a two-button modal confirmation dialog.

**Syntax:**
> GWI.DIALOG.CONFIRM *dlgTag$*, *title$*, *msg$*, *icon$*, *ok$*, *cancel$*

**Remarks:**
Convenience wrapper around [GWI.DIALOG](#gwidialog-statement) requiring both *ok$* and *cancel$* button labels. Emits a `"W11_DLG"` event with string ID *dlgTag$* and value `"OK"` or `"CANCEL"`.

* *dlgTag$*: unique string tag identifying the dialog.
* *title$*: dialog header title.
* *msg$*: confirmation prompt text.
* *icon$*: semantic icon — `"info"`, `"success"`, `"warning"`, `"error"`, or `""`.
* *ok$*: confirm button label (e.g. `"Yes, Reset"`).
* *cancel$*: cancel button label (e.g. `"Cancel"`).

**See also:**
* [GWI.DIALOG](#gwidialog-statement)
* [GWI.DIALOG.CHECK](#gwidialogcheck-statement)
* [GWI.DIALOG.INPUT](#gwidialoginput-statement)

**Examples:**
```vb
GWI.DIALOG.CONFIRM "dlgReset", "Confirm Reset", "Reset all settings to default?", "warning", "Yes, Reset", "Cancel"
```

<!------------------------------------------------------------------------------->
# GWI.DIALOG.ERROR statement

**Purpose:**
Display a single-button modal error dialog with an error icon.

**Syntax:**
> GWI.DIALOG.ERROR *dlgTag$*, *title$*, *msg$* {, *ok$*}

**Remarks:**
Shorthand for `GWI.DIALOG dlgTag$, title$, msg$, "error", ok$`. Emits a `"W11_DLG"` event with string ID *dlgTag$* and value `"OK"` when dismissed.

* *dlgTag$*: unique string tag identifying the dialog.
* *title$*: dialog header title.
* *msg$*: error description text.
* *ok$* (optional): dismiss button label (defaults to `"OK"`).

**See also:**
* [GWI.DIALOG](#gwidialog-statement)
* [GWI.DIALOG.INFO](#gwidialoginfo-statement)
* [GWI.DIALOG.SUCCESS](#gwidialogsuccess-statement)
* [GWI.DIALOG.WARN](#gwidialogwarn-statement)

**Examples:**
```vb
GWI.DIALOG.ERROR "dlgErr", "Connection Failed", "Unable to reach remote server.", "Close"
```

<!------------------------------------------------------------------------------->
# GWI.DIALOG.INFO statement

**Purpose:**
Display a single-button modal information dialog with an info icon.

**Syntax:**
> GWI.DIALOG.INFO *dlgTag$*, *title$*, *msg$* {, *ok$*}

**Remarks:**
Shorthand for `GWI.DIALOG dlgTag$, title$, msg$, "info", ok$`. Emits a `"W11_DLG"` event with string ID *dlgTag$* and value `"OK"` when dismissed.

* *dlgTag$*: unique string tag identifying the dialog.
* *title$*: dialog header title.
* *msg$*: informational message text.
* *ok$* (optional): dismiss button label (defaults to `"OK"`).

**See also:**
* [GWI.DIALOG](#gwidialog-statement)
* [GWI.DIALOG.SUCCESS](#gwidialogsuccess-statement)
* [GWI.DIALOG.WARN](#gwidialogwarn-statement)
* [GWI.DIALOG.ERROR](#gwidialogerror-statement)

**Examples:**
```vb
GWI.DIALOG.INFO "dlgInfo", "About", "Built with basica GWI.", "Got it"
```

<!------------------------------------------------------------------------------->
# GWI.DIALOG.INPUT statement

**Purpose:**
Display a modal prompt dialog with a single-line input field.

**Syntax:**
> GWI.DIALOG.INPUT *dlgTag$*, *title$*, *msg$*, *defVal$*, *icon$*, *ok$*, *cancel$*

**Remarks:**
Opens a modal dialog containing a text input box and two action buttons. When closed, it emits a `"W11_DLG"` event whose string ID is *dlgTag$* and whose value is formatted as `"OK~typedText"` or `"CANCEL~"` (parseable with [GWI.PART$](#gwipart-function)).

* *dlgTag$*: unique string tag identifying the dialog.
* *title$*: dialog header title.
* *msg$*: prompt instructions displayed above the input box.
* *defVal$*: initial text pre-filled in the input field. Supports classic `GW` type prefixes:
  * `"0>"`: numeric input mode (e.g. `"0>100"`).
  * `"*>"`: masked password input mode (e.g. `"*>"`).
  * `"@>"`: email keyboard mode (e.g. `"@>user@example.com"`).
  * `"<>"`: URL keyboard mode (e.g. `"<>https://"`).
* *icon$*: semantic icon — `"info"`, `"success"`, `"warning"`, `"error"`, `"edit"`, or `""`.
* *ok$*: submit button label (e.g. `"Save"`).
* *cancel$*: cancel button label (e.g. `"Cancel"`).

**See also:**
* [GWI.DIALOG](#gwidialog-statement)
* [GWI.DIALOG.CONFIRM](#gwidialogconfirm-statement)
* [GWI.DIALOG.CHECK](#gwidialogcheck-statement)
* [GWI.PART$](#gwipart-function)

**Examples:**
```vb
GWI.DIALOG.INPUT "dlgRename", "Rename Workspace", "Enter a new title:", "My Studio", "edit", "Save", "Cancel"
```

<!------------------------------------------------------------------------------->
# GWI.DIALOG.SUCCESS statement

**Purpose:**
Display a single-button modal success dialog with a checkmark icon.

**Syntax:**
> GWI.DIALOG.SUCCESS *dlgTag$*, *title$*, *msg$* {, *ok$*}

**Remarks:**
Shorthand for `GWI.DIALOG dlgTag$, title$, msg$, "success", ok$`. Emits a `"W11_DLG"` event with string ID *dlgTag$* and value `"OK"` when dismissed.

* *dlgTag$*: unique string tag identifying the dialog.
* *title$*: dialog header title.
* *msg$*: success message text.
* *ok$* (optional): dismiss button label (defaults to `"OK"`).

**See also:**
* [GWI.DIALOG](#gwidialog-statement)
* [GWI.DIALOG.INFO](#gwidialoginfo-statement)
* [GWI.DIALOG.WARN](#gwidialogwarn-statement)
* [GWI.DIALOG.ERROR](#gwidialogerror-statement)

**Examples:**
```vb
GWI.DIALOG.SUCCESS "dlgDone", "Export Complete", "All records saved successfully.", "Done"
```

<!------------------------------------------------------------------------------->
# GWI.DIALOG.WARN statement

**Purpose:**
Display a single-button modal warning dialog with a warning icon.

**Syntax:**
> GWI.DIALOG.WARN *dlgTag$*, *title$*, *msg$* {, *ok$*}

**Remarks:**
Shorthand for `GWI.DIALOG dlgTag$, title$, msg$, "warning", ok$`. Emits a `"W11_DLG"` event with string ID *dlgTag$* and value `"OK"` when dismissed.

* *dlgTag$*: unique string tag identifying the dialog.
* *title$*: dialog header title.
* *msg$*: warning message text.
* *ok$* (optional): dismiss button label (defaults to `"OK"`).

**See also:**
* [GWI.DIALOG](#gwidialog-statement)
* [GWI.DIALOG.INFO](#gwidialoginfo-statement)
* [GWI.DIALOG.SUCCESS](#gwidialogsuccess-statement)
* [GWI.DIALOG.ERROR](#gwidialogerror-statement)

**Examples:**
```vb
GWI.DIALOG.WARN "dlgWarn", "Storage Notice", "Local cache is at 85% capacity.", "Acknowledge"
```

<!------------------------------------------------------------------------------->
# GWI.CLEAR.VAL statement

**Purpose:**
Clear the current text or value of an input control.

**Syntax:**
> GWI.CLEAR.VAL *ctrlId*

**Remarks:**
Resets the value of *ctrlId* (created with [GWI.INPUT](#gwiinput-statement) or [GWI.INPUT.X](#gwiinputx-statement)) to `""`. Shorthand for `GWI.SET.VAL ctrlId, ""`.

**See also:**
* [GWI.SET.VAL](#gwisetval-statement)
* [GWI.GET.VAL](#gwigetval-statement)
* [GWI.INPUT](#gwiinput-statement)

**Examples:**
```vb
GWI.CLEAR.VAL inNotes
```

<!------------------------------------------------------------------------------->
# GWI.EV.CMD$ function

**Purpose:**
Extract the event command type from a GWI event string.

**Syntax:**
> cmd$ = GWI.EV.CMD$( *ev$* )

**Remarks:**
Returns the first pipe-delimited (`|`) segment of *ev$* (returned by [GWI.WAIT$](#gwiwait-function) or [GWI.POLL$](#gwipoll-function)). Common event commands include `"BTN"`, `"BAR"`, `"TAB"`, `"PANEL"`, `"PANEL_CLOSE"`, `"RADIO"`, `"CHECK"`, `"SLIDER"`, `"SELECT"`, `"COLOR"`, `"COLL"`, `"IMG"`, `"TABLE"`, `"ICON"`, `"LOCK"`, `"VAL"`, `"FORM"`, `"DB_SELECT"`, `"DB_SWIPE"`, `"DB_SORT"`, `"DB_UPSERT"`, `"DB_DELETE"`, `"DB_CLEAR"`, `"DB_STORAGE"`, `"CHART"`, `"W11_DLG"`, `"BAK"`, and `"ERR"`.

**See also:**
* [GWI.WAIT$](#gwiwait-function)
* [GWI.POLL$](#gwipoll-function)
* [GWI.EV.ID](#gwievid-function)
* [GWI.EV.ID$](#gwievid-function-1)
* [GWI.EV.VAL$](#gwievval-function)

**Examples:**
```vb
ev$ = GWI.WAIT$()
cmd$ = GWI.EV.CMD$(ev$)
IF cmd$ = "BAK" THEN END
```

<!------------------------------------------------------------------------------->
# GWI.EV.ID function

**Purpose:**
Extract the numeric handle ID from a GWI event string.

**Syntax:**
> id = GWI.EV.ID( *ev$* )

**Remarks:**
Parses the second pipe-delimited (`|`) segment of *ev$* as a numeric widget/page handle so you can compare it directly against variables returned by `GWI.*` creation statements (such as `IF GWI.EV.ID(ev$) = btnSave THEN ...`).

If the event's ID segment is a non-numeric string tag (for example from [GWI.DIALOG](#gwidialog-statement), [GWI.GET.VAL](#gwigetval-statement), or [GWI.FORM.REQUEST](#gwiformrequest-statement)), `GWI.EV.ID` returns `0` (consistent with [VAL](#val)). Use [GWI.EV.ID$](#gwievid-function-1) to read string tags.

**See also:**
* [GWI.EV.ID$](#gwievid-function-1)
* [GWI.EV.CMD$](#gwievcmd-function)
* [GWI.EV.VAL$](#gwievval-function)
* [GWI.WAIT$](#gwiwait-function)

**Examples:**
```vb
ev$ = GWI.WAIT$()
IF GWI.EV.CMD$(ev$) = "BTN" AND GWI.EV.ID(ev$) = btnSave THEN
  PRINT "Save button tapped!"
END IF
```

<!------------------------------------------------------------------------------->
# GWI.EV.ID$ function

**Purpose:**
Extract the string tag or raw ID segment from a GWI event string.

**Syntax:**
> id$ = GWI.EV.ID$( *ev$* )

**Remarks:**
Returns the second pipe-delimited (`|`) segment of *ev$* as a string. Primarily used to match custom string tags passed to dialogs ([GWI.DIALOG.*](#gwidialog-statement)) or asynchronous value queries ([GWI.GET.VAL](#gwigetval-statement), [GWI.FORM.REQUEST](#gwiformrequest-statement), [GWI.DB.COUNT](#gwidbcount-statement)). For widget handles, prefer the numeric [GWI.EV.ID](#gwievid-function) function.

**See also:**
* [GWI.EV.ID](#gwievid-function)
* [GWI.EV.CMD$](#gwievcmd-function)
* [GWI.EV.VAL$](#gwievval-function)
* [GWI.WAIT$](#gwiwait-function)

**Examples:**
```vb
ev$ = GWI.WAIT$()
IF GWI.EV.CMD$(ev$) = "W11_DLG" AND GWI.EV.ID$(ev$) = "dlgReset" THEN
  PRINT "Dialog closed with: "; GWI.EV.VAL$(ev$)
END IF
```

<!------------------------------------------------------------------------------->
# GWI.EV.VAL$ function

**Purpose:**
Extract the payload value from a GWI event string.

**Syntax:**
> val$ = GWI.EV.VAL$( *ev$* )

**Remarks:**
Returns the third pipe-delimited (`|`) segment of *ev$*. Depending on the event command, *val$* may contain a single value (e.g. slider number, selected text, `"#RRGGBB"` color) or compound tilde-delimited (`~`) fields (e.g. table rows, chart points, form snapshots). Use [GWI.PART$](#gwipart-function) or [GWI.FORM.GET$](#gwiformget-function) to extract individual sub-fields.

**See also:**
* [GWI.EV.CMD$](#gwievcmd-function)
* [GWI.EV.ID](#gwievid-function)
* [GWI.PART$](#gwipart-function)
* [GWI.FORM.GET$](#gwiformget-function)

**Examples:**
```vb
ev$ = GWI.WAIT$()
IF GWI.EV.CMD$(ev$) = "SLIDER" THEN
  GWI.PROGRESS.SET pbMain, VAL(GWI.EV.VAL$(ev$))
END IF
```

<!------------------------------------------------------------------------------->
# GWI.FORM.GET$ function

**Purpose:**
Retrieve a single control's value from a form snapshot returned by [GWI.FORM.REQUEST](#gwiformrequest-statement).

**Syntax:**
> value$ = GWI.FORM.GET$( *form$*, *ctrlId* )

**Remarks:**
Searches the tilde-delimited `id=value~id=value...` payload *form$* (obtained from [GWI.EV.VAL$](#gwievval-function) on a `"FORM"` event) for the entry matching numeric handle *ctrlId* and returns its string value, or `""` if not found.

**See also:**
* [GWI.FORM.REQUEST](#gwiformrequest-statement)
* [GWI.GET.VAL](#gwigetval-statement)
* [GWI.EV.VAL$](#gwievval-function)

**Examples:**
```vb
IF GWI.EV.CMD$(ev$) = "FORM" THEN
  form$ = GWI.EV.VAL$(ev$)
  userName$ = GWI.FORM.GET$(form$, inName)
  isDark$   = GWI.FORM.GET$(form$, swDark)
END IF
```

<!------------------------------------------------------------------------------->
# GWI.FORM.REQUEST statement

**Purpose:**
Asynchronously read the current values of all input controls at once.

**Syntax:**
> GWI.FORM.REQUEST *tag$*

**Remarks:**
Requests a snapshot of every input, selectbox, radio group, checkbox, switch, slider, and color picker currently in the DOM. The response arrives in your event loop as a `"FORM"` event whose string ID is *tag$* (via [GWI.EV.ID$()](#gwievid-function-1)) and whose value is a tilde-delimited list of `ctrlId=value` pairs. Extract individual values with [GWI.FORM.GET$](#gwiformget-function).

**See also:**
* [GWI.FORM.GET$](#gwiformget-function)
* [GWI.GET.VAL](#gwigetval-statement)
* [GWI.WAIT$](#gwiwait-function)

**Examples:**
```vb
GWI.FORM.REQUEST "PROFILE_FORM"
```

<!------------------------------------------------------------------------------->
# GWI.GET.CHECK statement

**Purpose:**
Asynchronously query the checked/on state of a checkbox or flip-switch.

**Syntax:**
> GWI.GET.CHECK *ctrlId*, *tag$*

**Remarks:**
Queries *ctrlId* (created with [GWI.CHECK](#gwicheck-statement) or [GWI.SWITCH](#gwiswitch-statement)). The result arrives in your event loop as a `"VAL"` event whose string ID is *tag$* and whose value is `"1"` (checked/on) or `"0"` (unchecked/off).

**See also:**
* [GWI.CHECK](#gwicheck-statement)
* [GWI.SWITCH](#gwiswitch-statement)
* [GWI.GET.VAL](#gwigetval-statement)
* [GWI.FORM.REQUEST](#gwiformrequest-statement)

**Examples:**
```vb
GWI.GET.CHECK chkAgree, "TERMS_OK"
```

<!------------------------------------------------------------------------------->
# GWI.GET.RADIO statement

**Purpose:**
Asynchronously query the currently selected option of a radio button group.

**Syntax:**
> GWI.GET.RADIO *radId*, *tag$*

**Remarks:**
Queries *radId* (created with [GWI.RADIOS](#gwiradios-statement)). The result arrives in your event loop as a `"VAL"` event whose string ID is *tag$* and whose value is the selected option's text label.

**See also:**
* [GWI.RADIOS](#gwiradios-statement)
* [GWI.GET.VAL](#gwigetval-statement)
* [GWI.FORM.REQUEST](#gwiformrequest-statement)

**Examples:**
```vb
GWI.GET.RADIO radPriority, "PRIORITY_VAL"
```

<!------------------------------------------------------------------------------->
# GWI.GET.VAL statement

**Purpose:**
Asynchronously query the current value of an input, selectbox, slider, color picker, or text widget.

**Syntax:**
> GWI.GET.VAL *ctrlId*, *tag$*

**Remarks:**
Requests the current value of *ctrlId*. The result arrives in your [GWI.WAIT$](#gwiwait-function) event loop as a `"VAL"` event whose string ID is *tag$* (via [GWI.EV.ID$()](#gwievid-function-1)) and whose value is returned by [GWI.EV.VAL$()](#gwievval-function).

For checkboxes/switches use [GWI.GET.CHECK](#gwigetcheck-statement); for radio groups use [GWI.GET.RADIO](#gwigetradio-statement); to read many fields in one round-trip use [GWI.FORM.REQUEST](#gwiformrequest-statement).

**See also:**
* [GWI.SET.VAL](#gwisetval-statement)
* [GWI.CLEAR.VAL](#gwiclearval-statement)
* [GWI.GET.CHECK](#gwigetcheck-statement)
* [GWI.GET.RADIO](#gwigetradio-statement)
* [GWI.FORM.REQUEST](#gwiformrequest-statement)

**Examples:**
```vb
GWI.GET.VAL inSearch, "SEARCH_QUERY"
' In event loop:
' IF GWI.EV.CMD$(ev$) = "VAL" AND GWI.EV.ID$(ev$) = "SEARCH_QUERY" THEN
'   PRINT "User typed: "; GWI.EV.VAL$(ev$)
' END IF
```

<!------------------------------------------------------------------------------->
# GWI.PART$ function

**Purpose:**
Extract the *n*-th delimited piece from a string (1-based).

**Syntax:**
> part$ = GWI.PART$( *s$*, *n*, *sep$* )

**Remarks:**
Splits *s$* using literal plain-text separator *sep$* (not a regular expression, so `"|"` and `"~"` are safe to pass directly) and returns the *n*-th piece (1-based, Dogma 4). Returns `""` if *n* is less than `1` or exceeds the number of pieces.

Designed specifically for unpacking tilde-delimited (`~`) GWI event payloads such as table rows, chart points, database listview selections, and multi-button dialog results.

**See also:**
* [GWI.EV.VAL$](#gwievval-function)
* [GWI.FORM.GET$](#gwiformget-function)
* [PARSE$](#parse-function)

**Examples:**
```vb
raw$ = "OK~New Title"
btn$ = GWI.PART$(raw$, 1, "~") ' "OK"
txt$ = GWI.PART$(raw$, 2, "~") ' "New Title"
```

<!------------------------------------------------------------------------------->
# GWI.POLL$ function

**Purpose:**
Check for the next pending GWI user interaction event without blocking.

**Syntax:**
> ev$ = GWI.POLL$()

**Remarks:**
De-queues and returns the oldest pending event string from the GWI WebView in `"CMD|id|value"` format, or returns `""` immediately if no event is waiting. Use `GWI.POLL$` inside real-time loops that must keep updating animations or timers while checking for UI taps; otherwise prefer the blocking [GWI.WAIT$](#gwiwait-function) function to save battery.

**See also:**
* [GWI.WAIT$](#gwiwait-function)
* [GWI.EV.CMD$](#gwievcmd-function)
* [GWI.EV.ID](#gwievid-function)
* [GWI.EV.VAL$](#gwievval-function)

**Examples:**
```vb
DO
  ev = GWI.POLL()
  IF ev$ <> "" THEN PRINT "Event: "; ev$
  SLEEP 20
UNTIL GWI.EV.CMD(ev) = "BAK"
```

<!------------------------------------------------------------------------------->
# GWI.SET.VAL statement

**Purpose:**
Set the text or value of an existing GWI text widget or input control.

**Syntax:**
> GWI.SET.VAL *ctrlId*, *val$*

**Remarks:**
Updates *ctrlId* immediately in the DOM:
* On [GWI.TEXT](#gwitext-statement): replaces the displayed text content.
* On [GWI.INPUT](#gwiinput-statement) / [GWI.INPUT.X](#gwiinputx-statement) / [GWI.SELECT](#gwiselect-statement) / [GWI.COLOR](#gwicolor-statement): sets the current input value.
* On [GWI.CHECK](#gwicheck-statement) / [GWI.SWITCH](#gwiswitch-statement): pass `"1"` to check/turn ON, or `"0"` to uncheck/turn OFF.
* On [GWI.SLIDER](#gwislider-statement): sets the slider thumb position and live numeric readout.

**See also:**
* [GWI.CLEAR.VAL](#gwiclearval-statement)
* [GWI.GET.VAL](#gwigetval-statement)
* [GWI.TEXT](#gwitext-statement)

**Examples:**
```vb
GWI.SET.VAL txtStatus, "Connected!"
GWI.SET.VAL swBlue, "0"
```

<!------------------------------------------------------------------------------->
# GWI.WAIT$ function

**Purpose:**
Wait synchronously until the next GWI user interaction event occurs and return it.

**Syntax:**
> ev$ = GWI.WAIT$()

**Remarks:**
Pauses execution cleanly (without busy-waiting) until the user taps a control, submits a dialog, triggers an async value response, or presses the Android Back key, then returns the event string in `"CMD|id|value"` format.

If the user presses the Android Back key, `GWI.WAIT$` returns `"BAK"` (so `GWI.EV.CMD$(ev$)` equals `"BAK"`). Parse the returned string with [GWI.EV.CMD$](#gwievcmd-function), [GWI.EV.ID](#gwievid-function), [GWI.EV.ID$](#gwievid-function-1), and [GWI.EV.VAL$](#gwievval-function).

**See also:**
* [GWI.POLL$](#gwipoll-function)
* [GWI.EV.CMD$](#gwievcmd-function)
* [GWI.EV.ID](#gwievid-function)
* [GWI.EV.ID$](#gwievid-function-1)
* [GWI.EV.VAL$](#gwievval-function)

**Examples:**
```vb
DO
  ev = GWI.WAIT()
  cmd$ = GWI.EV.CMD(ev)
  id   = GWI.EV.ID(ev$)
  val$ = GWI.EV.VAL(ev)
UNTIL cmd$ = "BAK"
```

<!------------------------------------------------------------------------------->
# GWI.PALETTE statement

**Purpose:**
Set the default series color palette used by GWI pie, bar, and line charts.

**Syntax:**
> GWI.PALETTE *colorsCsv$*

**Remarks:**
Defines a comma-separated list of CSS/hex colors (for example `"#2563eb,#059669,#d97706,#e11d48,#7c3aed"`) used whenever [GWI.CHART.PIE](#gwichartpie-statement) or [GWI.CHART.BAR](#gwichartbar-statement) is called without an explicit *colors$* argument.

**See also:**
* [GWI.CHART.PIE](#gwichartpie-statement)
* [GWI.CHART.BAR](#gwichartbar-statement)
* [GWI.CHART.LINE](#gwichartline-statement)
* [GWI.THEME](#gwitheme-statement)

**Examples:**
```vb
GWI.PALETTE "#2563eb,#059669,#d97706,#e11d48,#7c3aed"
```

<!------------------------------------------------------------------------------->
# GWI.RESET.STYLE statement

**Purpose:**
Remove all custom [GWI.STYLE](#gwistyle-statement) overrides while keeping the active theme and scale.

**Syntax:**
> GWI.RESET.STYLE

**Remarks:**
Clears any CSS variable overrides applied via [GWI.STYLE](#gwistyle-statement) and restores the default styling of the current [GWI.THEME](#gwitheme-statement) and [GWI.SCALE](#gwiscale-statement).

**See also:**
* [GWI.STYLE](#gwistyle-statement)
* [GWI.STYLE.ID](#gwistyleid-statement)
* [GWI.THEME](#gwitheme-statement)

**Examples:**
```vb
GWI.STYLE "card", "radius", "24"
GWI.STYLE "button", "weight", "800"
SLEEP 1500
GWI.RESET.STYLE
```

<!------------------------------------------------------------------------------->
# GWI.SCALE statement

**Purpose:**
Adjust the global UI size scale factor of the GWI interface.

**Syntax:**
> GWI.SCALE *scaleVal*

**Remarks:**
Scales fonts, padding, icons, and widget dimensions proportionally (`1.0` = normal 100%, `1.15` = 115%, `0.9` = 90%). Can also be passed as the second parameter to [GWI.THEME](#gwitheme-statement).

**See also:**
* [GWI.THEME](#gwitheme-statement)
* [GWI.STYLE](#gwistyle-statement)

**Examples:**
```vb
GWI.SCALE 1.15 ' enlarge UI by 15%
```

<!------------------------------------------------------------------------------->
# GWI.STYLE statement

**Purpose:**
Customize the appearance of a GWI widget category globally across all pages.

**Syntax:**
> GWI.STYLE *part$*, *prop$*, *value$*

**Remarks:**
Overrides a CSS theme token for *part$* across the entire GWI page. Bare numeric values in *value$* default to `px` (or `s` for animation speed).

Supported *part$* and *prop$* combinations:
* `"page"`: `bg`, `color`, `font`, `size`
* `"theme"`: `accent`, `accenttext`, `surface`, `alt`, `text`, `muted`, `border`, `gray`, `success`, `warning`, `error`, `info`, `radius`, `shadow`, `backdrop`
* `"titlebar"`: `bg`, `color`, `size`, `weight`, `pad`, `border`, `align`, `display`
* `"badge"`: `bg`, `color`, `size`, `weight`, `radius`
* `"card"`: `bg`, `border`, `radius`, `pad`, `gap`, `shadow`, `minheight`, `height`, `maxwidth`, `cols`
* `"titlebox"`: `bg`, `color`, `size`, `weight`, `pad`, `border`, `align`
* `"label"`: `color`, `size`, `weight`
* `"text"`: `color`, `size`, `weight`, `align`
* `"input"`: `bg`, `color`, `border`, `focus`, `size`, `weight`, `radius`, `pad`, `height`
* `"choice"`: `bg`, `color`, `border`, `size`, `weight`, `radius`, `active`, `activebg`, `ctrl`
* `"button"`: `size`, `weight`, `radius`, `pad` (all buttons) or `"btn-pri"`, `"btn-sec"`, `"btn-gray"`, `"btn-green"`, `"btn-amber"`, `"btn-red"`: `bg`, `color`, `border`
* `"list"`: `bg`, `color`, `sub`, `size`, `weight`, `border`, `radius`, `tagbg`, `tagcolor`
* `"chart"`: `text`, `axis`, `size`, `legend`
* `"icon"`: `bg`, `color`, `size`, `radius`, `stroke`, `labelcolor`, `labelsize`, `labelweight`
* `"slider"`: `track`, `fill`, `thumb`, `height`, `thumbsize`
* `"progress"`: `track`, `fill`, `height`, `radius`
* `"select"`: `bg`, `color`, `border`, `radius`
* `"image"`: `radius`, `border`
* `"media"`: `radius`, `bg`
* `"footbar"`: `bg`, `color`, `active`, `border`
* `"panel"`: `bg`, `color`, `border`, `width`
* `"table"`: `bg`, `alt`, `headbg`, `headcolor`, `color`, `border`, `radius`, `size`
* `"collapsible"`: `bg`, `border`, `radius`, `color`
* `"spinner"`: `color`, `track`, `size`, `thick`, `speed`, `overlay`, `textcolor`, `textsize`, `textweight`, `color2`, `color3`, `disc`
* `"switch"`: `on`, `on2`, `off`, `off2`, `knob`, `w`, `h`
* `"lock"`: `bg`, `dot`, `active`, `line`, `size`, `dotsize`, `linewidth`, `radius`
* `"dialog"`: `bg`, `border`, `radius`, `width`, `footer`, `backdrop`, `titlecolor`, `titlesize`, `titleweight`, `msgcolor`, `msgsize`, `msgweight`

**See also:**
* [GWI.STYLE.ID](#gwistyleid-statement)
* [GWI.RESET.STYLE](#gwiresetstyle-statement)
* [GWI.THEME](#gwitheme-statement)

**Examples:**
```vb
GWI.STYLE "card", "radius", "20"
GWI.STYLE "button", "weight", "800"
GWI.STYLE "theme", "accent", "#059669"
```

<!------------------------------------------------------------------------------->
# GWI.STYLE.ID statement

**Purpose:**
Apply an inline CSS style property directly to a single GWI page, container, or widget handle.

**Syntax:**
> GWI.STYLE.ID *ctrlId*, *prop$*, *value$*

**Remarks:**
Styles the individual element identified by *ctrlId* without affecting other widgets of the same type. Supports shorthand aliases (`bg`, `color`, `size`, `weight`, `radius`, `border`, `pad`, `width`, `height`, `margin`, `align`) as well as any standard CSS property name.

**See also:**
* [GWI.STYLE](#gwistyle-statement)
* [GWI.RESET.STYLE](#gwiresetstyle-statement)
* [GWI.DOM$](#gwidom-function)

**Examples:**
```vb
GWI.TEXT txtWarn, card, "Attention required!"
GWI.STYLE.ID txtWarn, "color", "#e11d48"
GWI.STYLE.ID txtWarn, "weight", "700"
```

<!------------------------------------------------------------------------------->
# GWI.THEME statement

**Purpose:**
Apply one of the 13 built-in visual themes and optionally set the global UI scale factor.

**Syntax:**
> GWI.THEME *mode$* {, *scaleVal*}

**Remarks:**
Switches the color palette and surface styling of the GWI interface immediately across all pages.

* *mode$*: theme preset name — `"light"` (default), `"dark"`, `"ocean"`, `"forest"`, `"sunset"`, `"pcompat"`, `"white"`, `"blue1"`, `"blue2"`, `"mediumblue"`, `"purple"`, `"mediumpurple"`, or `"blugreen"`.
* *scaleVal* (optional): global UI size multiplier (`1.0` = normal, `1.15` = 15% larger). If omitted, the current scale factor is preserved.

**See also:**
* [GWI.SCALE](#gwiscale-statement)
* [GWI.STYLE](#gwistyle-statement)
* [GWI.RESET.STYLE](#gwiresetstyle-statement)

**Examples:**
```vb
GWI.THEME "ocean", 1.0
```

<!------------------------------------------------------------------------------->
# GWI.TRANSITION statement

**Purpose:**
Set the default page transition animation used whenever [GWI.SHOW](#gwishow-statement) switches pages.

**Syntax:**
> GWI.TRANSITION *kind$* {, *speed$*}

**Remarks:**
Configures the persistent transition effect applied on every subsequent [GWI.SHOW](#gwishow-statement) call. For a single directional transition (such as sliding left or right between tabs), use [GWI.TRANSITION.ONCE](#gwitransitiononce-statement).

* *kind$*: animation style — `"none"`, `"fade"`, `"slide"` (or `"slideleft"`), `"slideright"`, `"slideup"`, `"pop"`, or `"flip"`.
* *speed$* (optional): duration in seconds as a string (e.g. `"0.25"`), or `""` for the built-in default duration.

**See also:**
* [GWI.TRANSITION.ONCE](#gwitransitiononce-statement)
* [GWI.SHOW](#gwishow-statement)
* [GWI.PAGE](#gwipage-statement)

**Examples:**
```vb
GWI.TRANSITION "fade", "0.25"
```

<!------------------------------------------------------------------------------->
# GWI.TRANSITION.ONCE statement

**Purpose:**
Set a one-shot page transition animation for the very next [GWI.SHOW](#gwishow-statement) call.

**Syntax:**
> GWI.TRANSITION.ONCE *kind$* {, *speed$*}

**Remarks:**
Overrides the default transition for the next [GWI.SHOW](#gwishow-statement) call only, then automatically reverts to the default configured with [GWI.TRANSITION](#gwitransition-statement). Ideal for directional tab navigation (`"slideleft"` when moving to a higher tab index, `"slideright"` when moving to a lower tab index).

* *kind$*: `"none"`, `"fade"`, `"slide"` (or `"slideleft"`), `"slideright"`, `"slideup"`, `"pop"`, or `"flip"`.
* *speed$* (optional): duration in seconds (e.g. `"0.3"`), or `""` for default.

**See also:**
* [GWI.TRANSITION](#gwitransition-statement)
* [GWI.SHOW](#gwishow-statement)
* [GWI.TAB.ACTIVE](#gwitabactive-statement)

**Examples:**
```vb
GWI.TRANSITION.ONCE "slideleft", "0.3"
GWI.SHOW pgNext
```

<!------------------------------------------------------------------------------->
# GWI.VISIBLE statement

**Purpose:**
Show or hide an existing GWI container or widget without deleting it.

**Syntax:**
> GWI.VISIBLE *ctrlId*, *isOn*

**Remarks:**
Toggles the visibility of *ctrlId* (`1` = visible, `0` = hidden) while keeping its state and DOM position intact.

**See also:**
* [GWI.SPINNER](#gwispinner-statement)
* [GWI.STYLE.ID](#gwistyleid-statement)

**Examples:**
```vb
GWI.SPINNER spn, card, "ring", "Loading..."
SLEEP 1000
GWI.VISIBLE spn, 0 ' hide spinner
```
