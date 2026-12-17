' An SQL Interface Example - Converted to Basica
' Database initialization, table creation (Java 101), and student record insertion

dbname$ = "grades.db"
SQL.OPEN DB_Ptr, dbname$

tbname$ = "java101"
c1$ = "first_name": c2$ = "last_name": c3$ = "grade_average": c4$ = "percent_attendance"

SQL.DROP_TABLE DB_Ptr, tbname$
SQL.NEW_TABLE DB_Ptr, tbname$, c1$, c2$, c3$, c4$

' Insert student records
fn$ = "Betty": ln$ = "Ng": ga$ = "96": pa$ = "100": GOSUB insert
fn$ = "Janice": ln$ = "Chen": ga$ = "88": pa$ = "100": GOSUB insert
fn$ = "Bill": ln$ = "Wilkinson": ga$ = "43": pa$ = "28": GOSUB insert
fn$ = "Jose": ln$ = "Martinez": ga$ = "72": pa$ = "65": GOSUB insert
fn$ = "Tamasin": ln$ = "Washington": ga$ = "91": pa$ = "96": GOSUB insert
fn$ = "Shania": ln$ = "Lewis": ga$ = "82": pa$ = "100": GOSUB insert
fn$ = "Pierre": ln$ = "Thomas": ga$ = "78": pa$ = "65": GOSUB insert
GOTO skip1

insert:
SQL.INSERT DB_Ptr, tbname$, c1$, fn$, c2$, ln$, c3$, ga$, c4$, pa$
RETURN

skip1:
title$ = "First look"
GOSUB show_all
GOTO skip2

show_all:
Columns$ = "_id," + c2$ + "," + c1$ + "," + c3$ + "," + c4$
SQL.QUERY Cursor, DB_Ptr, tbname$, Columns$

show_query_results:
PRINT title$
xdone = 0
DO
  SQL.NEXT xdone, cursor, index$, v1$, v2$, v3$, v4$
  IF NOT xdone THEN PRINT index$, v1$, v2$, v3$, v4$
LOOP UNTIL xdone
PRINT " "
RETURN

skip2:
' Query Betty's grade
Where$ = "first_name = 'Betty' AND last_name = 'Ng' "
SQL.QUERY Cursor, DB_Ptr, tbname$, Columns$, Where$
title$ = " Betty's grade"
GOSUB show_query_results

' Query grades >= 90
Where$ = "grade_average > '89' "
SQL.QUERY Cursor, DB_Ptr, tbname$, Columns$, Where$
title$ = "People with grades of 90 or better."
GOSUB show_query_results

' Delete Bill Wilkinson and show table sorted by last name
Where$ = "first_name = 'Bill' AND last_name = 'Wilkinson' "
SQL.DELETE DB_Ptr, tbname$, Where$
title$ = "Table without Bill Wilkinson"
Order$ = "last_name ASC"
SQL.QUERY Cursor, DB_Ptr, tbname$, Columns$, "", Order$
GOSUB show_query_results

' Update Tamasin's grade to 94
Where$ = "first_name = 'Tamasin' AND last_name = 'Washington' "
SQL.UPDATE DB_Ptr, tbname$, c3$, "94": Where$
SQL.QUERY Cursor, DB_Ptr, tbname$, Columns$, Where$
title$ = "Tamasin's new grade"
GOSUB show_query_results

' Calculate and print class grade average
Columns$ = "grade_average"
SQL.QUERY Cursor, DB_Ptr, tbname$, Columns$
xdone = 0: count = 0: sum = 0
DO
  SQL.NEXT xdone, cursor, v$
  IF NOT xdone THEN
    count = count + 1
    sum = sum + VAL(v$)
  END IF
LOOP UNTIL xdone
PRINT "The class grade average is "; FORMAT$("###.##", sum/count)

SQL.CLOSE DB_Ptr
END
