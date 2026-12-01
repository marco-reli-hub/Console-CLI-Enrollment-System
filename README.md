# Student Enrollment System
---
Final project for Data Structures and Algorithms. A plain console application in **Java** with an **SQLite** database that manages students, enrolls them in subjects through a request queue, and waitlists them when a subject is full.


## Problem and Requirements
---
Enrollment becomes disorganized when many students compete for limited seats: requests arrive in no fixed order, popular subjects fill up, and staff must search, sort and re-check records by hand.
The system shall:
- Manage student records
- Enqueue enrollment requests
- Manage waitlists
- Search students and courses
- Sort enrollment lists


## Scope and Limitations 
---
**Scope** 
- Student registration 
- Subject enrollment 
- Waitlisting 
**Limitations** 
- No payment processing 
- Subject integration 
- Single-semester simulation 


## How to Run the Program
---
**Locate the Program Directory:**
```
# Open the program folder and copy the file path
cd C:\Users\file_location\EnrollmentSystem 
```

**Compile the Program:**
```
# Once the directory is changed
javac EnrollmentSystem.java
```

**Run the Program:**
```
# To run the program
java -cp ".;sqlite-jdbc-3.54.1.0.jar" EnrollmentSystem
```


# Program Process Flow
---

```
Start
  ↓
openDatabase()          → Creates SQLite tables if they don’t exist
  ↓
loadFromDatabase()      → Loads all previous data into memory:
                          - HashMap students
                          - HashMap courses
                          - ArrayLists studentList & courseList
                          - Rosters and Waitlists
  ↓
Show Main Menu (infinite loop until user chooses 0)
```

When the program starts, it first opens the SQLite database and creates the necessary tables. It then loads all previously saved data (students, courses, completed subjects, enrollments, and waitlists) into memory using HashMaps and ArrayLists. After loading, the main menu appears and stays in a loop until the user chooses to exit.

## Main Menu Options
---

| Option | Menu Name                   | Main Purpose                             | DSA Used                        |
| :----: | --------------------------- | ---------------------------------------- | ------------------------------- |
|   1    | Student & Course Management | Add / view students & courses            | HashMap, ArrayList              |
|   2    | Enroll in a Course          | Queue requests then process them         | Queue, PriorityQueue, Recursion |
|   3    | Drop a Course               | Remove student and promote from waitlist | PriorityQueue, Stack            |
|   4    | Undo Last Action            | Reverse the last change                  | Stack                           |
|   5    | Search & Filter             | Find students / courses / open seats     | HashMap, Merge Sort             |
|   6    | Sort Roster / Waitlist      | Sort enrolled or waiting students        | Merge Sort                      |
|   0    | Exit                        | Close database and quit                  |                                 |

The main menu has seven options:
- `[1]` **Student & Course Management** - Register students, add courses, record completed subjects, or view existing data.
- `[2]` **Enroll in a Course** - Enter enrollment requests and process them.
- `[3]` **Drop a Course** - Remove a student from a course and promote someone from the waitlist if possible.
- `[4]` **Undo Last Action** - Reverse the most recent change.
- `[5]` **Search & Filter** - Look up students or courses, or show courses that still have open seats
- `[6]` **Sort Roster / Waitlist** - Sort the list of enrolled or waiting students.
- `[0]` **Exit** - Close the database and end the program.

## `Menu [1]` – Student & Course Management
---

When the user selects option 1, a sub-menu appears with these choices:
```
User chooses 1
  ↓
Sub-menu appears:
  [A] Register Student
  [B] Add Course
  [C] Record Completed Course
  [D] View All Students
  [E] View All Courses
  [F] Load Sample Data
  [X] Back
```

### `Sub Menu [A]` – Register Student
---

```
[A] Register Student

1. Ask for Student ID
2. Check if ID already exists in HashMap students   → reject if yes
3. Ask for Full Name
4. Ask for Year Level (1-4)
5. Create new Student object
6. Put into HashMap students
7. Add into ArrayList studentList
8. Call saveToDatabase() → stores to SQLite
```

The program asks for a Student ID, full name, and year level. It first checks the HashMap to make sure the ID is not already used. If the ID is unique, a new Student object is created, stored in both the HashMap (for fast lookup) and the ArrayList (for ordered listing), then immediately saved to the database.


### `Sub Menu [B]` – Add Course
---

```
[B] Add Course

1. Ask for Course Code
2. Check if code already exists in HashMap courses → reject if yes
3. Ask for Title, Capacity, and Prerequisites (comma-separated)
4. For each prerequisite:
     - Check if it exists in HashMap courses
5. Create Course object (with empty roster + PriorityQueue waitlist)
6. Put into HashMap courses + ArrayList courseList
7. Call saveToDatabase() → stores to SQLite
```

The program asks for a course code, title, capacity, and optional prerequisites. It checks that the course code does not already exist and that every listed prerequisite is a real course. A new Course object is created, added to the HashMap and ArrayList, and saved to the database.


### `Sub Menu [C]` – Record Completed Course
---

```
[C] Record Completed Course

1. Ask Student ID     → lookup in HashMap
2. Ask Course Code    → check if course exists
3. Add course code into student’s completed Set
4. Call saveToDatabase() → stores to SQLite
```

The user enters a student ID and a course code. The program finds the student in the HashMap and adds the course to that student’s completed list, then saves the change.


### `Sub Menu [D/E]` – View All Students / View All Courses
---

```
[D] View All Students / [E] View All Courses

- Iterate through studentList() and courseList()
- Just loop through ArrayLists and print
```

These simply loop through the ArrayLists and print the information. No data is changed and nothing is saved.


### `Sub Menu [F]` – Load Sample Courses
---

```
[F] Load Sample Data

- Adds sample courses (with prerequisites)
- Calls saveToDatabase() → stores to SQLite
```

The program adds four sample students and three sample courses (including prerequisites), marks some courses as already completed, and saves everything to the database.


## `Menu [2]` – Enroll in a Course
---

```
User chooses 2
  ↓
Loop: Ask for Student ID and Course Code - (leave Student ID blank to stop)
  ↓
Each pair is turned into EnrollmentRequest and 
added into Queue (requestQueue) ← QUEUE (FIFO)
  ↓
After user finishes entering requests:
  ↓
While Queue is not empty:
    Take next request (poll) ← QUEUE
    Call processOneRequest()
```

`processOneRequest()` step by step process:
```
1. Get Student and Course from HashMaps (O(1) lookup)

2. Reject if:
   - Student already completed the course
   - Already enrolled
   - Already on waitlist

3. Check Prerequisites (DSA – Graph + Recursion)
   → Calls findMissingPrerequisites()
   → Uses recursive function collectMissing()
   → Walks through the prerequisite “graph”
   → Collects all missing courses

4. Seat Check:
   IF availableSeats > 0:
        Create Enrollment object
        Add to course.roster (ArrayList)
        Decrease availableSeats
        Push Action("ENROLL") into Stack history ← STACK
        Print “Successfully enrolled”

   ELSE:
        Create WaitEntry (with year level + timestamp)
        Add to course.waitlist (PriorityQueue)     ← PRIORITY QUEUE
        Push Action("WAITLIST") into Stack
        Print “Added to waitlist”

5. After all requests processed → saveToDatabase()
```

First, the program repeatedly asks the user for a Student ID and Course Code. Each pair is turned into an EnrollmentRequest and placed into a Queue (FIFO order). The user can keep adding requests until they leave the Student ID blank. Once the user finishes entering requests, the program processes the Queue one request at a time:

1. It looks up the student and course in the HashMaps.
2. It rejects the request if the student has already completed the course, is already enrolled, or is already on the waitlist.
3. It checks prerequisites using a recursive function that walks through the prerequisite “graph.” Any missing courses are collected and shown to the user.
4. If the student meets all requirements:
	- If the course still has available seats, the student is added to the roster (ArrayList), the seat count is reduced, and an “ENROLL” action is pushed onto the Stack for possible undo.
	- If the course is full, the student is added to the PriorityQueue waitlist (higher year level gets priority, then earlier request time), and a “WAITLIST” action is pushed onto the undo Stack.

After all requests in the Queue have been processed, the entire updated state is saved to the database.


## `Menu [3]` – Drop a Course
---

```
1. Ask Student ID → HashMap lookup
2. Ask Course Code → HashMap lookup
3. Find the Enrollment object in the roster
4. Remove it from roster
5. Increase availableSeats
6. Push Action("DROP") into Stack history

7. Waitlist Promotion (DSA – PriorityQueue):
   While waitlist is not empty:
        Poll highest priority student (highest year, then earliest time)
        Check if still eligible (prerequisites + not already enrolled)
        If eligible:
             Create new Enrollment
             Add to roster
             Decrease availableSeats
             Push Action("PROMOTED") into Stack
             Print promotion message
             Stop
        Else:
             Skip this student (they are removed from waitlist)

8. Call saveToDatabase() → saveToDatabase()
```

The user enters a Student ID and the Course Code they want to drop. The program finds the student in the course roster and removes them, which frees one seat. A “DROP” action is recorded on the undo Stack. Next, the program tries to promote a student from the waitlist:

- It repeatedly takes the highest-priority student from the PriorityQueue.
- It checks whether that student is still eligible (still exists, not already enrolled, and has all prerequisites).
- If the student is eligible, they are moved into the roster, a “PROMOTED” action is recorded, and the process stops.
- If the student is no longer eligible, they are simply skipped and removed from the waitlist.

Finally, the changes are saved to the database.


## `Menu [4]` – Undo Last Action
---

```
1. Check if Stack history is empty → nothing to undo
2. Pop the last Action from Stack                 ← STACK (LIFO)
3. Depending on the type:

   ENROLL   → Remove from roster, increase seats
   WAITLIST → Remove from PriorityQueue waitlist
   DROP     → Put the enrollment back (only if seat still free)
   PROMOTED → Remove from roster + put WaitEntry back into PriorityQueue

4. Call saveToDatabase()
```

The program looks at the Stack of previous actions. If the Stack is empty, it tells the user there is nothing to undo. Otherwise, it pops the most recent action (LIFO order) and reverses it:

- An "ENROLL" is undone by removing the student from the roster.
- A "WAITLIST" is undone by removing the student from the PriorityQueue.
- A "DROP" is undone by putting the student back into the roster (only if a seat is still free).
- A "PROMOTED" is undone by removing the promoted student from the roster and putting them back onto the waitlist.

After the reverse action is completed, the new state is saved to the database.


## `Menu [5]` – Search & Filter
---

```
[A] Student by ID     → HashMap students.get()          (O(1))
[B] Course by Code    → HashMap courses.get()           (O(1))
[D] Student by Name   → Linear search through ArrayList

[C] Show Available Courses:
    1. Copy courseList into a temporary list
    2. Sort the list by availableSeats using Merge Sort
    3. Find the first course that has seats > 0
    4. Print from most available to least
```

This menu is for looking up information and does not change any data:

Searching by Student ID or Course Code uses the HashMaps for instant results.
Searching by student name does a simple linear scan through the ArrayList.
Showing courses with available seats first sorts a copy of the course list using Merge Sort (by number of open seats), then prints only the courses that still have seats, starting from the ones with the most open seats.


## `Menu [6]` – Sort Roster / Waitlist
---

```
1. Ask Course Code → HashMap lookup
2. Choose: Roster or Waitlist
3. Choose sort key: Name / ID / Timestamp
4. Choose Ascending or Descending

5. Build a temporary list of “Row” objects
6. Call mergeSort() on that list               ← MERGE SORT
7. Print the sorted result
```

The user first chooses a course, then decides whether to sort the enrolled roster or the waitlist. They also choose the sorting key (name, ID, or timestamp) and whether the order should be ascending or descending.

The program builds a temporary list of the selected students and sorts that list using Merge Sort. The sorted result is then displayed. Nothing is saved because this is only a display feature.
