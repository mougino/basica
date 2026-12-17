' This file contains executable examples of
' ISNUMERIC, VAL, INSTR, IS_IN, ARRAY/LIST lengths,
' and FILE.* commands.

PRINT "=== 1. ISNUMERIC() & VAL() ==="
PRINT "Expected: 1, 0, 42.5, 0, 0"
PRINT "Actual  : "; ISNUMERIC("42.5"); ", "; ISNUMERIC("abc"); ", "; _
                    VAL("42.5"); ", "; VAL("abc"); ", "; VAL("")

PRINT ""
PRINT "=== 2. INSTR() & IS_IN() ==="
s$ = "abc123def456def"
PRINT "Expected: 7, 13, 7, 13"
PRINT "Actual  : "; INSTR(s$, "def"); ", "; INSTR(-1, s$, "def"); ", "; _
                    IS_IN("def", s$); ", "; IS_IN("def", s$, -1)

PRINT ""
PRINT "=== 3. ARRAY.LEN, UBOUND, LEN & Array Math ==="
ARRAY.LOAD nums[], 10, 20, 30, 40
ARRAY.LEN nums[], alen
ARRAY.SUM nums[], asum
ARRAY.AVERAGE nums[], aavg
ARRAY.MIN nums[], amin
ARRAY.MAX nums[], amax
PRINT "Expected: 4, 4, 4, 100, 100, 25, 25, 10, 40"
PRINT "Actual  : "; alen; ", "; UBOUND(nums[]); ", "; LEN(nums[]); ", "; _
                    asum; ", "; SUM(nums[]); ", "; aavg; ", "; AVERAGE(nums[]); ", "; _
                    amin; ", "; amax
PRINT "STDDEV / VARIANCE: "; ROUND(STDDEV(nums[]), 2); " / "; ROUND(VARIANCE(nums[]), 2)

PRINT ""
PRINT "=== 4. LIST.LEN, UBOUND(list), LEN(list) ==="
LIST.CREATE S, myList
LIST.ADD myList, "alpha", "beta", "gamma"
LIST.LEN myList, llen
PRINT "Expected: 3, 3, 3"
PRINT "Actual  : "; llen; ", "; UBOUND(myList); ", "; LEN(myList)

PRINT ""
PRINT "=== 5. FILE.* Parameter Order & FILE.EXISTS() ==="
testDir$ = "basica_test_tmp"
testFile$ = testDir$ + "/hello.txt"
FILE.MKDIR testDir$, mkOk
OPEN testFile$ FOR TEXT WRITE AS #f CHR = "UTF-8" 
PRINT #f, "Hello basica!"
CLOSE #f

FILE.EXISTS testFile$, exStmt
exFunc = FILE.EXISTS(testFile$)
FILE.SIZE testFile$, fsz
FILE.TYPE testFile$, ftype
FILE.DIR testDir$, dirEntries$[]
PRINT "Expected: mkdir=1, exists=1/1, size=15, type=1, dirCount=1"
PRINT "Actual  : mkdir="; mkOk; ", exists="; exStmt; "/"; exFunc; _
      ", size="; fsz; ", type="; ftype; ", dirCount="; UBOUND(dirEntries$[])

FILE.RENAME testFile$, testDir$ + "/renamed.txt", renOk
FILE.DELETE testDir$, 1, delOk
PRINT "Expected: rename=1, delete=1, postExists=0"
PRINT "Actual  : rename="; renOk; ", delete="; delOk; ", postExists="; FILE.EXISTS(testDir$)
END
