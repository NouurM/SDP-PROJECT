# Library Management System

A console application in Java for a library that lends books and journals. Members borrow, return and reserve materials, and the system enforces the lending rules.

The project was built to practise **software design patterns**. This document explains what the system does, which patterns we chose and why, which data structures hold the data, and what each operation costs.

## Contents

- [How to run](#how-to-run)
- [What the system does](#what-the-system-does)
- [Lending rules](#lending-rules)
- [Restored lending code](#restored-lending-code)
- [Architecture at a glance](#architecture-at-a-glance)
- [Design patterns](#design-patterns)
- [Data structures](#data-structures)
- [Complexity of operations](#complexity-of-operations)
- [Limitations and possible improvements](#limitations-and-possible-improvements)
- [Project structure](#project-structure)

## How to run

You need Java 17 or later.

**IntelliJ:** open the project folder, mark `src` as the sources root if it isn't already, and run `Main`.

**Terminal**, from the project folder:

```bash
javac -d out src/*.java
java -cp out Main
```

The program starts with sample data:

- **Materials:** `Material001` to `Material007` (books and journals).
- **Members:** `Member001` is a student and `Member002` is staff.

Type a menu number and press Enter. IDs are not case-sensitive, so `member001` works. All data is kept in memory and is lost when the program closes.

## What the system does

| Menu | Operation |
| --- | --- |
| 1 / 2 / 3 | List materials, search by title, add a material |
| 4 / 5 / 6 | List members, register a member, change a member's policy |
| 7 / 8 | Borrow, return |
| 9 / 10 | Reserve a material, cancel a reservation |
| 11 | Show one member's loans, current and past |
| 12 | Show the activity log |
| 13 | Undo the last action, if it was a borrow or a reservation |

## Lending rules

| Rule | Detail |
| --- | --- |
| Loan limit | A student can hold 3 materials at once, staff can hold 10. The limit is checked when borrowing, not when a reservation is completed. |
| Loan period | 30 days. |
| History | A returned loan is kept, with status `returned`. |
| Reserving | Only a material that is on loan or held can be reserved. Reserving it twice keeps one place in the queue. |
| Queue | Reservations are served first come, first served. |
| Held material | When a reserved material comes back, it is held and nobody can borrow it directly. The program offers it to the first member in the queue. |
| Offer | The program asks each waiting member in turn. Any answer other than `yes` or `y` counts as declining. If all of them decline, the material becomes available again. |

## Restored lending code

The borrowing, material, reservation and state logic was restored from the team's original code, written by nouur_mohaamed. The rest of the system (MVC, commands and undo, observers, iterators, policies) stayed as it was and was adapted to fit.

### Where each file came from

There were two sources: four separate files and `librarySystem.zip`. Where they disagreed, the separate files won.

| Restored | Source | Changed from the original |
| --- | --- | --- |
| `Available`, `Borrowed`, `Reserved` | Separate files | Only the lines that name the package and the database |
| `States` | Separate file | Only the package line |
| `MaterialState`, `Reservation` | Zip | Only the package line |
| `LoanKey` | Zip | Added `equals` and `hashCode` |
| `Loan` | Zip | Constructor takes the member and material, and counts the loan on the member |
| `LibraryMaterial` | Zip | Added the enum value, `isQueueEmpty` and three getters |
| Active loans in `LibraryDataBase` | Zip (`LibraryDatabase`) | `removeActiveLoan` also closes the loan |

Conflicts settled in favour of the separate files:

- **Loan limit.** `Available` checks `canBorrow()`. The zip version didn't.
- **After a return.** `Borrowed` goes to `Available` when nobody is waiting. The zip version always went to `Reserved`.
- **Creating a loan.** The separate files pass the `Member` and `LibraryMaterial` objects. The zip's `Loan` expected their IDs.

### Changes the restored code needed

| Change | Why |
| --- | --- |
| Removed `package project;` | Our classes are in the default package, which a named package can't use. |
| `LibraryDatabase.getdatabase()` became `LibraryDataBase.getDB()` | This is our database. The two names differ only in case, so both files can't exist in one folder on macOS or Windows. |
| `equals` and `hashCode` in `LoanKey` | It is a map key. Without them no active loan is ever found, so nothing could be returned. |
| `setStateEnum` and `isQueueEmpty` in `LibraryMaterial` | The separate files call them, but the zip doesn't have them. |
| `Loan` calls `addMemberLoan` | Nothing in the zip increased the member's loan count, so `canBorrow()` would always be true. |

### What we adapted in our system

| Our file | Change |
| --- | --- |
| `LibraryDataBase` | Keeps open loans in a map by `LoanKey` instead of scanning all loans. Removing one marks it `returned` and lowers the member's loan count. |
| `LibraryModel` | Calls `ReserveMaterial`, and keeps each member's own reservation list in step with the queue. |
| `LibraryModel.cancelReservation` | Puts a held material back to `Available` when the last reservation is cancelled. The restored `Reserved` leaves it held with an empty queue, and nobody could borrow it again. |
| `EventType` | Uses the original names `Material_BORROWED`, `Material_RETURNED` and `Material_RESERVED`. |
| `LibraryController` | Uses `States.Reserved`. New `hasReservation` for the reserve command. |
| `ReserveMaterialCommand` | A repeated reservation can't be undone, because that would cancel the first one. |
| `BorrowMaterialCommand` | No longer handles a borrow that completes a reservation, because the restored `Reserved` never does that. |
| `LoanStatus` | Removed. The restored `Loan` keeps its status as text. |
| `LibraryMaterial` | Our `currentLoan` field is gone. Nothing read it, and the open loans map covers it. |

### What behaves differently now

| Situation | Before | Now |
| --- | --- | --- |
| Completing a reservation at the loan limit | Refused | Allowed, so the member goes over the limit |
| Completing a reservation out of turn | Only the first in the queue | Any member with a reservation. The menu still offers the material in queue order. |
| Borrowing a held material you reserved | Completed the reservation | Refused. It is only completed through the offer after a return. |
| Reserving a material you already have on loan | Refused | Allowed |
| Reserving the same material twice while it is on loan | Refused | Reported as a success, but the queue doesn't change |
| Messages | Our wording | The original wording |

## Architecture at a glance

```mermaid
flowchart LR
    User -->|types| Main
    Main -->|changes, as commands| Invoker[CommandInvoker]
    Invoker -->|runs the command| Controller[LibraryController]
    Main -->|lists and searches| Controller
    Main -->|menu and prompts| View[LibraryView]
    Controller -->|tells what to show| View
    Controller -->|asks to act| Model[LibraryModel]
    Model --> Domain[Materials, members, loans]
    Model --> DB[(LibraryDataBase)]
    Controller -->|events| Notice[LibraryMemberNotice]
    Controller -->|events| Log[LibraryActivityLog]
    Log -->|records each event| Model
```

One request, for example "borrow", travels like this:

1. `Main` reads the member ID and material ID.
2. `Main` creates a `BorrowMaterialCommand` and gives it to the `CommandInvoker`, which runs it.
3. The command calls `LibraryController`, which checks that both IDs exist.
4. `LibraryModel` passes the request to the material.
5. The material's current **state** decides what happens and returns a `LibraryEvent`.
6. The controller sends the event to its **observers**, which print the result and log it.
7. The event goes back to the invoker, which puts the command on its history stack if it succeeded.

## Design patterns

| Pattern | Where | The problem it solves |
| --- | --- | --- |
| [MVC](#1-model-view-controller-mvc) | `LibraryModel`, `LibraryView`, `LibraryController` | Rules, screen output and request handling mixed together |
| [State](#2-state) | `MaterialState`: `Available`, `Borrowed`, `Reserved` | The same action behaving differently depending on the material's situation |
| [Observer](#3-observer) | `LibrarySubject`, `LibraryObserver` | Several things needing to react to an event |
| [Singleton](#4-singleton) | `LibraryDataBase` | Different parts of the program seeing different data |
| [Iterator](#5-iterator) | `Aggregate`, `Iterator` | Callers depending on how data is stored |
| [Factory](#6-factory) | `BorrowingPolicyFactory` | Object creation spread across the code |
| [Strategy](#7-strategy) | `BorrowingPolicy` | Lending limits that differ by member type |
| [Command](#8-command) | `LibraryCommand`, `CommandInvoker` | The menu being tied directly to the controller's operations |

### 1. Model-View-Controller (MVC)

**Problem.** If one class reads input, applies the rules and prints results, then a change to the screen can break a lending rule, and nothing can be reused.

**Solution.** Three roles with one job each:

| Part | Class | Job |
| --- | --- | --- |
| Model | `LibraryModel` | Rules and data. Never reads or prints. |
| View | `LibraryView` | Only prints. It knows nothing about the controller. |
| Controller | `LibraryController` | Checks input, calls the model, tells the view what to show. |

`Main` reads all the input. Changes to the library reach the controller as [commands](#8-command); lists and searches call it directly. The controller holds the view; the view holds no reference back, so there is no circular dependency.

**Why we chose it.** The console menu could be replaced by a graphical or web screen without touching the lending rules.

### 2. State

**Problem.** "Borrow", "return" and "reserve" mean different things for a material that is on the shelf, on loan, or held. Without a pattern, every operation needs the same chain of checks:

```java
if (state == AVAILABLE) { ... }
else if (state == BORROWED) { ... }
else if (state == RESERVED) { ... }
```

Five operations and three states give fifteen branches spread across one class, and adding a state means editing all five operations.

**Solution.** Each state is a class that implements `MaterialState`. `LibraryMaterial` hands every operation to its current state object, and that object decides the outcome and the next state.

```mermaid
stateDiagram-v2
    [*] --> Available
    Available --> Borrowed: borrow
    Borrowed --> Available: return, no one waiting
    Borrowed --> Reserved: return, someone waiting
    Reserved --> Borrowed: first in queue takes it
    Reserved --> Available: last reservation cancelled
```

Every transition is made by a state class except the last one, which `LibraryModel` makes (see [Restored lending code](#restored-lending-code)).

**Why we chose it.** All the rules for one situation sit in one class. A new state, such as "under repair", is a new class plus its transitions, not an edit to every method.

`LibraryMaterial` also keeps a `States` enum value for display. Whoever changes the state calls `setState` and `setStateEnum` together, so the two agree.

### 3. Observer

**Problem.** After every action the member should be told the result and staff need a record. If the controller printed and logged directly, each new reaction (an email, a statistics counter) would mean editing the controller.

**Solution.** `LibraryController` is the subject. It turns every result into a `LibraryEvent` and sends it to whoever has subscribed:

| Observer | Reaction |
| --- | --- |
| `LibraryMemberNotice` | Prints one line: `[ok]` or `[!]` and the description |
| `LibraryActivityLog` | Passes the event to the model, which keeps it for the activity log |

**Why we chose it.** The controller only knows the `LibraryObserver` interface. A new reaction is a new class that subscribes, with no change to existing code. Observers can also be removed: `Main` mutes the notice while it loads the sample data.

### 4. Singleton

**Problem.** If two parts of the program each created their own database, a loan recorded in one would be invisible to the other.

**Solution.** `LibraryDataBase` has a private constructor, and `getDB()` creates the single instance on first use. `getDB()` is `synchronized`, so two threads can't create two instances.

**Why we chose it.** The model and the state classes need the same store. The trade-off is that the state classes depend on it through a global call, which makes them harder to test alone.

### 5. Iterator

**Problem.** Code that loops over materials, members or loans should not depend on whether they are kept in a map, a list or anything else.

**Solution.** Each collection is wrapped in an *aggregate* that creates an iterator with `hasNext()` and `Next()`.

| Aggregate | Iterator |
| --- | --- |
| `MaterialsAggregate` | `MaterialIterator` |
| `MembersAggregate` | `MemberIterator` |
| `LoansAggregate` | `LoanIterator` |

**Why we chose it.** We can change how a collection is stored by editing its aggregate only. Callers also get no direct access to the map, so they can't add or remove entries by accident.

### 6. Factory

**Problem.** A member's category arrives as text, "student" or "staff". Turning text into the right object in several places would repeat the same `switch` and the same error handling.

**Solution.** `BorrowingPolicyFactory.createPolicy(policy)` is the only place that does it, and it rejects unknown categories.

**Why we chose it.** A new member type, such as alumni, is one new class and one new `case`. This is a *simple factory*, not the subclass-based Factory Method pattern.

### 7. Strategy

**Problem.** Members have different loan limits, and a member's category can change.

**Solution.** `BorrowingPolicy` is an interface with `getLoanLimit()`. Each `Member` holds one policy and asks it for the limit. `StudentBorrowingPolicy` returns 3 and `StaffBorrowingPolicy` returns 10.

**Why we chose it.** Changing a member's category swaps one object (menu option 6). A subclass such as `StudentMember` could not change type without creating a new member.

### 8. Command

**Problem.** When the menu calls the controller's methods directly, a request is only a method call. Once it has run, nothing is left to keep, repeat or undo.

**Solution.** Each action that changes the library is an object. It holds the controller and the input it needs, so it can run itself with `execute()` and, where possible, reverse itself with `undo()`.

| Role | Class | Job |
| --- | --- | --- |
| Client | `Main` | Creates the command from the user's input |
| Invoker | `CommandInvoker` | Runs any command, keeps the ones that succeeded on a stack, and undoes the last one |
| Command | `LibraryCommand` | The interface: `execute()`, `canUndo()` and `undo()` |
| Receiver | `LibraryController` | Does the work |

There are eight commands:

- **Borrow, return, reserve, cancel a reservation, complete a reservation.** They extend `MaterialCommand`, which holds the controller, member ID and material ID they all need.
- **Add a material, register a member, change a policy.** They need different input, so they implement `LibraryCommand` directly.

Lists and searches are not commands, because they change nothing.

**Why we chose it.** The invoker only knows the `LibraryCommand` interface, so a new action is a new class and the invoker doesn't change. The receiver is the controller, not the model, so every command goes through the same input checks and its result always reaches the observers.

**Undo.** Menu option 13 takes the last successful command from the top of the stack and reverses it:

| Last action | Undo |
| --- | --- |
| Reserve | Cancels the reservation |
| Borrow | Returns the material |
| Reserve, when the member was already in the queue | Can't be undone: it would cancel their first reservation |
| Return, cancel, complete, add, register, change policy | Can't be undone |

Only the top command can be undone. If it can't be, the older ones stay locked, because reversing them out of order could contradict what happened later. An undo goes through the controller like any other action, so it is checked, shown and logged.

The activity log is separate: `LibraryActivityLog` is an observer that passes every *event*, including errors, to the model, which keeps them in a list. The stack holds the command *objects*, which is what makes undo possible.

## Data structures

| Data | Structure | Where |
| --- | --- | --- |
| Materials, by ID | `LinkedHashMap<String, LibraryMaterial>` | `MaterialsAggregate` |
| Members, by ID | `LinkedHashMap<String, Member>` | `MembersAggregate` |
| Loans, by ID | `LinkedHashMap<String, Loan>` | `LoansAggregate` |
| Open loans, by member and material | `HashMap<LoanKey, Loan>` | `LibraryDataBase` |
| Reservation queue of a material | `ArrayDeque<Reservation>` | `LibraryMaterial` |
| A member's loans and reservations | `ArrayList` | `Member` |
| Observers | `ArrayList<LibraryObserver>` | `LibraryController` |
| Activity log | `ArrayList<LibraryEvent>` | `LibraryModel` |
| Command history (a stack) | `ArrayDeque<LibraryCommand>` | `CommandInvoker` |
| Titles for the loan table | `HashMap<String, String>` | `LibraryController` |
| Fixed sets of values | `enum` | `States`, `EventType` |

### `LinkedHashMap` for materials, members and loans

We look things up by ID and we list them in the order they were created.

| Alternative | Why not |
| --- | --- |
| `HashMap` | Same lookup speed, but no guaranteed order, so lists could come out jumbled. |
| `TreeMap` | Keeps keys sorted, but lookups cost O(log n). As text, `Material1000` would also sort before `Material101`. |
| `ArrayList` | Keeps order, but finding an ID means checking every element, O(n). |

The price is a little extra memory for the links that record the order.

### `HashMap` for open loans

A return only knows the member and the material, so `LoanKey` combines both IDs into one key and the open loan is found in O(1). `LoanKey` overrides `equals` and `hashCode`, so a new key with the same two IDs finds the same loan. The order doesn't matter, because this map is never listed.

### `ArrayDeque` for the reservation queue

A queue is first in, first out: we add at the back and serve from the front.

| Alternative | Why not |
| --- | --- |
| `ArrayList` | Removing from the front shifts every other element. |
| `LinkedList` | Works, but allocates a node per element and is slower in practice. |
| `PriorityQueue` | Orders by priority. We want arrival order. |

Cancelling from the middle of the queue is O(q), which is fine because queues are short. `Reservation` overrides `equals` and `hashCode`, so a reservation can be found and removed by its member and material.

### `ArrayList` for a member's loans and reservations

These are small, per-member lists that are mostly appended to. An `ArrayList` is compact and keeps order. A `HashSet` would check for duplicates faster but lose the order, and at this size the difference is negligible. `Member` also keeps a counter of current loans, so checking the loan limit is O(1).

### `ArrayDeque` as a stack for the command history

Undo always needs the latest command first, so the history is last in, first out: `push` when a command succeeds, `peek` to check it, `pop` once it is undone. All three are O(1).

| Alternative | Why not |
| --- | --- |
| `Stack` | Java's older class. It is synchronized, which we don't need, and it also allows access by index, which would let code break the stack order. The Java documentation recommends `Deque` instead. |
| `ArrayList` | Works if you only touch the end, but nothing in its interface says so. |
| `LinkedList` | Works, but allocates a node per element. |

`ArrayDeque` is used in two ways in this project: as a queue for reservations and as a stack here.

### `ArrayList` for observers and the log

Both grow at the end and keep their order. The controller loops over a *copy* of the observer list, so an observer can unsubscribe while it is being notified.

### `HashMap` for loan table titles

It is built for one screen and only used to look a title up by material ID, so order doesn't matter.

### Enums

An enum limits a value to a fixed set, so the compiler catches a misspelling that a `String` would allow.

## Complexity of operations

| Symbol | Meaning |
| --- | --- |
| M | number of materials |
| P | number of members |
| L | number of loans ever made, including returned ones |
| q | length of one material's reservation queue |
| m, r | one member's number of loans ever made, and of reservations |

Hash map lookups are O(1) on average.

| Operation | Time | What dominates |
| --- | --- | --- |
| Find a material or member by ID | O(1) | Hash lookup |
| Add a material, register a member | O(1) | Hash insert |
| Change a member's policy | O(1) | One field |
| List materials or members | O(M) or O(P) | Visiting every item |
| Search by title | O(M) | Compares each title in turn (times the title length) |
| Borrow an available material | O(m) | Duplicate check on the member's loan list |
| Return | O(1) | Hash lookup by `LoanKey` |
| Reserve | O(q + r) | Checking the queue and the member's list for a duplicate |
| Cancel a reservation | O(q + r) | Removing from the queue and the member's list |
| Take a held material | O(q + r + m) | Removing the reservation, then creating the loan |
| See who is next in a queue | O(1) | `peek` |
| Show a member's loans | O(L) | Scanning all loans |
| Notify observers | O(k) | k observers |
| Run a command through the invoker | O(1) extra | One call and one push on the stack |
| Undo a reservation | O(q + r) | Same as cancelling it |
| Undo a borrow | O(1) | Same as returning the material |

**Space:** O(M + P + L + Q + E), where Q is the total number of reservations and E the number of logged events.

## Limitations and possible improvements

- **Scanning loans.** Showing a member's loans searches every loan ever made. `Member` already has its own loan list; using it would avoid the scan.
- **Loan limit.** Completing a reservation doesn't check the limit, because the restored `Reserved` doesn't. A `canBorrow()` check there would close the gap.
- **Search.** Titles are compared one at a time. A map from normalised title to material would make exact-title search O(1) on average.
- **No persistence.** Data is lost when the program closes.
- **One user at a time.** Only `getDB()` is thread-safe.
- **Limited undo.** Only borrowing and reserving can be undone. Returning, cancelling and completing can change the reservation queue, so undoing them would mean saving the queue first. Adding a material or registering a member can't be undone because there is no operation that removes one. An undone borrow stays in the member's loans as `returned`.

## Project structure

All classes are in `src/`. The repository holds only this README, the source files and `.gitignore`, which keeps everything else out.

| Group | Files |
| --- | --- |
| Entry point | `Main` |
| MVC | `LibraryModel`, `LibraryView`, `LibraryController` |
| Domain | `LibraryMaterial`, `Member`, `Loan`, `LoanKey`, `Reservation`, `LibraryEvent`, `EventType`, `States` |
| State | `MaterialState`, `Available`, `Borrowed`, `Reserved` |
| Observer | `LibrarySubject`, `LibraryObserver`, `LibraryMemberNotice`, `LibraryActivityLog` |
| Borrowing policies | `BorrowingPolicy`, `StudentBorrowingPolicy`, `StaffBorrowingPolicy`, `BorrowingPolicyFactory` |
| Storage and iteration | `LibraryDataBase`, `Aggregate`, `Iterator`, the three aggregates and three iterators |
| Command | `LibraryCommand`, `CommandInvoker`, `MaterialCommand` and its five commands, `AddMaterialCommand`, `RegisterMemberCommand`, `ChangePolicyCommand` |
