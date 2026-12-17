 Use Menu->About to access the full manual.
 Alpha key goes to commands that start with that letter (does not work on all devices).
 Tap a command's line: the command will be pasted into the editor.
*
#APP appName$
#DIM ALL
#ICO iconFile$
#INCLUDE file$
#PERM perm$
#PKG packageName$
#RES res1$ {, res2$ ...}
#VER NUM versionCode
#VER STR versionName$
' - Inline or Full-Line Comment
? {exp {, | ;}} ...
ABS(var)
ACOS(var)
APP.BROADCAST action$, data_uri$, package$, component$, mime_type$, categories$, extras_bptr, flags
APP.START action$, data_uri$, package$, component$, mime_type$, categories$, extras_bptr, flags
ARRAY.AVERAGE Array[{start, len}], avg
ARRAY.COPY Src$[{start, len}], Dest$[{{-}n}]
ARRAY.COPY Src[{start, len}], Dest[{{-}n}]
ARRAY.DELETE Array[], Array$[] ...
ARRAY.DIMS Source[]{, {Dims[]}{, NumDims}}
ARRAY.FILL Array$[{start, len}], var$
ARRAY.FILL Array[{start, len}], var
ARRAY.LEN Array$[{start, len}], len
ARRAY.LEN Array[{start, len}], len
ARRAY.LOAD Array$[], var$, ...
ARRAY.LOAD Array[], var, ...
ARRAY.MAX Array[{start, len}], max
ARRAY.MIN Array[{start, len}], min
ARRAY.REVERSE Array$[{start, len}]
ARRAY.REVERSE Array[{start, len}]
ARRAY.SEARCH Array$[{start, len}], value$, result{, start}
ARRAY.SEARCH Array[{start, len}], value, result{, start}
ARRAY.SHUFFLE Array[{start, len}]
ARRAY.SORT Array[{start, len}]
ARRAY.STDDEV Array[{start, len}], stdDev
ARRAY.SUM Array[{start, len}], sum
ARRAY.VARIANCE Array[{start, len}], variance
ASCII(var${, index})
ASIN(var)
ATAN(var)
ATAN2(nexp_y, nexp_x)
AUDIO.ISDONE var
AUDIO.LENGTH len, aft
AUDIO.LOAD aft, filename$
AUDIO.LOOP
AUDIO.PAUSE
AUDIO.PLAY aft {,timeout}
AUDIO.POSITION.CURRENT var
AUDIO.POSITION.SEEK var
AUDIO.RECORD.START fn$
AUDIO.RECORD.STOP
AUDIO.RELEASE aft
AUDIO.STOP
AUDIO.VOLUME left, right
AVERAGE(Array[{start, len}])
BACKGROUND()
BACKGROUND.RESUME
BACKKEY.RESUME
BACKSPACE {count}
BAND(nexp1, nexp2)
BEEP freq, duration
BIN$(var)
BIN(var$)
BLE.CHARACTERISTICS service$, characs$[]
BLE.CLOSE
BLE.CONNECT mac$_sexp
BLE.DEVICES devices_array$[]
BLE.DISCONNECT
BLE.NAME device$, name$_svar
BLE.NOTIFY characteristic$, enable
BLE.OPEN
BLE.PROPERTIES charac$, props
BLE.READ value$_svar
BLE.READ.REQUEST characteristic$
BLE.RSSI device$, rssi
BLE.SCAN enable
BLE.SERVICES services$[]
BLE.STATUS status_var
BLE.TEASERS device$, teasers$[]
BLE.TIMEOUT max_ms
BLE.WRITE characteristic$, data$
BNOT(var)
BOR(nexp1, nexp2)
BROWSE url$
BT.CLOSE
BT.CONNECT {rc,}{0|1}
BT.CONNECT.TO {rc,}{0|1}, mac$
BT.DEVICE.ADDR {rc,} addr$
BT.DEVICE.NAME {rc,} name$
BT.DISCONNECT
BT.GET.PAIRED macList {,nameList}
BT.OPEN {rc,}{0|1}
BT.READ.BYTES var$
BT.READ.READY var
BT.RECONNECT
BT.SET.UUID var$
BT.STATUS {{connect_var}{, name$}{, address$}}
BT.WRITE {exp {, | ;}} ...
BTREADREADY.RESUME
BUNDLE.CLEAR pointer
BUNDLE.CONTAIN pointer, key$, contains
BUNDLE.CREATE pointer
BUNDLE.GET pointer, key$, val|val${, key, val ...}
BUNDLE.KEYS bundle_ptr, list_ptr
BUNDLE.PUT pointer, key$, value|value${, key, val ...}
BUNDLE.REMOVE pointer, key$
BUNDLE.TYPE pointer, key$, type$
BXOR(nexp1, nexp2)
CALL user_defined_function
CASE ELSE
CASE val | IS op val
CBRT(var)
CEIL(var)
CHDIR path$
CHR$(var, ...)
CLIPBOARD.GET var$
CLIPBOARD.PUT var$
CLOSE {#}fileNum1 {, {#}fileNum2 ...}
CLS
CON.COLORS {fg$} {, bg$} {, void$}
CON.EXIT
CON.FONT.SIZE size
CON.FONT.TYPE typeface$|fontPtr
CON.FRONT
CON.GOTO line
CON.HIDE_NAVBAR {flag}
CON.HIDE_STATUSBAR {flag}
CON.HIDE_TITLE {flag}
CON.IMMERSIVE {flag}
CON.LINE.CLEAR row {,column}
CON.LINE.COUNT count
CON.LINE.TEXT line, text$
CON.LINE.TOUCHED line {, press}
CON.ORIENTATION orientation
CON.SAVE filename$
CON.SCREEN {width} {, height}
CON.SELECT sel, Array$[] | list {, title$} {, msg$} {, press}
CON.SET pair$ {, ...}
CON.SHOW.EMPTY flag
CON.SHOW.LINES flag {, lineColor$}
CON.SUBTITLE {subtitle$}, {textcolor$}, {font$}
CON.TAPPED {row} {, col} {, word$} {, press}
CON.TITLE {title$}, {textcolor$}, {backcolor$}, {font$}, {align}
CONTOUCH.RESUME
COS(var)
COSH(var)
DEBUG.DUMP.ARRAY Array[]
DEBUG.DUMP.BUNDLE bundlePtr
DEBUG.DUMP.FN {level}
DEBUG.DUMP.LIST listPtr
DEBUG.DUMP.SCALARS
DEBUG.DUMP.STACK stackPtr
DEBUG.ECHO.OFF
DEBUG.ECHO.ON
DEBUG.OFF
DEBUG.ON
DEBUG.PRINT
DEBUG.SHOW
DEBUG.SHOW.ARRAY Array[]
DEBUG.SHOW.BUNDLE bundlePtr
DEBUG.SHOW.LIST listPtr
DEBUG.SHOW.PROGRAM
DEBUG.SHOW.SCALARS
DEBUG.SHOW.STACK stackPtr
DEBUG.SHOW.WATCH
DEBUG.WATCH var, ...
DECODE$(charset$, buffer$)
DECODE$(type$, {qualifier$}, source$)
DECR var {, step}
DECRYPT pw$, encrypted$, decrypted$
DEVICE var$
DEVICE var|var
DEVICE$(key$)
DEVICE.LANGUAGE var$
DEVICE.LOCALE var$
DEVICE.OS var$
DIALOG.MESSAGE {title$}, {msg$}, sel {, btn1${, btn2${, btn3$}}}
DIALOG.SELECT sel, Array$[]|list, {, title$}
DIALOG.SET pair$ {, ...}
DIM Array [n, n, ...], Array$[n, n, ...] ...
DIR {ok,} path$, Array$[] {, dirmark$}
DO
ELSE
ELSE IF cond THEN
ELSEIF cond THEN
EMAIL.SEND recipient$, subject$, body$
ENCODE$(charset$, source$)
ENCODE$(type$, {qualifier$}, source$)
ENCRYPT {pw$}, source$, encrypted$
END FUNCTION
END IF
ENDIF
END SELECT
END SUB
ENDS_WITH(main$, sub$)
END {msg$}
EOF({#}fileNum)
ERROR$()
EXIT
EXIT DO
EXIT FOR
EXIT FUNCTION
EXIT SUB
EXIT WHILE
EXP(var)
FILE.COPY src$, dest$
FILE.DELETE file$ {, ok}
FILE.DIR {ok,} path$, Array$[] {, dirmark$}
FILE.EXISTS file$, exists
FILE.EXISTS(file$)
FILE.MKDIR {ok,} path$
FILE.RENAME {ok,} old_path$, new_path$
FILE.ROOT var$
FILE.SAF.CHECK rc {, Uri$}
FILE.SAF.DELETE rc, path$
FILE.SAF.DIR path$, Array$[] {, dirmark$}
FILE.SAF.EXISTS rc, path$
FILE.SAF.GET baseUri$ {, dirName$}
FILE.SAF.GRANT baseUri$
FILE.SAF.MKDIR rc, path$
FILE.SAF.OPEN {t b r w a}, file_number, path$
FILE.SAF.RENAME rc, old$, new$
FILE.SAF.REVOKE {Uri$}
FILE.SAF.SET rc, baseUri$
FILE.SIZE file$, size
FILE.SIZE(file$)
FILE.TYPE file$, type
FILE.TYPE(file$)
FLOOR(var)
FONT.CLEAR
FONT.DELETE {font_ptr}
FONT.LOAD font_ptr, filename$
FOR var = start TO end {STEP step}
FORMAT$(pattern$, var)
FORMAT_USING$(locale$, format$ {, exp}...)
FRAC(var)
FTP.CD {ok,} new_directory$
FTP.CLOSE {ok}
FTP.DELETE {ok,} filename$
FTP.DIR {ok,} list
FTP.GET {ok,} source$, destination$
FTP.MKDIR {ok,} directory$
FTP.OPEN {ok,} url$, port, user$, pw$
FTP.PUT {ok,} source$, destination$
FTP.RENAME {ok,} old_filename$, new_filename$
FTP.RMDIR {ok,} directory$
FTPS.LOOPBACK 0|1
FTPS.SET rc,port,username$,password$,welcomeStr$
FTPS.START rc,ip$
FTPS.STOP rc
FUNCTION funcName{$}({param1{$}, ...})
GET {#}fileNum, var1 {, var2 ...}
GET$ {#}fileNum, count, buffer$
GLOBAL var1{$} {, var2{$} ...}
GOSUB index, label... / Return
GOSUB label / Return
GOTO index, label...
GOTO label
GPS.ACCURACY var
GPS.ALTITUDE var
GPS.BEARING var
GPS.CLOSE
GPS.LATITUDE var
GPS.LOCATION {{time}, {prov$}, {count}, {acc}, {lat}, {long}, {alt}, {bear}, {speed}}
GPS.LONGITUDE var
GPS.OPEN {{status} {,time} {,distance} {,useNET} {,useLAST}}
GPS.PROVIDER var$
GPS.SATELLITES {{count}, {sat_list}}
GPS.SPEED var
GPS.STATUS {{status_var}, {infix}, {inview}, {sat_list}}
GPS.TIME var
GR.ADD obj|arr[]_array[], parm$, value
GR.ANIM.GET.FRAME ani, frame, bmp_ptr
GR.ANIM.LOAD ani, fileName$, w, h, nFrames {, skip}
GR.ANIM.PUT.FRAME ani, frame, bmp_ptr
GR.ANIM.SCAF ani, scale {, smooth}
GR.ANIM.SIZE ani, w, h {, frame}
GR.ARC obj, left, top, right, bottom, start_angle, sweep_angle, fill_mode
GR.BITMAP.BLOT bmpPtr, x, y, width, height {, paint}
GR.BITMAP.CLEAR bmpPtr {, paint}
GR.BITMAP.CREATE bmpPtr, width, height
GR.BITMAP.CROP new_bitmap_ptr, source_bitmap_ptr, x, y, width, height
GR.BITMAP.DELETE bmpPtr
GR.BITMAP.DRAW obj, bmpPtr, x, y
GR.BITMAP.DRAWINTO.END
GR.BITMAP.DRAWINTO.START bmpPtr
GR.BITMAP.FILL bmpPtr, x, y
GR.BITMAP.LOAD bmpPtr, file_name$, scale, smooth
GR.BITMAP.SAVE bmpPtr, filename${, quality}
GR.BITMAP.SCAF bmpPtr, scale {, smooth}
GR.BITMAP.SCALE new_bitmap_ptr, bmpPtr, width, height{, smoothing}
GR.BITMAP.SIZE bmpPtr, width, height
GR.BOUNDED.TOUCH touched, left, top, right, bottom {, scale}
GR.BOUNDED.TOUCH2 touched, left, top, right, bottom {, scale}
GR.BRIGHTNESS var
GR.CAMERA.AUTOSHOOT bm_ptr{, flashMode{, focus_mode}}
GR.CAMERA.MANUALSHOOT bm_ptr{, flashMode{, focus_mode}}
GR.CAMERA.SELECT 1|2
GR.CAMERA.SHOOT bm_ptr
GR.CIRCLE obj, x, y, radius
GR.CLIP.END {obj}
GR.CLIP.START obj, left, top, right, bottom{, RO}
GR.CLOSE
GR.CLS
GR.COLLISION obj1, obj2, collision
GR.COLOR {{{alpha}{, red}{, green}{, blue}}|{color$}{, style}{, paint}}
GR.CONTAINS(object, x, y)
GR.DL.GETZ index, obj {, ...}
GR.DL.MOVE pos,  obj | arr[]_array[]  {, ...}
GR.DL.REMOVE  obj | arr[]_array[]  {, ...}
GR.FRONT flag
GR.GET.BMPIXEL bmpPtr, x, y, alpha, red, green, blue
GR.GET.PARAMS obj, param_array$[]
GR.GET.PIXEL x, y, alpha, red, green, blue
GR.GET.POSITION obj, x, y
GR.GET.TEXTBOUNDS exp, left, top, right, bottom
GR.GET.TYPE obj, type$
GR.GET.VALUE obj {, tag$, value | value$}...
GR.GETDL dl_array[]{, keep_all_objects}
GR.GROUP obj{, obj}...
GR.GROUP.GETDL obj
GR.GROUP.LIST obj, list_ptr
GR.GROUP.NEWDL obj
GR.HIDE obj{, ...}
GR.LINE obj, x1, y1, x2, y2
GR.MODIFY obj | arr[]_array[] {, tag$, value | value$}...
GR.MOTION obj | arr[]_array[] {, ...}
GR.MOTION.ALL
GR.MOTION.MARK
GR.MOVE obj|arr[]_array[] {{, dx}{, dy}}
GR.NEWDL dl_array[{start, len}]
GR.OPEN {{alpha},{red},{green},{blue}|{color$}},{ShowStatusBar},{Orientation}{,window_bg$}
GR.ORIENTATION var
GR.OVAL obj, left, top, right, bottom
GR.PAINT.COPY {{src}{, dst}}
GR.PAINT.GET obj
GR.PAINT.RESET {var}
GR.POINT obj, x, y
GR.POLY obj, list_pointer {, x, y}
GR.PUSH obj|arr[]_array[], dir, speed
GR.RECT obj, left, top, right, bottom
GR.RENDER
GR.ROTATE.END {obj}
GR.ROTATE.START angle, x, y{, obj}
GR.SAVE filename$ {, quality}
GR.SCALE x_factor, y_factor
GR.SCREEN width, height {,denDP}{,denSP}
GR.SCREEN.TO_BITMAP bmp,{x,y,w,h{,scale}}
GR.SET.ACCEL level
GR.SET.ANTIALIAS {{var}{, paint}}
GR.SET.DASH {pattern_list} {,offset} {,radius} {,paint}
GR.SET.PIXELS obj, pixels[{start, len}] {, x, y}
GR.SHOW obj{, ...}
GR.SHOW.TOGGLE obj
GR.SPRITE.DRAW spr, x, y, bmpPtr {, animation}
GR.STATUSBAR {height} {, showing}
GR.SUBTITLE  {subtitle$}, {textcolor$}, {font$}
GR.TEXT.ALIGN {{type}{, paint}}
GR.TEXT.BOLD {{var}{, paint}}
GR.TEXT.DRAW obj, text$, x, y
GR.TEXT.HEIGHT {height} {, up} {, down}
GR.TEXT.ITALIC {flag {, paint}}
GR.TEXT.SCALEX {percent} {, paint}
GR.TEXT.SETFONT {{font_ptr|font_family$} {, style$} {, paint}}
GR.TEXT.SIZE {{size}{, paint}}
GR.TEXT.STRIKE {{var}{, paint}}
GR.TEXT.TYPEFACE {{var} {, style} {, paint}}
GR.TEXT.UNDERLINE {{var}{, paint}}
GR.TEXT.WIDTH var, exp
GR.TITLE {title$}, {textcolor$}, {backcolor$}, {font$}, {align}
GR.TOUCH touched, x, y {, unscale}
GR.TOUCH2 touched, x, y {, unscale}
GR.TWEENS( {obj|arr[]_nexp} {, parm$} {, all} )
GR.TWEEN.ADD obj|arr[], parm$, rate, dur{, delay}
GR.TWEEN.CLEAR {obj|arr[]} {, parm$}
GR.TWEEN.GOAL obj|arr[], parm$, amount, dur{, delay}
GR.TWEEN.PUSH obj|arr[], dir, acc, dur{, delay}
GR.WIDTH {width {, paint}}
GRABFILE result$, path${, unicode_flag}
GRABURL result$, url${, timeout}
GRTOUCH.RESUME
GWI.AUDIO {audId,} parentId, src$ {, controls}
GWI.BAR.BUTTON {btnId,} parentId, side$, icon$ {, label$}
GWI.BUTTON {btnId,} parentId, label$ {, style$}
GWI.CARD {cardId,} pageId {, title$}
GWI.CARD.LAYOUT mode$, cols {, pageId}
GWI.CARD.SIZE minH$, maxW$ {, pageId}
GWI.CHART.BAR {chartId,} parentId, labels$, values$, heightPx {, colors$}
GWI.CHART.LINE {chartId,} parentId, labels$, values$, heightPx {, lineColor$} {, showDots}
GWI.CHART.PIE {chartId,} parentId, labels$, values$, heightPx {, colors$}
GWI.CHECK {chkId,} parentId, label$ {, isChecked}
GWI.CLEAR.VAL ctrlId
GWI.CLOSE
GWI.COLLAPSIBLE {collapsId,} parentId, title$ {, isOpen}
GWI.COLLAPSIBLE.OPEN collapsId, 0|1
GWI.COLOR {colId,} parentId, label$ {, initHex$}
GWI.DB.CLEAR lvId
GWI.DB.COUNT lvId, tag$
GWI.DB.DELETE lvId, rowKey$
GWI.DB.FILTER lvId, query$
GWI.DB.LOAD lvId, key$
GWI.DB.SAVE lvId, key$
GWI.DB.SWIPE lvId, leftLabel$, rightLabel$
GWI.DB.UPSERT lvId, rowKey$, title$, sub$ {, tag$}
GWI.DIALOG dlgTag$, title$, msg$, icon$, ok$ {, cancel$}
GWI.DIALOG.CHECK dlgTag$, title$, msg$, chkLabel$, icon$, ok$, cancel$
GWI.DIALOG.CONFIRM dlgTag$, title$, msg$, icon$, ok$, cancel$
GWI.DIALOG.ERROR dlgTag$, title$, msg$ {, ok$}
GWI.DIALOG.INFO dlgTag$, title$, msg$ {, ok$}
GWI.DIALOG.INPUT dlgTag$, title$, msg$, defVal$, icon$, ok$, cancel$
GWI.DIALOG.SUCCESS dlgTag$, title$, msg$ {, ok$}
GWI.DIALOG.WARN dlgTag$, title$, msg$ {, ok$}
GWI.DOM$(ctrlId)
GWI.EV.CMD$(ev$)
GWI.EV.ID(ev$)
GWI.EV.ID$(ev$)
GWI.EV.VAL$(ev$)
GWI.EXEC jsCode$
GWI.FOOT.TAB {tabId,} parentId, icon$, label$ {, isActive}
GWI.FOOTBAR.CLEAR {parentId}
GWI.FOOTBAR.SHOW 0|1
GWI.FORM.GET$(form$, ctrlId)
GWI.FORM.REQUEST tag$
GWI.GET.CHECK ctrlId, tag$
GWI.GET.RADIO radId, tag$
GWI.GET.VAL ctrlId, tag$
GWI.ICON {icoId,} parentId, name$ {, label$}
GWI.ICON.SET icoId, name$
GWI.IMAGE {imgId,} parentId, src$ {, clickable}
GWI.INPUT {inpId,} parentId, label$, kind$ {, placeholder$}
GWI.INPUT.X {inpId,} parentId, label$, kind$, placeholder$, style$ {, prefix$} {, suffix$}
GWI.LISTVIEW {lvId,} parentId
GWI.LISTVIEW.MODE lvId, flags$
GWI.LOADING 0|1 {, kind$} {, text$}
GWI.LOCK {lockId,} parentId, gridSize
GWI.LOCK.CLEAR lockId
GWI.LOCK.RESULT lockId, isOk
GWI.LOCK.SUBMIT lockId
GWI.MEDIA.PLAY mediaId
GWI.MEDIA.RESET mediaId
GWI.MEDIA.SRC mediaId, src$ {, poster$}
GWI.MEDIA.STOP mediaId
GWI.OPEN {decors} {, orientation} {, window_bg$}
GWI.PAGE pageId, title$ {, badge$}
GWI.PAGE.DELETE pageId
GWI.PALETTE colorsCsv$
GWI.PANEL panelId, parentId, side$, title$ {, subtitle$}
GWI.PANEL.CLOSE
GWI.PANEL.ITEM {itemId,} panelId, icon$, label$ {, isActive} {, targetId}
GWI.PANEL.SHOW panelId
GWI.PART$(s$, n, sep$)
GWI.POLL$()
GWI.PROGRESS {prgId,} parentId, label$, initPct {, style$}
GWI.PROGRESS.SET prgId, pct
GWI.RADIOS {radId,} parentId, optionsCsv$
GWI.RESET.STYLE
GWI.SCALE scaleVal
GWI.SCROLL ctrlId
GWI.SELECT {selId,} parentId, label$, optionsCsv$
GWI.SELECT.OPTIONS selId, optionsCsv$
GWI.SET.VAL ctrlId, val$
GWI.SHELF {shelfId,} parentId, cols {, align$}
GWI.SHELF.WEIGHTS shelfId, weightsCsv$
GWI.SHOW pageId
GWI.SLIDER {sldId,} parentId, label$, minVal, maxVal, stepVal, initVal {, showVal}
GWI.SPINNER {spnId,} parentId, kind$ {, label$}
GWI.STYLE part$, prop$, value$
GWI.STYLE.ID ctrlId, prop$, value$
GWI.SWITCH {swId,} parentId, label$, isOn {, style$}
GWI.TAB.ACTIVE tabId
GWI.TABLE {tableId,} parentId, nCols, table$[] {, clickable}
GWI.TABLE.FILL tableId, table$[]
GWI.TEXT {txtId,} parentId, text$
GWI.THEME mode$ {, scaleVal}
GWI.TITLE title$ {, badge$} {, pageId}
GWI.TOP
GWI.TRANSITION kind$ {, speed$}
GWI.TRANSITION.ONCE kind$ {, speed$}
GWI.VIDEO {vidId,} parentId, src$ {, poster$} {, controls}
GWI.VISIBLE ctrlId, 0|1
GWI.WAIT$()
HEADSET state, type$, mic
HEX$(var)
HEX(var$)
HOME
HTML.CLEAR.CACHE
HTML.CLEAR.HISTORY
HTML.CLOSE
HTML.FRONT
HTML.GET.DATALINK data$
HTML.GO.BACK
HTML.GO.FORWARD
HTML.LOAD.STRING html$
HTML.LOAD.URL file$
HTML.OPEN {Decors}{,Orientation}{,window_bg$}
HTML.ORIENTATION var
HTML.POST url$, list
HTML.SUBTITLE {subtitle$}, {textcolor$}, {font$}
HTML.TITLE {title$}, {textcolor$}, {backcolor$}, {font$}, {align}
HTTP.POST url$, list, result$
HYPOT(nexp_x, nexp_y)
IF cond THEN
INCR var {, step}
INKEY$ var$
INPUT {prompt$ ,|;} result{$} {, title$} {, backkey}
INPUT.BOX buffer$ {, text$} {, title$} {, canceled}
INPUT.INT {prompt$ ,|;} result{$} {, title$} {, backkey}
INPUT.LINE {prompt$}, var$ {, default$} {, canceled}
INPUT.NUM {prompt$ ,|;} result{$} {, title$} {, backkey}
INPUT.PASS {prompt$ ,|;} result{$} {, title$} {, backkey}
INPUT.TEXT {prompt$ ,|;} result{$} {, title$} {, backkey}
INSTR({pos,} main$, sub$)
INT$(var | var$)
INT(var | var$)
IS_APK()
IS_IN(sub$, main${, start})
ISNUMERIC(var$)
ITERATE DO
ITERATE FOR
ITERATE WHILE
JOIN source_array$[], result$ {, separator${, wrapper$}}
JOIN.ALL source_array$[], result$ {, separator${, wrapper$}}
KB.HIDE
KB.SHOW
KB.SHOWING var
KB.TOGGLE
KBTOGGLE.RESUME
KEYPRESS.RESUME
KILL file$
LCASE$(var$)
LEFT$(var$, count)
LEN(var$)
LET
LINE INPUT #fileNum, line$
LIST.ADD pointer{, exp}...
LIST.ADD.ARRAY numeric_list_pointer, Array[{start, len}]
LIST.ADD.ARRAY string_list_pointer, Array$[{start, len}]
LIST.ADD.LIST destination_list_pointer, source_list_pointer
LIST.CLEAR pointer
LIST.COPY from_List,to_List
LIST.CREATE N|S, pointer
LIST.GET pointer, index, var
LIST.INSERT pointer, index, var$|var
LIST.LEN listPtr, len
LIST.REMOVE pointer, index
LIST.REPLACE pointer, index, var$|var
LIST.SEARCH pointer, value|value$, result{, start}
LIST.TOARRAY pointer, Array$[] | Array[]
LIST.TYPE pointer, var$
LOCAL var1{$} {, var2{$} ...}
LOF({#}fileNum)
LOG(var)
LOG10(var)
LOOP UNTIL cond
LOWMEMORY.RESUME
MAX(var, var)
MENU.DISABLE itm1$|idx1{, itm2$|idx2 ...}
MENU.ENABLE itm1$|idx1{, itm2$|idx2 ...}
MENU.GET {label$} {,index}
MENU.SET  itemList$
MENU.SHOW
MENUKEY.RESUME
MENUTAP.RESUME
MID$(var$, start{, count})
MIN(var, var)
MKDIR path$
MOD(nexp1, nexp2)
NEXT {var}
NOTIFY title$, subtitle$, alert$, wait
NOTIFY.CANCEL
NOTIFY.STATUS status
OCT$(var)
OCT(var$)
ON.BACKGROUND:
ON.BACKKEY:
ON.BTREADREADY:
ON.CONTOUCH:
ON.ERROR:
ON.GRTOUCH:
ON.KBTOGGLE:
ON.KEYPRESS:
ON.LOWMEMORY:
ON.MENUKEY:
ON.MENUTAP:
ON.ORIENT:
ON.TIMER:
OPEN file$ FOR BINARY|TEXT|ZIP READ|WRITE|APPEND AS {#}fileNum {LEN = size} {CHR = charset$}
ORIENT.RESUME
PARSE$(var$ {, delimiter$}, index)
PARSECOUNT(var$ {, delimiter$})
PHONE.CALL var$
PHONE.DIAL var$
PHONE.INFO var|var
PHONE.RCV.INIT
PHONE.RCV.NEXT state, number$
PI()
POPUP msg${{, x}{, y}{, duration}}
POW(nexp1, nexp2)
PRINT #fileNum {, exp {, | ;}} ...
PRINT {exp {, | ;}} ...
PRINT.AT line,column; {exp {, | ;}}
PRINT.IMG line,column,tag$,filename${,align}{,scale}
PROGRAM.INFO var|var
PUT {#}fileNum, exp1 {, exp2 ...}
PUT$ {#}fileNum, buffer$
RANDOMIZE({var})
READ.DATA number|string {, number|string..., number|string}
READ.FROM var
READ.NEXT var, ...
REDIM {preserve,}Array[var{, var}...]...
REDIM {PRESERVE} Array[n1 {, n2 ...}]
REM
REMOVE$(main$, sub$)
REPLACE$(var$, argument$, replace$)
RETURN {exp}
RIGHT$(var$, count)
RINGER.GET.MODE var
RINGER.GET.VOLUME vol {, max}
RINGER.SET.MODE var
RINGER.SET.VOLUME var
RND()
ROUND(value{, count{, mode$}})
RUN filename${, data$}
SCREEN.INFO width, height {, density}
SCREEN.ROTATION var
SCREEN.SIZE size[], realsize[], density
SEEK {#}fileNum, pos
SEEK({#}fileNum)
SELECT.DIR rc,path$ {,title$} {,dirLock} {,editable}
SELECT CASE exp
SELECT.FILE rc,path$ {,title$} {,dirLock} {,editable}
SELECT.MULTI rc, Array$[]|list {,title$} {,msg$}
SELECT.MULTIFILE rc,path$,array$[]|list {,title$} {,dirLock}
SENSORS.CLOSE
SENSORS.LIST {size,} sensor_array$[]
SENSORS.OPEN type{:delay}{, type{:delay}, ...}
SENSORS.READ sensor_type, p1, p2, p3
SENSORS.ROTATE az, pitch, roll
SETBOF {#}fileNum, pos
SETEOF {#}fileNum
SETSOF {#}fileNum, pos
SGN(var)
SHIFT(value, bits)
SIN(var)
SINH(var)
SIZE(array[] | array$[] | listptr)
SOCKET.CLIENT.CLOSE
SOCKET.CLIENT.CONNECT server$, port{, wait}
SOCKET.CLIENT.READ.FILE file
SOCKET.CLIENT.READ.LINE line$
SOCKET.CLIENT.READ.READY var
SOCKET.CLIENT.SERVER.IP var$
SOCKET.CLIENT.STATUS status
SOCKET.CLIENT.WRITE.BYTES var$
SOCKET.CLIENT.WRITE.FILE file
SOCKET.CLIENT.WRITE.LINE line$
SOCKET.MYIP array$[]{, var}
SOCKET.MYIP var$
SOCKET.SERVER.CLIENT.IP var
SOCKET.SERVER.CLOSE
SOCKET.SERVER.CONNECT {wait}
SOCKET.SERVER.CREATE port
SOCKET.SERVER.DISCONNECT
SOCKET.SERVER.READ.FILE file
SOCKET.SERVER.READ.LINE var$
SOCKET.SERVER.READ.READY var
SOCKET.SERVER.STATUS status
SOCKET.SERVER.WRITE.BYTES var$
SOCKET.SERVER.WRITE.FILE file
SOCKET.SERVER.WRITE.LINE line$
SOUNDPOOL.LOAD soundID, file_path$
SOUNDPOOL.OPEN MaxStreams
SOUNDPOOL.PAUSE streamID
SOUNDPOOL.PLAY streamID, soundID, rightVolume, leftVolume, priority, loop, rate
SOUNDPOOL.RELEASE
SOUNDPOOL.RESUME streamID
SOUNDPOOL.SETPRIORITY streamID, priority
SOUNDPOOL.SETRATE streamID, rate
SOUNDPOOL.SETVOLUME streamID, leftVolume, rightVolume
SOUNDPOOL.STOP streamID
SOUNDPOOL.UNLOAD soundID
SPACE$(count)
SPLIT result_array$[], var$ {, test$}
SPLIT.ALL result_array$[], var$ {, test$}
SQL.CLOSE DB_pointer
SQL.DELETE DB_pointer, table_name${, where${, count}}
SQL.DROP_TABLE DB_pointer, table_name$
SQL.EXEC DB_pointer, command$
SQL.INSERT DB_pointer, table_name$, C1$, V1$, C2$, V2$, ..., CN$, VN$
SQL.NEW_TABLE DB_pointer, table_name$, C1$, C2$, ..., CN$
SQL.NEXT doneFlag, cursorVar {{, var$}...{, array$[]{, nColVar}}}
SQL.OPEN DB_pointer, DB_name$
SQL.PING result, DB_pointer{, table_name${, column_name$}}
SQL.QUERY cursor, DB_pointer, table_name$, columns$ {, where${, order$}}
SQL.QUERY.LENGTH len, cursor
SQL.QUERY.POSITION position, cursor
SQL.RAW_QUERY cursor, DB_pointer, query$
SQL.UPDATE DB_ptr, table_name$, C1$, V1$, C2$, V2$, ..., CN$, VN${: where$}
SQR(var)
STACK.CLEAR ptr
STACK.CREATE N|S, ptr
STACK.ISEMPTY ptr, var
STACK.PEEK ptr, var|var$
STACK.POP ptr, var|var$
STACK.PUSH ptr, var|var$
STACK.TYPE ptr, var$
STARTS_WITH(main$, sub${, start})
STATIC var1{$} {, var2{$} ...}
STDDEV(Array[{start, len}])
STR$(var)
STT.LISTEN
STT.RESULTS string_list_ptr
SU.CLOSE
SU.OPEN
SU.READ.LINE var$
SU.READ.READY var
SU.WRITE var$
SUB subName({param1{$}, ...})
SUM(Array[{start, len}])
SWAP nvar_a|svar_a, nvar_b|svar_b
SYSTEM.CLOSE
SYSTEM.OPEN
SYSTEM.READ.LINE var$
SYSTEM.READ.READY var
SYSTEM.WRITE var$
TALLY(main$, sub$)
TAN(var)
TIME {time,}Year$, Month$, Day$, Hour$, Minute$, Second$, WeekDay, isDST
TIME()
TIME(year_exp, month_exp, day_exp, hour_exp, minute_exp, second_exp)
TIMER()
TIMER.CLEAR
TIMER.RESUME
TIMER.SET interval
TIMEZONE.GET tz$
TIMEZONE.LIST tz_list_pointer
TIMEZONE.SET {tz$}
TODEGREES(var)
TORADIANS(var)
TRIM$(var${, test$})
TTS.INIT
TTS.SPEAK var$ {, wait}
TTS.SPEAK.TOFILE var$ {, path$}
TTS.STOP
UBOUND(Array[] {, dim})
UCASE$(var$)
UCODE(var${, index})
UNDIM Array[], Array$[], ...
UNTIL cond
UNZIP zipFile$ TO folder$
USING$({locale$}, format$ {, exp}...)
VAL(var$)
VARIANCE(Array[{start, len}])
VERSION$({var})
VIBRATE pattern_array[{start, len}], var
VOLKEYS.OFF
VOLKEYS.ON
WAKELOCK code{, flags}
WEND
WHILE cond
WIFI.INFO {{SSID$}{, BSSID$}{, MAC$}{, IP_var}{, speed}}
WIFI.LOCK code
WORD$(source$, n {, test$})
WORD_ALL$(source$, n {, test$})
ZCOUNT zip$, count
ZDIR zip$, entries$[]
ZIP folder$ TO zipFile$
ZREAD {#}fileNum, entry$ TO buffer$
ZWRITE buffer$ TO {#}fileNum, entry$
