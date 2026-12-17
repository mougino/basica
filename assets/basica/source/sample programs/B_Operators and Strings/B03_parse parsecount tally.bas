' This file contains executable examples of
' PARSE$, PARSECOUNT, and TALLY string functions.

CLS
PRINT "=== PARSE$, PARSECOUNT & TALLY ==="
PRINT

' 1. Default comma delimiter
csv$ = "apple,banana,,cherry,date"
cnt = PARSECOUNT(csv$)
PRINT "CSV: ["; csv$; "]"
PRINT "PARSECOUNT(csv$) = "; cnt

FOR i = 1 TO cnt
  PRINT "  Field "; i; ": ["; PARSE$(csv$, i); "]"
NEXT

' Negative indexing (from the end)
PRINT "  Last field (-1):  ["; PARSE$(csv$, -1); "]"
PRINT "  2nd to last (-2): ["; PARSE$(csv$, -2); "]"
PRINT "  Out of range (0): ["; PARSE$(csv$, 0); "]"
PRINT "  Out of range (9): ["; PARSE$(csv$, 9); "]"
PRINT

' 2. Custom delimiter set (any character in delim$ splits)
record$ = "key1=val1;key2=val2;key3=val3"
pCnt = PARSECOUNT(record$, "=;")
PRINT "Record: ["; record$; "]"
PRINT "PARSECOUNT(record$, ""=;"") = "; pCnt
FOR i = 1 TO pCnt
  PRINT "  Token "; i; ": ["; PARSE$(record$, "=;", i); "]"
NEXT
PRINT

' 3. TALLY substring occurrences
sample$ = "abracadabra"
PRINT "Sample: ["; sample$; "]"
PRINT "TALLY(sample$, ""a"")    = "; TALLY(sample$, "a")
PRINT "TALLY(sample$, ""abra"") = "; TALLY(sample$, "abra")
PRINT "TALLY(sample$, ""xyz"")  = "; TALLY(sample$, "xyz")

' Non-overlapping match verification
overlap$ = "aaaa"
PRINT "TALLY(""aaaa"", ""aa"")   = "; TALLY(overlap$, "aa")

PRINT
PRINT "PARSE$ / PARSECOUNT / TALLY tests completed!"
END
