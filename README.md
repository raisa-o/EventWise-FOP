# EventWise: Smart Student Event Budget Management System

WIX1002 Fundamentals of Programming group project, Track 5 (Business & Productivity).

EventWise helps student event committees plan an event budget, record income
(sponsorship, ticket sales, other) and expenses, see a budget summary, and get
advice from a rule-based Budget Advisor.

- Backend: Java (packages `model`, `arrays`, `storage`, `advisor`)
- Frontend: Java Swing (package `gui`), which calls the backend classes directly
- Data: plain text file `EventWise/data/events.txt`

## Requirements

- Java JDK 17 or newer (check with `java -version`)
- Optional: Apache NetBeans (the project is a NetBeans Ant project)

## How to run

### Option 1: NetBeans

1. File > Open Project, and choose the `EventWise` folder.
2. Press F6 (Run Project). The main class is `Main`.

### Option 2: the ready-built jar

Open a terminal in the `EventWise` folder and run:

```
java -jar dist/EventWise.jar
```

Run it from the `EventWise` folder so the app finds `data/events.txt`.

### Option 3: compile from the command line

From the `EventWise` folder:

```
javac -d build/classes src/*.java src/*/*.java
java -cp build/classes Main
```

## Data file

All data is saved to `EventWise/data/events.txt` after every change and is
loaded again when the program starts. If the file is missing, the program starts
empty and creates it on the first save. Corrupted lines are skipped with a warning.

Line formats:

```
EVENT,E001,Leadership Camp 2026,3000.0,20/12/2026
INCOME,E001,Sponsorship,800.0,Alumni association,25/11/2026
EXPENSE,E001,Food,1200.0,Catering for 3 days,05/12/2026
```

Each event line is followed by its income and expense lines. Commas are not
allowed in names or descriptions because they would break the file format.
The included file has four demo events (healthy, near the limit, overspent, and empty).

## Backend test

`test/ExceptionTest.java` runs the backend without the GUI. It triggers every custom
exception and checks the budget totals, polymorphism, saving and reloading, and the
Budget Advisor. It never changes `data/events.txt`.

- NetBeans: right-click `ExceptionTest.java` > Run File (Shift+F6).
- Command line, from the `EventWise` folder after compiling the app (Option 3):

```
javac -cp build/classes -d build/test/classes test/ExceptionTest.java
java -cp build/classes:build/test/classes ExceptionTest
```

On Windows, use `;` instead of `:` in the last command.

## Project structure

```
EventWise/
  src/
    Main.java            loads data, opens the GUI, saves on exit
    model/               Transaction (abstract), Income, Expense, Event
    arrays/              EventManager (plain arrays + counter) and custom exceptions
    storage/             FileHandler (save and load events.txt)
    advisor/             BudgetAdvisor (rule-based AI feature)
    gui/                 Swing screens
  test/ExceptionTest.java
  data/events.txt
  dist/EventWise.jar
```

## Custom exceptions

| Exception | Thrown when |
|---|---|
| `InvalidInputException` | empty name or category, comma in text, or a date not in dd/MM/yyyy |
| `InvalidAmountException` | budget or amount is zero, negative or not a number |
| `DuplicateEventException` | an event with the same name and date already exists |
| `EventNotFoundException` | an event ID does not exist |
