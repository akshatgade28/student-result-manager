# Student Result Manager

A Java console app that keeps a class's marks, works out percentages,
grades and ranks, and saves everything to a CSV file. I wrote it to
practise object-oriented design: small classes that each do one job.

## What it does

- Add, search and remove students (roll number + name)
- Enter and update marks in five subjects, with input validation
- Percentage, letter grade and pass/fail (you need 40 in **every** subject to pass)
- Rank list sorted by total, with shared ranks for ties
- Class statistics: topper, class average, per-subject averages, who failed and in what
- Save to / load from CSV

## Run it

You need a JDK (I compiled and ran it with JDK 21). No libraries, no build tool:

```bash
javac *.java
java Main --demo     # loads the sample file and prints the results
java Main            # interactive menu
```

Output of `java Main --demo`:

```
Demo mode: loading data/sample_students.csv (sample data)
Loaded 8 student(s) from data/sample_students.csv

RANK LIST
Rank  Roll  Name                Total  Percent  Grade Result
1     2     Student B             450   90.00%  O     PASS
2     6     Student F             435   87.00%  A     PASS
3     1     Student A             384   76.80%  B     PASS
4     8     Student H             368   73.60%  B     PASS
5     4     Student D             339   67.80%  C     PASS
6     5     Student E             276   55.20%  D     PASS
7     3     Student C             261   52.20%  F     FAIL
8     7     Student G             213   42.60%  F     FAIL

CLASS STATISTICS
Students      : 8
Topper        : Student B (roll 2) with 90.00%
Class average : 68.15%
Passed        : 6 of 8 (pass mark 40 in every subject)
Subject averages:
  Maths             66.50
  Physics           62.13
  Programming       73.88
  Data Structures   67.13
  English           71.13
Failed: Student C in [Physics]
Failed: Student G in [Maths, Data Structures]
```

In the interactive menu, bad input is rejected and asked for again.
This is part of a real run where I added a student (option 1). The
input was piped in from a script, so the typed answers are not echoed —
they were `9`, `Student J`, `81`, `abc`, `105`, `77`, `64`, `90`, `59`:

```
Roll number: Name: Marks in Maths (0-100): Marks in Physics (0-100):   "abc" is not a whole number.
Marks in Physics (0-100):   Please enter a number from 0 to 100.
Marks in Physics (0-100): Marks in Programming (0-100): Marks in Data Structures (0-100): Marks in English (0-100): Added.
--- Roll 9: Student J ---
  Maths             81
  Physics           77
  Programming       64
  Data Structures   90
  English           59
  Total 371/500   74.20%   Grade B   PASS
```

Option 7 saves to `data/students.csv`, which is loaded automatically
the next time you start the program.

## How it works

| File | Job |
| --- | --- |
| `Subjects.java` | The fixed subject list, max marks (100) and pass mark (40) |
| `Student.java` | One student. Private fields; marks can only be set through `setMark`, which rejects invalid values |
| `Grade.java` | An `enum` mapping a percentage to a letter grade |
| `ResultManager.java` | The collection of students (a `TreeMap` by roll number) plus ranking and statistics. No printing, no files |
| `CsvStore.java` | Reads and writes the CSV. Bad lines are skipped with a warning instead of crashing |
| `Main.java` | The menu, the printing and the input checks |

The grade scale is one I picked for this project (O 90+, A 80+, B 70+,
C 60+, D 50+, E 40+, otherwise F, and F if any subject is below 40). It
is not any university's official scale.

## The data

`data/sample_students.csv` is **sample data**: eight made-up entries
("Student A" to "Student H") with marks I typed in by hand so there is
something to rank. No real students or real results.

## Try next

- Let the subject list be read from a file instead of being fixed in code
- Handle names with commas properly (quoted CSV fields) instead of rejecting them
- Add JUnit tests for `Student`, `Grade` and `ResultManager`
- Export a per-student report card as a text file

## Learning

Built while learning Java and object-oriented programming — AI student at
Shah & Anchor Kutchhi Engineering College (SAKEC), Mumbai.
