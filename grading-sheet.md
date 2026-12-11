# Group Project: CourseReg — Grading Sheet

> **Confidential: for instructors and markers only.** Do not give students this sheet, `MarkerTests.java` or anything in `solution/`.

**Total:** 100 marks: 75 from automated tests, 25 marked by hand · **Time:** about 20 minutes per group by hand, or a few seconds with [A2Marker](#automatic-marking-with-a2marker)

## How to use this sheet

- **Automated marks (75).** `MarkerTests.java` runs 43 tests and prints PASS, FAIL, TIMEOUT or CRASH for each, with a reason for every failure. Use these scores as they are, apart from the adjustments described below (the Part 4 re-run, the deductions and the judgment calls).
- **Hand marks (25).** M1 to M4 check that each part is built the required way (4 + 2 + 2 + 2 marks), M5 is the group report (10) and M6 is code quality (5). The rule-check warnings at the end of the `MarkerTests` output point to the lines worth reading.
- **Accept equivalent code.** Any correct code that follows the rules earns full marks. Exception messages are never checked, only exception types.
- **Half marks are allowed.** Be consistent across groups. If you are unsure, note the case and ask the instructor.

## Files

| File | Use |
|:--|:--|
| `solution/MarkerTests.java` | The automated tests (75 marks). Never give it to students. |
| `solution/AVLTree.java`, `MinHeap.java`, `HashTable.java`, `WaitlistEntry.java`, `Registrar.java` | The reference solution. The first three are also used for the Part 4 re-run (step 4). |
| `solution/AVLNode.java`, `HashNode.java`, `Student.java`, `Course.java`, `CourseRegApp.java`, `SampleTests.java`, `data/` | Identical to the given files in `starter/`. Always mark with these copies, never with files a group sent. |
| `solution/mark_all.sh` | Runs the tests for every group (see [Marking many submissions](#marking-many-submissions-optional)). |
| `ADS101_TreesHeapsHashing_Solution.md` | The reference solution in one readable file, with a one-line summary of each method. |
| `starter/` | What students received, including `SampleTests.java` (31 checks) and the `README.md` report template. |
| `marker/A2Marker.java`, `A2Marker`, `A2Marker.cmd` | Marks all 100 marks automatically and writes each group's feedback (see [Automatic marking](#automatic-marking-with-a2marker)). Never give it to students: it contains the solution and the tests. |

## Automatic marking with A2Marker

`marker/A2Marker.java` marks a submission out of 100 with no help and writes the feedback for the group. It follows this sheet: the same 43 tests as `MarkerTests`, the Part 4 re-run, the compile fixes, the deductions and the judgment calls, and it decides M1 to M6 itself as described below. Use its marks as they are, read its notes for the marker, and change a mark with `--set` when you disagree.

**Run it** with a JDK 17 or newer, from the folder where the results should go:

```bash
java A2Marker.java group7.zip              # one group: prints its report and saves it
java A2Marker.java submissions/            # a folder of group zips (or unzipped group folders)
java A2Marker.java submissions.zip         # the zip from Canvas's "Download Submissions"
java A2Marker.java group7.zip --set M5=8   # mark one group again, with a mark set by hand
```

`./A2Marker group7.zip` (macOS, Linux) and `A2Marker group7.zip` (Windows, `A2Marker.cmd`) do the same. A correct submission takes about five seconds; code that hangs takes longer, because each test that hangs runs to its time limit. The group's files may be anywhere in the zip (a subfolder, a zip inside the zip, Canvas's renamed files): the report says which files were marked.

**Output.** `A2-results/feedback/<group>.txt` is ready to send: the total, every test with the reason for each failure, and why each other mark was lost. `A2-results/grades.csv` has one row per group (members, each part's tests and design mark, M5, M6, fixes, total) and a notes column; marking a group again replaces its row. The lines under "For the marker" on the screen (the notes column) are not in the feedback: they point to anything worth a second look.

**How it marks what this sheet marks by hand:**

| Item | How A2Marker decides |
|:--|:--|
| M1 to M3: running times | Timing checks run each operation on 131,072 to 200,000 items, set up through the given fields where possible. An operation that cannot finish its calls in 3 seconds (the reference solution needs a fraction of a second) loses the marks in the rubric: M1 −2 for `put`, −1 for `get`/`containsKey`, −1 for `size`/`height`; M2 −1 for `add`/`removeMin`; M3 −1 for `put`/`get`/`containsKey`/`remove`, −1 for `size`/`isEmpty`. |
| M1 to M3: structure | Read from the code. M2 −1 if `toSortedList` does not create a second `MinHeap`. M1 is 0 if `get` works on the group's own trees but not on `AVLNode`s set up through `root`; M2 is 0 if `add` never uses `heap`; M3 is 0 if `put` never uses `buckets`. |
| M4 | −1 for each `Registrar` method that should not search (`findStudent`, `findCourse`, `addStudent`, `addCourse`, `enroll`, `drop`, `listCourses(from, to)`, the two counts) but loops over the data, or calls `valuesInOrder`, `values`, `keysPreOrder` or `toSortedList`, itself or in a helper (at most −2). |
| Unfinished code | When a part earns less than half of its test marks, its design mark is multiplied by twice the fraction earned. M6 is scaled in the same way by the fraction of all 75 test marks. |
| M5 | README.md is read section by section. Contributions: a specific row for each member and everyone's initials (−1 for vague rows, −0.5 for missing initials). Running times: compared with the answer key above, with the same allowances. Design questions: 1 if the answer has all the ideas of the key point, 0.5 if one is missing. Testing: three specific cases (1); a known-problems part (1, or 0.5 if it says everything works but less than 75% of the test marks were earned). |
| M6 | Readable: indentation that follows the code's structure (−1); more than three lines over 120 characters (−0.5, or −1 for more than ten). Commented: every member in each file's header comment (1, or 0.5 if at least half the files); at least six comment lines of the group's own (1, or 0.5 for two to five). Tidy: 0 if the code prints; otherwise −0.5 for commented-out code and −0.5 for unused variables. |
| Rules 2 and 3 | A field of a `java.util` collection type makes the part 0, as in [Deductions](#deductions). Any other use of `java.util` beyond `List`, `ArrayList` and `NoSuchElementException` (for example `Arrays.copyOf`) costs 1 design mark in that part. |
| Code that does not compile | The small fixes from [If the submission does not compile](#if-the-submission-does-not-compile) are made automatically, −1 each (at most −3): a missing `;` or `}`, an extra `}`, a misspelled name, a `package` line, a copy of a given class. A method that still has an error becomes a stub that throws, so only its tests fail. A public method whose header was changed is put back with the given header and a stub; the note suggests fixing the header by hand instead (−1). A file that still does not compile, or is missing, is replaced by the starter file. |
| Judgment calls | Half marks for an error case that throws a different exception on purpose (a `throw new` on the line the failure names). A test that times out or stops the JVM is reported with the line it was running, or the line that called `System.exit`. |

**Changing a mark.** Mark the group again with `--set`, once per item: `M1` to `M6` set that mark (`--set M5=7.5`); `fixes=N` sets the number of compile fixes (−1 each); `rules=off` removes the Rule 2 and 3 penalties. To fix a changed header by hand, correct the group's file, zip the folder and mark it with `--set fixes=1`. The feedback shows a mark set this way as "marked by hand".

**Check by hand** what the notes point to, typically: a design question scored 0.5, or 0 for a long answer; a Rule 2 or 3 penalty; methods that were stubbed or files replaced by the starter; a report sent as PDF or Word (A2Marker reads only `.md` and `.txt`, so M5 is 0 until you set it); AI use described in the outside-help section; and Canvas's LATE flag (course policy).

**Limits.** The README and code-quality checks look for key words and patterns, not meaning, so an unusual but correct answer can lose half a mark; the notes say which ones to read. The timing checks assume the computer is not busy: A2Marker first runs its own solution and leaves out any check that the solution fails on your computer (it says so). The group's code runs with your permissions, in a separate JVM with a 256 MB heap and a temporary folder; mark in a virtual machine or container if that worries you.

## Marking one submission

1. **Set up.** In an empty folder, put `MarkerTests.java` and the five given files from `solution/` (`AVLNode.java`, `HashNode.java`, `Student.java`, `Course.java`, `CourseRegApp.java`), and the group's `AVLTree.java`, `MinHeap.java`, `HashTable.java`, `WaitlistEntry.java` and `Registrar.java`.

2. **Run the tests.**

   ```bash
   javac *.java
   java MarkerTests
   ```

   A correct submission takes about two seconds. Each test has a time limit: 3 seconds, or 6 for the efficiency tests A14, H9 and T10. A test still running at its limit scores 0 and adds up to that limit to the run; the remaining tests continue in a fresh JVM with a 256 MB heap, so you do not need to do anything. Copy the subtotals onto the score sheet.

3. **Run the demo (optional, one minute).** Copy `solution/data` into the folder and run `java CourseRegApp data/demo.txt | diff - data/demo_expected.txt`. No marks depend on it, but the differing lines make good feedback. (If it hangs, stop it with Ctrl+C: the tests will already have shown which method loops.)

4. **Part 4 re-run, only if needed.** If at least one test in Parts 1 to 3 failed **and** at least one Part 4 test failed, copy the reference `AVLTree.java`, `MinHeap.java` and `HashTable.java` over the group's, then compile and run `java MarkerTests part4`. Use the **higher** of the two Part 4 subtotals. This stops a bug in Parts 1 to 3 from also costing Part 4 marks. (Skip the re-run if the group's `Registrar.java` does not compile against the reference classes.)

5. **Mark M1 to M6 by hand** using the rubric below. Confirm each rule-check warning by reading the line it points to.

6. **Apply any deductions** and fill in the score sheet. Paste the FAIL lines into the group's feedback.

**Output for the reference solution:** every test passes, `AUTOMATED TOTAL: 75 / 75`, and `Rule checks` reports `none`.

### If the submission does not compile

- Make the **smallest fix** that lets it compile, for example a missing brace or semicolon, a misspelled method name, a changed signature or a stray `package` line. Deduct **1 mark per fix, at most 3**.
- If a method cannot be fixed in a minute or two, replace its body with `throw new UnsupportedOperationException();`. There is no extra deduction; that method's tests simply fail.
- List every fix in the feedback.

## Rubric

### Part 1: `AVLTree` (30 marks)

| ID | Marks | What it checks |
|:--|:--:|:--|
| A1 | 1 | A new tree: `size()` 0, `isEmpty()` true, `height()` −1, `get` returns `null`, `containsKey` false |
| A2 | 3 | `put`, `get` and `containsKey` for 10 Integer keys and 7 String keys inserted in an order that needs no rotation, including missing keys and String lookups with equal but different objects; `size()` and `isEmpty()` after every `put` |
| A3 | 2 | `put` on an existing key replaces the value, keeps the size and leaves the tree's shape unchanged |
| A4 | 3 | Single rotations: after 6 insertion sequences (rotations at the root and lower down), the exact shape and every stored height |
| A5 | 3 | Double rotations: the same, for 6 Left-Right and Right-Left sequences |
| A6 | 3 | 1 to 1,000 in increasing and in decreasing order: height exactly 9, a valid AVL tree; 1 to 1,023: height 9 |
| A7 | 2 | 2,000 random puts with repeats: `size`, `get` and `containsKey` match a `TreeMap`; BST order, balance and every stored height are correct; `height()` matches |
| A8 | 1 | `minKey` and `maxKey`: one key, 300 random keys, String keys |
| A9 | 2 | `valuesInOrder`: empty tree, one key, 500 random puts |
| A10 | 1 | `keysPreOrder` matches the nodes actually in the tree (empty, one key, 300 random keys), whatever the tree's shape |
| A11 | 2 | `valuesInRange`: 11 fixed cases (inclusive bounds, bounds not in the tree, empty results, `low > high`, the whole tree) and 200 random ranges, compared with a `TreeMap` |
| A12 | 1 | `valuesInRange` skips subtrees outside the range: on 1,023 keys, each of 5 small ranges makes at most 400 calls to `compareTo` (walking the whole tree takes 2,046) |
| A13 | 1 | `minKey` and `maxKey` on an empty tree throw `NoSuchElementException`; `put(null, v)` throws `IllegalArgumentException` and changes nothing |
| A14 | 1 | Efficiency: 100,000 random puts, 300,000 lookups and 200,000 calls of `size()` and `height()` within 6 seconds |
| M1 | 4 | **By hand:** a linked AVL tree with the heights kept in the nodes (below) |

A4 to A7 read the real nodes through the `root` field, so they do not depend on the group's traversal methods.

**M1 (4 marks).** Start from 4.

- −2 if the heights are not kept in the nodes: for example, a height helper that walks the subtree instead of reading `node.height` (A14 usually times out as well).
- −1 if `size()` or `height()` walks the tree instead of using `size` or the root's height.
- −1 if `get` or `containsKey` searches more than one path from the root, for example by walking the whole tree or calling `valuesInOrder`.
- M1 is 0 if the tree is not a linked structure of `AVLNode`s starting at `root` (for example, a sorted array).
- Do **not** deduct here for wrong rotations or a missing `rebalance`: A4 to A7 already cover them.

### Part 2: `MinHeap` (15 marks)

| ID | Marks | What it checks |
|:--|:--:|:--|
| H1 | 1 | A new heap is empty; `size()` and `isEmpty()` follow adds and removes, including a heap that was emptied and used again |
| H2 | 2 | `removeMin` returns 8 Integers (with duplicates and negatives) in increasing order |
| H3 | 1 | `peek` returns the smallest item without removing it |
| H4 | 2 | 8 Strings come out in order, and the array satisfies the heap property after every `add` and `removeMin` (checked through the `heap` field) |
| H5 | 2 | 5,000 random adds, peeks and removeMins match `java.util.PriorityQueue` |
| H6 | 1 | 10,000 adds (the array must grow), then every item comes out in order |
| H7 | 1 | `peek` and `removeMin` on a new heap and on an emptied heap throw `NoSuchElementException`; `add(null)` throws `IllegalArgumentException` and changes nothing |
| H8 | 2 | `toSortedList` returns every item in order, twice in a row, and the heap still holds the same items afterwards |
| H9 | 1 | Efficiency: 200,000 adds and 200,000 removeMins within 6 seconds |
| M2 | 2 | **By hand:** a binary heap in the array (below) |

H2, H4 and H8 use at most 8 items, so a heap that never grows fails only H5, H6 and H9.

**M2 (2 marks).** Start from 2.

- −1 if `add` or `removeMin` is not O(log n): for example, the array is kept sorted, or `removeMin` searches for the smallest item.
- −1 if `toSortedList` sorts in some other way (for example, a bubble sort over a copy of the array) instead of using a second `MinHeap`.
- M2 is 0 if the items are not kept in `heap` as a binary heap.
- Do **not** deduct here for an array that grows by one slot at a time: H9 already catches it.

### Part 3: `HashTable` (15 marks)

| ID | Marks | What it checks |
|:--|:--:|:--|
| T1 | 1 | A new table: `size()` 0, `isEmpty()` true, `capacity()` 16, `get` returns `null`, `containsKey` false |
| T2 | 2 | `put`, `get` and `containsKey` with 10 String keys, looked up with equal but different String objects (this catches `==`); missing keys; `size()` and `isEmpty()` after every `put` |
| T3 | 1 | `put` on an existing key replaces the value and keeps the size; `put(null, v)` throws `IllegalArgumentException` |
| T4 | 2 | `remove` returns the value and deletes the key; missing keys return `null`; removing each of 5 keys that share one chain (first, middle and last node) |
| T5 | 1 | 40 keys with the same hash code; every node is in the bucket that the group's `indexFor` gives (read through the `buckets` field), and the `size` field equals the number of nodes |
| T6 | 1 | Keys with negative hash codes: −1, −17, −100000, `Integer.MIN_VALUE`, `Integer.MIN_VALUE + 1`, −16 and the String `"polygenelubricants"` (whose hash code is `Integer.MIN_VALUE`) |
| T7 | 2 | `capacity()` is 16 for 1 to 12 keys, 32 for 13 to 24, 64 for 25 to 48 and 128 at 49; replacing values never resizes; after each resize every key is found and in the right bucket |
| T8 | 1 | `values()` returns every value exactly once, including the values in a chain of 50 keys, after replaced values and removes |
| T9 | 1 | 20,000 random puts, gets, containsKeys and removes match `java.util.HashMap` |
| T10 | 1 | Efficiency: 200,000 puts and 400,000 lookups within 6 seconds |
| M3 | 2 | **By hand:** separate chaining, one chain per operation (below) |

Only T6 uses negative hash codes, so a negative-index bug costs T6 and nothing else in Part 3. Part 4 uses student numbers as keys, and some of their hash codes are negative, so such a bug also fails Part 4 tests until the re-run.

**M3 (2 marks).** Start from 2.

- −1 if `get`, `containsKey`, `put` or `remove` looks at more than the one chain its key hashes to (T10 usually times out as well).
- −1 if `size()` or `isEmpty()` counts the nodes instead of using `size`.
- M3 is 0 if the table does not use separate chaining with `HashNode`s in `buckets` (for example, linear probing).

### Part 4: `WaitlistEntry` and `Registrar` (25 marks)

| ID | Marks | What it checks |
|:--|:--:|:--|
| W1 | 2 | `compareTo` gives the right sign for 9 pairs (more credits first; equal credits, smaller request number first; an entry with itself, 0), and sorting 5 entries with it gives the right order |
| R1 | 2 | A new `Registrar` is empty; after `addStudent` and `addCourse`, `findStudent` and `findCourse` return objects with the right fields; the counts; unknown ids and codes give `null` |
| R2 | 2 | A duplicate id, −1 credits, a duplicate code, 0 seats and −3 seats all throw `IllegalArgumentException` and change nothing; 0 credits and 1 seat are accepted |
| R3 | 3 | `enroll` returns `true` for the 3 seats and `false` after that; the roster holds exactly the enrolled students; waitlisted students are in the waitlist heap and the `waitlisted` table, not in `enrolled`; a student can enroll in a second course |
| R4 | 2 | An unknown student or course throws `IllegalArgumentException`; already enrolled (in a full course and in a course with free seats) or already waitlisted throws `IllegalStateException`; nothing changes |
| R5 | 3 | `drop` with nobody waiting returns `null` and frees the seat; with D (40 credits), E (90) and F (40) waiting, three drops give the seat to E, then D (earlier request than F), then F; a promoted student leaves the `waitlisted` table; then `null` again |
| R6 | 2 | `drop` of an unknown student or course throws `IllegalArgumentException`; of a student who is only waitlisted, is enrolled in another course, or never enrolled throws `IllegalStateException`; nothing changes |
| R7 | 2 | `waitlist` for 6 students (30, 90, 30, 60, 90 and 0 credits) is in priority order and the same when called twice; the heap keeps its size; after a drop the order carries on; `roster` and `waitlist` of an unknown course throw `IllegalArgumentException` |
| R8 | 2 | `listCourses()` gives 8 courses added out of order (including `CMPT 105W`) in code order; `listCourses(from, to)` with bounds that are and are not courses, an empty range, from after to, a single course, and `"CMPT "` to `"CMPT ~"`; an empty catalog |
| R9 | 3 | A scenario of 30 courses (1 to 4 seats), 150 students (credits 0 to 150 in steps of 3, so many ties) and 3,000 random enrolls and drops (2% with an unknown id or code), compared step by step with a simple reference model: return values and exception types, and every 100 steps every roster, waitlist order and `waitlisted` table size |
| M4 | 2 | **By hand:** the right data structure for each job (below) |

**M4 (2 marks).** Start from 2. Deduct 1 for each place where a loop searches for one item instead of using the right data structure, at most −2. Examples: `findCourse` looping over `listCourses()`; checking "already enrolled" by scanning `roster()`; `listCourses(from, to)` filtering every course instead of calling `valuesInRange`; picking the next student from `toSortedList()` instead of calling `removeMin()`. The rule check flags every loop in `Registrar.java`; the reference solution has none.

**Part 4 rule (Rule 3).** A `Registrar` or `WaitlistEntry` that keeps its data in `java.util` collections scores 0 for Part 4 (tests and M4).

### Part 5: Group report, M5 (10 marks)

| Marks | Criterion |
|:--:|:--|
| 2 | **Contributions:** a row for every member saying what they wrote and what they tested, and the initials of every member. Give 1 if the rows are vague (for example, "helped with everything"). |
| 3 | **Running times:** 3 if all 10 rows are correct (allow one slip), 2 if two or three are wrong, 1 if four to six are wrong, 0 if more are wrong or the table is missing. |
| 3 | **Design questions:** 1 for each answer that makes the key point below. |
| 2 | **Testing:** 1 for at least three specific cases beyond `SampleTests` and the demo; 1 for a known-problems section that agrees with the test results. A bug the group reports honestly is not penalized again here. |

**Running times:**

| Operation | Answer |
|:--|:--|
| `AVLTree.put`, `get`, `containsKey` | O(log n) |
| `AVLTree.valuesInOrder` | O(n) |
| `AVLTree.valuesInRange`, returning m values | O(log n + m) |
| `MinHeap.add`, `removeMin` | O(log n). Also accept "amortized" for `add`, or O(n) for an `add` that grows the array if explained. |
| `MinHeap.peek` | O(1) |
| `MinHeap.toSortedList` | O(n log n) |
| `HashTable.put`, `get`, `remove`, on average | O(1). Also accept "amortized" for `put`. |
| `HashTable.get`, worst case | O(n) |
| `Registrar.enroll`, on average | O(log c + log w): O(1) for the student, O(log c) for the course, O(1) for the two table checks, O(log w) to join the waitlist |
| `Registrar.drop`, on average | O(log c + log w): the same lookups, O(1) to leave `enrolled`, O(log w) for `removeMin` |

For `enroll` and `drop`, also accept O(log c) with the waitlist part named separately, but not O(c) or O(w).

**Design questions, key points:**

1. **Hash table for students, AVL tree for courses.** Students are only ever looked up by exact id, which a hash table does in O(1) on average. Courses must also be listed in code order (an in-order traversal) and by range (`courses CMPT 200 CMPT 299`) or subject (`courses MATH`), which the tree does in O(n) and O(log n + m). A hash table keeps no order, so these would mean looking at every course and sorting.
2. **Height.** A plain BST built from the sorted file is a chain of height 25 (n − 1); the AVL tree has height 4 (`stats`). `enroll` (like `drop`, `roster`, `course` and `waitlist`) looks up the course in the catalog, which takes one step per level: 26 against 5 here, and thousands against about a dozen for a catalog of thousands of courses.
3. **Heap and table.** The heap gives the student with the highest priority in O(1) (`peek`) and removes them in O(log w), but finding out whether a particular student is waiting would mean scanning all w entries. The table answers "is this student waiting?" in O(1) on average (needed by `enroll`), but it has no order, so it cannot give the next student quickly.

### Code quality, M6 (5 marks)

| Marks | Criterion |
|:--:|:--|
| 2 | **Readable:** meaningful names and consistent indentation, in one style across the group's files. Give 1 if one of these is weak, 0 if the code is hard to follow. |
| 2 | **Commented:** all members' names and student numbers at the top of each file (1); short comments where the code is not obvious, such as the rotations, the sifts and `resize` (1). A comment on every line is not required. |
| 1 | **Tidy:** no leftover debugging output (the rule check flags `System.out`), commented-out code or unused variables. |

## Deductions

| Situation | Effect |
|:--|:--|
| Each fix the marker makes so that the code compiles | −1 (at most −3) |
| A Part 1, 2 or 3 class built on a `java.util` collection (Rule 2) | That Part scores 0: tests and M1, M2 or M3 |
| A `Registrar` or `WaitlistEntry` built on a `java.util` collection (Rule 3) | Part 4 scores 0: tests and M4 |
| Late submission | Course policy |
| Very unequal contributions | Course policy; the instructor decides, not the marker |

## Judgment calls

- **Wrong exception type.** If the code checks for the error on purpose but throws a different exception (for example `throw new RuntimeException("empty")`), give half of that test's marks. An accidental exception, such as a `NullPointerException` or an `ArrayIndexOutOfBoundsException`, earns nothing. The failure line names the exception and the line of code, so this takes seconds to check.
- **One bug, several failures.** A single bug can fail several tests; for example, a `put` that forgets `size++` fails A2, A3, A6, A7, A13 and A14. Keep the automated scores as they are. The Part 4 re-run is the only exception.
- **TIMEOUT, StackOverflowError, OutOfMemoryError or CRASH.** TIMEOUT means an endless loop or code far too slow (usually O(n) where O(1) or O(log n) was required); StackOverflowError usually means endless recursion; CRASH means the code stopped the JVM, for example with `System.exit`. The test scores 0; mention the cause in the feedback.
- **A different AVL shape.** Standard AVL insertion gives exactly one shape for each insertion order, and A4 to A6 accept only that shape. Code that rotates in other situations (for example, at a balance factor of ±1) can still pass A7. Keep the scores; the handout gives the exact algorithm.
- **`Math.abs` in `indexFor`.** `Math.abs(key.hashCode()) % buckets.length` passes every test here, because the number of buckets is always a power of two: `Math.abs(Integer.MIN_VALUE)` is still negative, but it is divisible by every power of two, so the index is 0. Do not deduct.
- **Rule-check warnings are hints, not penalties.** Comments and String literals are skipped, but always read the line before deducting.
- **A group of two.** If the instructor allowed a smaller group, mark it the same way.

## Common mistakes

Each row was checked by seeding the bug into the reference solution and running `MarkerTests`. Tests in brackets are Part 4 tests that fail on the first run only; the Part 4 re-run removes those failures.

| Mistake | Fails |
|:--|:--|
| **`AVLTree`** | |
| `put` forgets `size++` for a new node | A2, A3, A6, A7, A13, A14 (R1, R2) |
| `put` adds 1 to `size` when it only replaces a value | A3, A7 |
| `put` never calls `rebalance` (a plain BST) | A4, A5, A6, A7 |
| The rotations do not update heights, or update the new root before the old one | A4, A5, A6, A7 |
| Only single rotations: the Left-Right and Right-Left cases are missing | A5, A7 |
| The test for a double rotation is reversed | A4 to A14 (`NullPointerException`) (R8, R9) |
| The result of the recursive `put` is not stored in `node.left` / `node.right` | A2 to A9, A11, A12, A14 (R1, R3, R4, R6, R8, R9) |
| `rebalance` also rotates at a balance factor of 1 or −1 | A4, A5, A6 |
| `put` recurses on the same node (endless recursion) | A2 to A12, A14 (`StackOverflowError`) (R8, R9) |
| `height()` reads `root.height`, so it crashes on an empty tree | A1 |
| `get` compares keys with `==` instead of `compareTo` | A2, A7, A14 (R1) |
| `inOrder` adds the node before its left subtree | A9 (R8) |
| `preOrder` visits the left subtree before the node | A10 |
| `range` walks the whole tree (correct values, no pruning) | A12 |
| `range` leaves out keys equal to `low` or `high` | A11, A12 (R8) |
| `range` prunes the wrong side | A11, A12 (R8) |
| `minKey` / `maxKey` have no empty check | A13 |
| A height helper that walks the subtree instead of reading `node.height` | A14 (TIMEOUT); M1 −2 |
| `size()` counts the nodes | A14 (TIMEOUT); M1 −1 |
| **`MinHeap`** | |
| `siftDown` compares only with the left child | H2, H4, H5, H6, H8, H9 (R9) |
| `siftDown` swaps with the larger child | H2, H4, H5, H6, H8, H9 (R7, R9) |
| `siftDown` swaps once and stops (forgets `index = child`) | H2, H4, H5, H6, H8, H9 (R9) |
| `siftUp` uses `index / 2` as the parent (the formula for a heap that starts at index 1) | H5, H6, H9 (R9) |
| `removeMin` forgets `size--` | H1 to H9 (R5, R7, R9) |
| `add` never grows the array, or `grow` does not copy the items | H5, H6, H9 (R9) |
| `grow` adds one slot instead of doubling | H9 (TIMEOUT) |
| `peek` or `removeMin` has no empty check | H7 |
| `add(null)` is accepted | H7 |
| `toSortedList` removes the items from the heap itself | H8 (R7, R9) |
| `grow` uses `java.util.Arrays.copyOf` | No test; Rule 2 (flagged) |
| **`HashTable`** | |
| `indexFor` does not clear the sign bit, so a negative hash code gives a negative index | T6 (R1, R4) |
| `put` always adds a new node, even for a key that is already there | T3, T7, T8, T9, T10 |
| `put` forgets `size++` (so the table never resizes) | T2 to T7, T9, T10 (TIMEOUT) (R1 to R7, R9) |
| Resizes when `size >= 0.75 * capacity` (one key too early) | T7 |
| Never resizes | T7, T10 (TIMEOUT) |
| `resize` puts each node at its old index | T5, T7, T8, T9, T10 (R9) |
| `resize` moves to `node.next` after relinking the node, losing the rest of the chain | T5, T8, T9, T10 (R9) |
| `remove` does not handle the first node of a chain (`NullPointerException`) | T4, T6, T8, T9 (R5, R7, R9) |
| `remove` forgets `size--` | T4, T6, T9 (R5, R9) |
| `remove` never moves along the chain (endless loop) | T4, T8, T9 (TIMEOUT) (R9) |
| Keys compared with `==` instead of `equals` | T2, T3, T4, T5, T7, T9, T10 (R1, R3, R4, R7) |
| `values()` returns only the first node of each chain | T8 (R9) |
| `get` searches every bucket | T10 (TIMEOUT); M3 −1 |
| **`WaitlistEntry` and `Registrar`** | |
| `compareTo` puts fewer credits first, or the later request first | W1, R5, R7, R9 |
| `compareTo` has no tie-break (returns 0 for equal credits) | W1, R5, R9 |
| The request number never goes up | R5, R9 |
| `enroll` does not check for an unknown student | R4, R9 |
| `enroll` does not check whether the student is already waitlisted | R4, R9 |
| `enroll` gives out a free seat before checking whether the student is already enrolled | R4, R9 |
| `enroll` does not add the waitlisted student to the `waitlisted` table | R3, R4, R5, R6, R9 |
| `drop` never moves anyone off the waitlist | R5, R7, R9 |
| `drop` uses `peek()` instead of `removeMin()` | R5, R7, R9 |
| `drop` leaves the promoted student in the `waitlisted` table | R5, R9 |
| `drop` does not check that the student is enrolled | R6, R9 |
| `drop` calls `System.exit` | R5, R9 (CRASH) |
| `addStudent` accepts a duplicate id; `addCourse` accepts 0 seats | R2 |
| `waitlist()` empties the waitlist while listing it | R7, R9 |
| `roster` of an unknown course throws `NullPointerException` | R7 |
| `findCourse` or `listCourses(from, to)` loops over `valuesInOrder()` | No test; M4 −1 each (flagged) |
| Leftover `System.out.println` in `enroll` | No test; M6 tidy (flagged) |

## What a correct solution looks like

The full code is in `solution/`. These are the lines to look for:

```java
// AVLTree: recursive insert, then rebalance every node on the way back up
private AVLNode<K, V> put(AVLNode<K, V> node, K key, V value) {
    if (node == null) {
        size++;
        return new AVLNode<>(key, value);
    }
    int cmp = key.compareTo(node.key);
    if (cmp < 0) {
        node.left = put(node.left, key, value);
    } else if (cmp > 0) {
        node.right = put(node.right, key, value);
    } else {
        node.value = value;
        return node;
    }
    return rebalance(node);
}

private AVLNode<K, V> rotateRight(AVLNode<K, V> node) {
    AVLNode<K, V> child = node.left;
    node.left = child.right;
    child.right = node;
    updateHeight(node);          // the old root is now lower down: update it first
    updateHeight(child);
    return child;
}

// AVLTree.range: recurse left only if low < node.key, right only if node.key < high
// MinHeap.removeMin: check, save heap[0], move heap[size-1] to the root, clear it, size--, siftDown(0)
// MinHeap.siftDown: while the node has a child, swap with the smaller child if that child is smaller
// HashTable.indexFor: (key.hashCode() & 0x7fffffff) % buckets.length

// HashTable.put: replace in the chain, or add a node; resize only after adding a new key
public void put(K key, V value) {
    if (key == null) throw new IllegalArgumentException("key must not be null");
    int index = indexFor(key);
    for (HashNode<K, V> node = buckets[index]; node != null; node = node.next) {
        if (node.key.equals(key)) {
            node.value = value;
            return;
        }
    }
    buckets[index] = new HashNode<>(key, value, buckets[index]);
    size++;
    if (size > MAX_LOAD_FACTOR * buckets.length) resize();
}

// WaitlistEntry.compareTo: more credits first, then the smaller request number
// Registrar.enroll: look up both (IAE), check enrolled and waitlisted (ISE), then seat or waitlist
// Registrar.drop: look up both (IAE), remove from enrolled (ISE if absent), then promote with removeMin
```

**Also accept:**

- iterative or recursive `get`, `put`, traversals and sifts;
- `containsKey` written as `get(key) != null` (values are never `null`);
- `rebalance` written with `== 2` and `== -2`, and `>= 0` or `<= 0` tests on the child, as long as it produces the standard shapes;
- new chain nodes added at the front or at the back of the chain;
- a `resize` that re-inserts every key and value (resetting `size` first) instead of relinking the nodes;
- `Math.floorMod(key.hashCode(), buckets.length)` or `Math.abs(key.hashCode()) % buckets.length` in `indexFor`;
- `compareTo` written with subtraction (credits and request numbers are small, so it cannot overflow);
- a request counter that goes up on every `enroll` call, not only for waitlisted students (the order is still right);
- `requireStudent` and `requireCourse` helpers, or the same checks written inline;
- any exception message, or none.

## Score sheet

**Group members:** ______________________________________ · **Marker:** ______________

| Item | Out of | Score |
|:--|:--:|:--:|
| Part 1 tests (A1–A14) | 26 | |
| M1: linked AVL tree, heights in the nodes | 4 | |
| Part 2 tests (H1–H9) | 13 | |
| M2: binary heap in the array | 2 | |
| Part 3 tests (T1–T10) | 13 | |
| M3: separate chaining, one chain per operation | 2 | |
| Part 4 tests (W1, R1–R9) · re-run used? ☐ yes | 23 | |
| M4: the right data structure for each job | 2 | |
| M5: group report | 10 | |
| M6: code quality | 5 | |
| Deductions (compile fixes, Rules 2 and 3, late) | | − |
| **Total** | **100** | |

**Feedback:** the FAIL lines from `MarkerTests`, one sentence on each hand-marked item that lost marks, and any compile fixes you made.

## Marking many submissions (optional)

[A2Marker](#automatic-marking-with-a2marker) marks a whole folder of submissions, or Canvas's download, including the hand marks. To run only the tests for every group, if each group's files are in their own folder under `submissions/`, this loop (also in `solution/mark_all.sh`) runs the tests for every group and saves each report as `marker_output.txt` in the group's folder:

```bash
# Run from the folder that contains solution/ and submissions/
for dir in submissions/*/; do
  rm -rf work && mkdir work
  cp solution/AVLNode.java solution/HashNode.java solution/Student.java solution/Course.java \
     solution/CourseRegApp.java solution/MarkerTests.java work/
  cp "$dir"AVLTree.java "$dir"MinHeap.java "$dir"HashTable.java "$dir"WaitlistEntry.java "$dir"Registrar.java work/
  (cd work && javac *.java && java MarkerTests) > "${dir}marker_output.txt" 2>&1
  echo "$dir $(grep 'AUTOMATED TOTAL' "${dir}marker_output.txt" || echo 'did not compile')"
done
```

Then do steps 3 to 6 for each group, using their `marker_output.txt`.
