# DormTrack

**A University Dormitory Management System**
CSC 104 – Object-Oriented Programming (Java) · Final Project

DormTrack is a console-based Java application that helps dormitory administrators manage student records, rooms, room assignments, and payments in one place. It enforces the dormitory's rules automatically (no double assignments, no overcapacity, no overpayment) and saves all records to local text files.

---

## Table of Contents

1. [Features](#features)
2. [Requirements](#requirements)
3. [Project Structure](#project-structure)
4. [Getting Started](#getting-started)
5. [Using DormTrack](#using-dormtrack)
6. [Business Rules](#business-rules)
7. [Data Files](#data-files)
8. [Sample Data](#sample-data)
9. [Testing](#testing)
10. [Troubleshooting](#troubleshooting)
11. [Limitations](#limitations)
12. [Team](#team)
13. [Contributing (Group Workflow)](#contributing-group-workflow)

---

## Features

- **Administrator login** (maximum of three attempts) and a menu-driven console interface
- **Student Management** – register, view, update, and delete students with student ID validation
- **Room Management** – add, view, update, and delete rooms; set maintenance status; automatic status (Available, Full, Under Maintenance)
- **Room Assignment** – assign, check in, transfer, and check out students, with full assignment history
- **Payment Management** – record payments, compute amount due / total paid / remaining balance, and show status (Paid, Partial, Unpaid)
- **Search and Sort** – search students, rooms, and payments; sort using `Comparable`, `Comparator`, and `Collections.sort()`
- **Reports** – occupancy report, room availability, current residents, payment summary, unpaid balances, and student account statements
- **File persistence** – saves to and loads from four text files; missing files are created and damaged lines are skipped with a warning
- **Input validation and custom exceptions** – bad input never crashes the program

---

## Requirements

- **JDK 17 or later** (all group members should use the same version)
- A terminal or command prompt
- No external libraries or database needed

Check your versions with:

```bash
javac -version
java -version
```

Both commands should report the same major version. If they differ, see [Troubleshooting](#troubleshooting).

---

## Project Structure

```
DormTrack/
├── src/                     Java source files (default package)
│   ├── Main.java            Program entry point
│   ├── MainMenu.java        Login and main menu
│   ├── Person.java          Abstract base class
│   ├── Student.java
│   ├── Admin.java
│   ├── Room.java
│   ├── RoomAssignment.java
│   ├── Payment.java
│   ├── StudentManager.java
│   ├── RoomManager.java
│   ├── AssignmentManager.java
│   ├── PaymentManager.java
│   ├── StudentMenu.java
│   ├── RoomMenu.java
│   ├── AssignmentMenu.java
│   ├── PaymentMenu.java
│   ├── ReportGenerator.java
│   ├── InputHelper.java     Safe console input
│   ├── DormitoryManager.java  Coordinator (facade)
│   ├── FileManager.java     Reads and writes data files
│   ├── Storable.java        File persistence interface
│   ├── DormTrackException.java   Base exception
│   ├── DataFileException.java
│   ├── StudentException.java
│   ├── RoomException.java
│   ├── AssignmentException.java
│   └── PaymentException.java
├── tests/                   Module test drivers
│   ├── TestStudentModule.java
│   ├── TestRoomModule.java
│   ├── TestAssignmentModule.java
│   ├── TestPaymentModule.java
│   └── TestFilePersistence.java
├── data/                    Local data storage (sample data included)
│   ├── students.txt
│   ├── rooms.txt
│   ├── assignments.txt
│   └── payments.txt
├── docs/                    Proposal, diagrams, test cases, report, slides
└── README.md
```

The `out/` folder is created when you compile. It holds the compiled `.class` files and is not part of the submitted source.

### Architecture

The code is arranged in layers; each layer talks only to the layer directly below it.

| Layer | Classes |
|---|---|
| Application controller | `Main`, `MainMenu` |
| Module menus | `StudentMenu`, `RoomMenu`, `AssignmentMenu`, `PaymentMenu`, `ReportGenerator` |
| Coordinator (facade) | `DormitoryManager` |
| Module managers (business rules) | `StudentManager`, `RoomManager`, `AssignmentManager`, `PaymentManager` |
| Entities | `Person` → `Student`, `Admin`; `Room`; `RoomAssignment`; `Payment` |
| Persistence | `FileManager` → `data/*.txt` |

Rules that involve more than one module (deleting a student or a room that has assignment records) are enforced in `DormitoryManager`, so the managers never depend on each other in a circle.

---

## Getting Started

### 1. Clone the repository

```bash
git clone <repository-url>
cd DormTrack
```

### 2. Compile

Run from the **project root** so the relative `data/` folder is found:

```bash
javac -d out src/*.java tests/*.java
```

If the compiler and the runtime are different Java versions on your computer, compile for Java 17 instead:

```bash
javac --release 17 -d out src/*.java tests/*.java
```

If the wildcard does not work in your Windows terminal, list the files first:

```bash
dir /s /b src\*.java tests\*.java > sources.txt
javac -d out @sources.txt
```

### 3. Run

```bash
java -cp out Main
```

On startup, DormTrack checks the `data/` folder, creates any missing files, loads all records, and shows a load summary (including any skipped lines). You are then asked to log in.

> **Always start the program from the project root.** If you start it from inside `src/`, it looks for `src/data/`, finds nothing, and starts with empty records.

> **IDE note:** if you use IntelliJ, Eclipse, NetBeans or VS Code, set the **working directory to the project root** so `data/` is located correctly.

### Login

The default administrator account is defined inside the program (see `DormitoryManager`) for this academic prototype. It is not stored in a file.

```
Username: admin
Password: admin123
```

After three failed attempts, the program exits.

### Expected start-up result with the sample data

```
Loaded 100 room(s), 130 student(s), 139 assignment(s), 166 payment(s).
```

with no damaged-line warnings.

---

## Using DormTrack

### Main Menu

```
==================================================
                    DORMTRACK
        University Dormitory Management System
==================================================
[1] Student Management
[2] Room Management
[3] Room Assignment
[4] Payment Management
[5] Search and Sort Records
[6] Reports and Monitoring
[7] Save Data
[8] Exit
==================================================
Select an option: _
```

### Submenus

| Menu | Operations |
|---|---|
| Student Management | Register, view all, view one, update, delete, search by ID or name, sort by ID or name |
| Room Management | Add, view, update, delete, set maintenance, view available rooms, sort |
| Room Assignment | Assign, check in, check out, transfer, view assignments, save assignments |
| Payment Management | Record payment, view balance and status, view payment history, list unpaid balances, sort payments |
| Search and Sort Records | Choose record type (students, rooms, payments), then search or sort |
| Reports and Monitoring | Occupancy report, availability list, resident list, payment summary, unpaid balances |

### Typical Workflow

1. Log in as the administrator.
2. Add rooms (**Room Management**) and register students (**Student Management**).
3. Assign a student to an available room (**Room Assignment**). The assignment starts as *Assigned*.
4. Check the student in on arrival; transfer or check out later as needed.
5. Record payments (**Payment Management**). The system shows the amount due, total paid, remaining balance, and status.
6. Search, sort, or open **Reports and Monitoring** for summaries.
7. Choose **Save Data** at any time. Choosing **Exit** also saves automatically.

> **Exit and Save Data rewrite the four data files** from the records currently in memory. If a data problem occurred while loading, saving can overwrite the original files. Keep a backup of `data/` before testing (see [Testing](#testing)).

### Input Formats

| Field | Format | Example |
|---|---|---|
| Student ID | `YYYY-NNNNN` (unique) | `2026-00123` |
| Room number | Unique text | `A-101` |
| Dates | `yyyy-MM-dd` | `2026-11-27` |
| Text fields | Must not be empty and must not contain `\|` | — |

### Statuses

- **Room status** (calculated, not stored): Available, Full, Under Maintenance
- **Assignment status:** Assigned → Checked In → Checked Out, or Transferred. *Assigned* and *Checked In* count as **active** and occupy a room slot.
- **Payment status:** Paid, Partial, Unpaid. The amount due equals the semester fee of the student's most recent room.

---

## Business Rules

| No. | Rule |
|---|---|
| R1 | A student ID must be valid and unique. A room number must be unique. |
| R2 | A student can have only one active assignment at a time. |
| R3 | A room cannot hold more students than its capacity, and a room under maintenance cannot receive new students. |
| R4 | Room capacity cannot be set lower than the current number of occupants. |
| R5 | A student or room that has any assignment record cannot be deleted. |
| R6 | A payment must be greater than zero and cannot exceed the remaining balance. |
| R7 | Transfers and check-outs keep the old record. Records are never silently erased. |
| R8 | Invalid input or a broken rule never crashes the program; a clear message is shown and the user returns to the menu. |

---

## Data Files

All data is stored in `data/`, one record per line, with fields separated by the vertical bar `|`. Dates use `yyyy-MM-dd`; an empty field means no value (the assignment loader also accepts `-` for an empty date).

| File | Line format |
|---|---|
| `students.txt` | `studentId\|name\|contactNumber\|course\|yearLevel` |
| `rooms.txt` | `roomNumber\|roomType\|capacity\|semesterFee\|underMaintenance` |
| `assignments.txt` | `assignmentId\|studentId\|roomNumber\|assignedDate\|checkInDate\|checkOutDate\|status` |
| `payments.txt` | `paymentId\|studentId\|amount\|paymentDate\|remarks` |

Accepted values:

| Field | Values |
|---|---|
| `roomType` | `SINGLE`, `DOUBLE`, `TRIPLE`, `QUAD` |
| `underMaintenance` | `true`, `false` |
| assignment `status` | `ASSIGNED`, `CHECKED_IN`, `CHECKED_OUT`, `TRANSFERRED` |

- **Load order:** rooms → students → assignments → payments (assignments need the other two to resolve references).
- Room occupancy is **recalculated from active assignments** after loading, so it is never stored and cannot become inconsistent.
- Missing files are created automatically. Damaged lines are reported with the file name and line number, then skipped; one bad line does not stop the program.
- **Do not edit these files by hand** unless you are deliberately testing damaged-file handling.

---

## Sample Data

The `data/` folder ships with fictional sample records so the system can be demonstrated and tested without typing records in by hand. No real student information is used.

| File | Records | Notes |
|---|---|---|
| `students.txt` | 130 | IDs in the `YYYY-NNNNN` format, fictional names and contact numbers |
| `rooms.txt` | 100 | Buildings A–E, rooms `A-101` to `E-210`; types SINGLE, DOUBLE, TRIPLE, QUAD; 6 rooms under maintenance |
| `assignments.txt` | 139 | 110 active (Assigned or Checked In), 12 Checked Out, 17 Transferred; 8 students have no assignment |
| `payments.txt` | 166 | Totals never exceed a student's semester fee; mix of Paid, Partial, and Unpaid accounts |

The sample data follows the business rules: no student has more than one active assignment, no room is over capacity, and no room under maintenance has an active occupant.

**To reset the demo data,** copy your backup of the four files back into `data/`:

```bash
# PowerShell
Copy-Item data_backup\*.txt data\ -Force
```

---

## Testing

Each module has its own test driver in `tests/`. After compiling, run a driver with:

```bash
java -cp out TestStudentModule
java -cp out TestRoomModule
java -cp out TestAssignmentModule
java -cp out TestPaymentModule
java -cp out TestFilePersistence
```

> This assumes each driver has a `main` method. Adjust if your drivers are run differently.

> **Back up `data/` before running tests or the full system test.** Choosing Save Data or Exit rewrites the data files, so keep a clean copy (for example `data_backup/`) so you can restore the demo data afterwards.

### Required Test Cases

| Test | Owner | Scenario | Expected result |
|---|---|---|---|
| TC1 | Radaza | Register a valid student, then a duplicate ID and an invalid ID format | Valid student saved; duplicate and invalid IDs rejected with a clear message |
| TC2 | Almarines | Add a room (capacity 2) and fill it; reduce capacity below occupants; delete it while it has assignments | Status becomes Full; capacity change and deletion rejected |
| TC3 | Lariosa | Assign three students to a capacity-2 room; reassign an assigned student; transfer; check out | Third student and repeat assignment rejected; transfer and check-out update both rooms correctly |
| TC4 | Palomo | Fee ₱8,000: pay ₱3,000, then ₱0, a negative amount, and ₱6,000, then ₱5,000 | After ₱3,000: Partial, balance ₱5,000; invalid amounts rejected; final: Paid, balance ₱0 |
| TC5 | Termoso | Add data, save, exit, restart; then damage one line and restart | All records load unchanged; damaged line skipped with a warning, no crash |

### Full System Test Scenario

Start with the sample data (or empty data) → log in → add students and rooms → assign → check in → record payments → transfer → check out → view reports → save → exit → restart → confirm everything loaded. Also test wrong passwords, invalid input, an empty file, and a damaged file.

### Menu Checks with the Sample Data

| Menu | Example input | Expected result |
|---|---|---|
| Student Management | Delete `2026-10435` (has an assignment) | Rejected: the student has assignment records and cannot be deleted (R5) |
| Room Assignment | Assign a student to `A-103` (under maintenance) | Rejected: the room is under maintenance (R3) |
| Room Assignment | Assign `2026-10435` (already in a room) to another room | Rejected: the student already has an active assignment (R2) |
| Payment Management | Pay `0`, `-500`, `abc`, or more than the remaining balance | Rejected with a clear message; the balance does not change (R6) |
| Payment Management | List unpaid balances | Lists the students who still owe money, for example `2026-10218` |
| Search and Sort | Search students by name `santos` (any letter case) | Returns every student whose name contains "santos" |

---

## Troubleshooting

| Problem | Cause | Fix |
|---|---|---|
| The program starts with 0 records | It was started from `src/` or another folder, so it did not find `data/` | Run `java -cp out Main` from the project root |
| `UnsupportedClassVersionError ... class file version 69.0 ... only recognizes class file versions up to 65.0` | `javac` and `java` are different JDK versions | Delete `out/` and compile with `javac --release 17 -d out src/*.java tests/*.java` |
| `duplicate class: TestXxx` while compiling | The same test driver exists in both `src/` and `tests/` | Keep each test driver in `tests/` only |
| Files are not found (students, assignments, payments) | File names must be plural: `students.txt`, `assignments.txt`, `payments.txt`, `rooms.txt` | Rename the files in `data/` |
| `N damaged line(s) skipped` at start-up | A line in a data file does not match the expected format | Read the line number in the warning, fix that line, or restore the backup |
| The unpaid balances list is empty | `PaymentManager` was created without the `StudentManager` | In `DormitoryManager`, use `new PaymentManager(assignmentManager, roomManager, studentManager)` |
| A student or room with assignments can be deleted | The menu called the manager directly instead of `DormitoryManager` | Menus must call `DormitoryManager.deleteStudent()` and `deleteRoom()` |

---

## Limitations

This is an academic prototype. It does **not** include:

- A graphical/web interface, database, or network features (data is stored in local text files)
- Multiple dormitories or buildings, or concurrent administrators
- Online or electronic payment processing (payments are manual records)
- Encryption of stored data or passwords
- Penalties, discounts, or installment schedules
- More than one active room assignment per student

---

## Team

| Member | Name | Module | Main Files |
|---|---|---|---|
| Member 1 | Radaza | Student Management | `Person`, `Student`, `StudentManager`, `StudentMenu`, `StudentException`, `InputHelper` |
| Member 2 | Almarines | Room Management & Reports | `Room`, `RoomManager`, `RoomMenu`, `RoomException`, `ReportGenerator` |
| Member 3 | Lariosa | Room Assignment | `RoomAssignment`, `AssignmentManager`, `AssignmentMenu`, `AssignmentException` |
| Member 4 | Palomo | Payment Management | `Payment`, `PaymentManager`, `PaymentMenu`, `PaymentException` |
| Member 5 | Termoso | System Integration & File Management | `Main`, `MainMenu`, `Admin`, `DormitoryManager`, `FileManager`, `Storable`, `DormTrackException`, `DataFileException` |

**Course:** CSC 104 – Object-Oriented Programming (Java)
**Instructor:** _______________________
**Presentation and Defense:** December 12, 2026

---

## Contributing (Group Workflow)

### Branches

- `main` – always compiles; never push unfinished or untested code here
- `develop` – integration branch
- `member1-student`, `member2-room`, `member3-assignment`, `member4-payment`, `member5-integration` – one per member

### Guidelines

- Pull the latest `develop` before starting work each day.
- Commit small changes often with clear messages, e.g. `[M3] Add transfer logic`.
- Edit only your own files. Ask the owner before changing someone else's file.
- To change a shared class or method signature, post the change, the reason, and who is affected in the group chat first.
- Keep test drivers in `tests/` only, never in `src/`.
- Use PascalCase for classes, camelCase for methods and variables, and UPPER_CASE for constants.
- Add Javadoc to every public method and put `@author Member N` in each file header.
- Log every bug in the shared debugging log (bug ID, date, module, description, cause, fix, status, who fixed it).

### Module Setup Notes

Each member should add setup or usage notes for their own module below.

- **Student Management (Radaza):** _TODO_
- **Room Management (Almarines):** _TODO_
- **Room Assignment (Lariosa):** _TODO_
- **Payment Management (Palomo):** _TODO_
- **Integration and Files (Termoso):**
  - Compile and run from the project root so the relative `data/` folder is found.
  - `DormitoryManager` creates the four managers and `FileManager`, loads the data in the order rooms → students → assignments → payments, and rebuilds room occupancy from the active assignments.
  - `PaymentManager` is created with the `StudentManager` so the unpaid balances list works.
  - Deleting a student or room is checked in `DormitoryManager` (it refuses when assignment records exist). The menus must call it instead of the module manager.
  - `FileManager` creates missing files and reports damaged lines with the file name and line number instead of stopping.
  - The default login is `admin` / `admin123`, defined in `DormitoryManager`. It is not stored in a file.

---

*Documents (proposal, UML diagrams, test cases, debugging log, final report, and slides) are stored in `docs/`.*