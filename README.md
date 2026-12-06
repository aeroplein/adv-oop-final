# Library Management System

Advanced OOP final project for topic 3. The Java classes model a small library. JUnit tests run the use cases.

## Run the tests

Use JDK 25 and Maven from the project directory.

```powershell
mvn test
mvn "-Dtest=LibraryServiceTest" test
```

## Assignment scope

| Requirement | Implementation | Test evidence |
| --- | --- | --- |
| Add books, DVDs and magazines and register patrons | `LibraryService.addItem`, `registerMember` | `LibraryServiceTest` checks valid registrations and duplicate or invalid IDs. |
| Borrow and return | `BorrowingService`, `BorrowRecord` | `BorrowingServiceTest` and `LibraryServiceTest` check due dates, stock status, limits, and invalid returns. |
| Apply different loan periods | `ItemType` | A book gets 14 days, a DVD 7 days, and a magazine 3 days. The test checks all three through `LibraryService.borrow`. |
| Apply different patron rules | `MemberType`, `FineService`, `FineStrategy` | Students can hold 3 items and faculty 5. The test setup injects daily rates of 2.50 and 1.00, respectively. |
| Calculate and pay overdue fines | `FineService.calculate`, `LibraryService.returnItem`, `payFine` | Tests cover on-time returns, overdue charges, wrong amounts and repeated payment. |
| Use domain exceptions and explicit dates | `LibraryException` and its subclasses, `BorrowRecord` | Tests throw each concrete domain exception. Lending and return dates are supplied by the caller. |

An on-time return yields an empty `Optional<Fine>`. A late return produces an unpaid fine when the strategy calculates a positive amount. `payFine` takes that fine's loan ID and full amount.

## Oral defense demo

1. Run `LibraryServiceTest` and open `createsAnUnpaidFineForALateStudentReturn`.
2. Follow `borrow` to `BorrowingService`. Show how the member limit and the DVD's 7-day period determine whether a loan can be created and when it is due.
3. Follow `returnItem` to `FineService.calculate`. A return on day 9 produces 2 overdue days and a student fine of 5.00 in the test. The equivalent faculty test expects 2.00.
4. Open `acceptsFullPaymentEvenWithADifferentDecimalScale` and `refusesPaymentForAnAlreadyPaidFine`. Show how `payFine` marks the fine paid and why a second payment throws `FinePaymentException`.
5. Open `leavesLoanOpenWhenFineCalculationFails` and explain why the return is saved only after the calculation succeeds.

The full suite has 90 JUnit test cases, including the individual inputs in parameterized tests. Invalid inputs and rejected domain operations use subclasses of LibraryException. A valid search with no matches returns an empty list.

The final Word report is [FINAL_REPORT_SUBMISSION.docx](FINAL_REPORT_SUBMISSION.docx).
