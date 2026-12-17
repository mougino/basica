' This file contains executable examples of
' REMOVE$ and SPACE$ string functions.

CLS
PRINT "=== REMOVE$ & SPACE$ Test Suite ==="
PRINT

' 1. REMOVE$ basic substring removal
src$ = "Hello, World!"
PRINT "Original:                ["; src$; "]"
PRINT "REMOVE$(src$, ""o""):     ["; REMOVE$(src$, "o"); "]"
PRINT "REMOVE$(src$, "", ""):    ["; REMOVE$(src$, ", "); "]"

' 2. REMOVE$ multiple & overlapping matches
digits$ = "123-456-789-0"
PRINT "REMOVE$(digits$, ""-""):  ["; REMOVE$(digits$, "-"); "]"

repeat$ = "aaaa"
PRINT "REMOVE$(""aaaa"", ""aa""): ["; REMOVE$(repeat$, "aa"); "]"

' 3. REMOVE$ edge cases (case-sensitivity, not found, empty strings)
PRINT "Case-sensitive (""h""):   ["; REMOVE$(src$, "h"); "]"
PRINT "Not found (""xyz""):      ["; REMOVE$(src$, "xyz"); "]"
PRINT "Empty sub$ (""""):        ["; REMOVE$(src$, ""); "]"
PRINT "Empty main$ (""""):       ["; REMOVE$("", "abc"); "]"
PRINT

' 4. SPACE$ standard & zero-length padding
s0$ = SPACE$(0)
s5$ = SPACE$(5)
s10$ = SPACE$(10)

PRINT "LEN(SPACE$(0))  = "; LEN(s0$); " -> ["; s0$; "]"
PRINT "LEN(SPACE$(5))  = "; LEN(s5$); " -> ["; s5$; "]"
PRINT "LEN(SPACE$(10)) = "; LEN(s10$); " -> ["; s10$; "]"

' 5. Combining SPACE$ and REMOVE$
padded$ = "Left" + SPACE$(6) + "Right"
PRINT "Padded:                  ["; padded$; "]"
PRINT "Remove spaces:           ["; REMOVE$(padded$, " "); "]"

PRINT
PRINT "REMOVE$ / SPACE$ tests completed!"
END
