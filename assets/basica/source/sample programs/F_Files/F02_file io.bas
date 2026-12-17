' This file contains executable examples of
' modern 1-based File I/O (TEXT, BINARY) and ZIP archive operations.

PRINT "=== 1. Missing Resource Checks (0 on missing resources) ==="
PRINT "Expected: 0.2, 0, 0, 0"
PRINT "Actual  : ";
PRINT .2; ", "; FILE.SIZE("no_such_file.xyz"); ", "; _
      FILE.TYPE("no_such_file.xyz"); ", "; FILE.EXISTS("no_such_file.xyz")

OPEN "no_such_file.xyz" FOR TEXT READ AS #badF
PRINT "Expected: badOpen=0 | Actual: badOpen="; badF

' ---------------------------------------------------------
PRINT ""
PRINT "=== 2. TEXT OPEN (UTF-8), PRINT#, LINE INPUT, EOF, SEEK, SETBOF ==="
baseDir$ = "basica_io_test"
FILE.MKDIR baseDir$, mkOk
txtFile$ = baseDir$ + "/notes.txt"

OPEN txtFile$ FOR TEXT WRITE AS #f1 CHR = "UTF-8"
PRINT #f1, "Line 1: Café"
PRINT #f1, "Line 2:"; 42
PRINT #f1, "A", "B";
PRINT #f1, "C"
CLOSE #f1

' Append a 4th line
OPEN txtFile$ FOR TEXT APPEND AS #f1 CHR = "UTF-8"
PRINT #f1, "Line 4: Appended"
CLOSE #f1

OPEN txtFile$ FOR TEXT READ AS #f1 CHR = "UTF-8"
PRINT "Expected: handle=3, fsize >0, ftype=1"
PRINT "Actual  : handle="; f1; ", fsize="; FILE.SIZE(txtFile$); ", ftype="; FILE.TYPE(txtFile$)

LINE INPUT #f1, l1$
LINE INPUT #f1, l2$
LINE INPUT #f1, l3$
LINE INPUT #f1, l4$
PRINT "Read lines: "; l1$; " | "; l2$; " | "; l3$; " | "; l4$; " | EOF="; EOF(#f1)

' Rewind with SEEK and test SETBOF
SEEK #f1, 1
LINE INPUT #f1, rewindL1$
SETBOF #f1, 2
LINE INPUT #f1, afterBof$
CLOSE
PRINT "Expected: Line 1: Café / Line 2:42 | Actual: "; rewindL1$; " / "; afterBof$

' ---------------------------------------------------------
PRINT ""
PRINT "=== 3. BINARY OPEN, PUT/GET, PUT$/GET$, LOF, SEEK, SETEOF ==="
binFile$ = baseDir$ + "/data.bin"
OPEN binFile$ FOR BINARY WRITE AS #fb
PUT$ #fb, "MAG"
PUT #fb, 123.5, -99
CLOSE #fb

OPEN binFile$ FOR BINARY READ AS #fb
GET$ #fb, 3, hdr$
ptrAfterHdr = SEEK(#fb)
GET #fb, v1, v2
totalBytes = LOF(#fb)
CLOSE #fb
PRINT "Expected: hdr=MAG, seek=4, v1=123.5, v2=-99, lof=19"
PRINT "Actual  : hdr="; hdr$; ", seek="; ptrAfterHdr; ", v1="; v1; ", v2="; v2; ", lof="; totalBytes

' Truncate binary file back to 3 bytes using SETEOF
OPEN binFile$ FOR BINARY APPEND AS #fb
SEEK #fb, 4
SETEOF #fb
CLOSE #fb
PRINT "Expected: truncated size=3 | Actual: truncated size="; FILE.SIZE(binFile$)

' ---------------------------------------------------------
PRINT ""
PRINT "=== 4. FILE.COPY, CHDIR, KILL ==="
copyFile$ = baseDir$ + "/notes_copy.txt"
FILE.COPY txtFile$, copyFile$
PRINT "Expected: copyExists=1 | Actual: copyExists="; FILE.EXISTS(copyFile$)

FILE.ROOT origRoot$
CHDIR baseDir$
PRINT "Expected: relativeExists=1 | Actual: relativeExists="; FILE.EXISTS("notes_copy.txt")
KILL "notes_copy.txt"
PRINT "Expected: afterKill=0 | Actual: afterKill="; FILE.EXISTS("notes_copy.txt")
CHDIR origRoot$

' ---------------------------------------------------------
PRINT ""
PRINT "=== 5. ZIP OPEN, ZWRITE, ZCOUNT, ZDIR, ZREAD, ZIP, UNZIP ==="
zipFile$ = baseDir$ + "/pack.zip"
OPEN zipFile$ FOR ZIP WRITE AS #fz
ZWRITE "Hello inside ZIP!" TO #fz, "sub/readme.txt"
ZWRITE "Second entry" TO #fz, "info.txt"
CLOSE #fz

ZCOUNT zipFile$, zcnt
ZDIR zipFile$, zentries$[]
OPEN zipFile$ FOR ZIP READ AS #fz
ZREAD #fz, "sub/readme.txt" TO zcontent$
CLOSE #fz
PRINT "Expected: count=2, dirLen=2, content=Hello inside ZIP!"
PRINT "Actual  : count="; zcnt; ", dirLen="; UBOUND(zentries$[]); ", content="; zcontent$

' Test folder ZIP and UNZIP
packSrc$ = baseDir$ + "/src_folder"
packZip$ = baseDir$ + "/folder_archive.zip"
packOut$ = baseDir$ + "/extracted_folder"
FILE.MKDIR packSrc$
FILE.COPY txtFile$, packSrc$ + "/copied.txt"
ZIP packSrc$ TO packZip$
UNZIP packZip$ TO packOut$
PRINT "Expected: unzippedExists=1 | Actual: unzippedExists="; FILE.EXISTS(packOut$ + "/copied.txt")

' Clean up all temporary test files
FILE.DELETE baseDir$, 1, cleanOk
PRINT ""
PRINT "Cleanup (FILE.DELETE recurse): "; cleanOk

END
