# SDP-PROJECT: Library System

A console library system for borrowing, returning and reserving books and journals. It was built to practise design patterns.

## How to run

You need Java 17 or later.

**IntelliJ:** open the project and run `Main`.

**Terminal**, from the project folder:

```bash
javac -d out src/*.java
java -cp out Main
```

The program starts with sample data:

- **Materials:** Material001 to Material007.
- **Members:** Member001 is a student, with a limit of 3 loans. Member002 is staff, with a limit of 10.

Type a menu number and press Enter. IDs are not case-sensitive, so `member001` works.

## What you can do

| Menu | Operation |
| --- | --- |
| 1 / 2 / 3 | List materials, search by title, add a material |
| 4 / 5 / 6 | List members, register a member, change a member's policy |
| 7 / 8 | Borrow, return |
| 9 / 10 | Reserve a material that is on loan, cancel a reservation |
| 11 | Show one member's loans |
| 12 | Show the activity log (every event, with its time) |

When a reserved material comes back, the program offers it to each waiting member in queue order. It stops when one member takes it. If everyone declines, the material becomes available again.

## Design patterns

| Pattern | Classes |
| --- | --- |
| Singleton | `LibraryDataBase.getDB()` |
| Iterator | `Iterator`, `Aggregate`; `MaterialsAggregate`, `MembersAggregate`, `LoansAggregate` with `MaterialIterator`, `MemberIterator`, `LoanIterator` |
| State | `MaterialState` with `Available`, `Borrowed`, `Reserved` |
| Factory | `BorrowingPolicyFactory` makes `StudentBorrowingPolicy` (3 loans) or `StaffBorrowingPolicy` (10 loans) |
| Observer | `LibraryController` is the `LibrarySubject`; `LibraryMemberNotice` prints each result, `LibraryActivityLog` records it |
| MVC | `LibraryModel` (rules and data), `LibraryView` (prints only), `LibraryController` (holds the view, checks input, calls the model, notifies observers); `Main` reads the input and runs the menu |

The class diagram is in `docs/class-diagram.puml`, with a rendered copy in `docs/class-diagram.png`.

## Rules

- **Loans:** a loan lasts 30 days. A returned loan stays in the member's history with status RETURNED.
- **Reserving:** you can reserve only a material that is on loan. A member can't reserve the same material twice, or a material they already hold.
- **Held materials:** while a returned material is held for the first member in the queue, nobody else can borrow it.
