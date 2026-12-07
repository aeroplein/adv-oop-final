# Library Management System

Domain model and service layer for library lending operations in Java, tested entirely through JUnit 5 without a CLI or UI entry point.

## Rules

- **Items & Loan Periods**
  - `Book`: 14 days
  - `Dvd`: 7 days
  - `Magazine`: 3 days
  - Items marked `referenceOnly` cannot be borrowed.
- **Patrons & Borrowing Limits**
  - `STUDENT`: up to 3 active loans
  - `FACULTY`: up to 5 active loans
- **Returns & Overdue Fines**
  - Borrowing and return dates are passed explicitly as `LocalDate` parameters.
  - On-time returns produce `Optional.empty()`.
  - Late returns calculate overdue charges via `FineStrategy` (`StudentMemberFineStrategy`, `FacultyMemberFineStrategy`) and record an unpaid `Fine` tied to the loan ID.
  - `payFine` requires the exact full fine amount and rejects duplicate payments.
- **Error Handling**
  - Rejected operations and invalid inputs throw specific unchecked exceptions extending `LibraryException`.
- **Identifiers & Notifications**
  - Leading and trailing whitespace is removed from item, member, and loan IDs at registration or creation and on lookup. Case and internal spaces remain significant.
  - Observer notifications are delivered after the lending or fine operation succeeds. A runtime exception from one observer does not undo that operation or prevent delivery to the other observers.

## Project Layout

- `com.library.model`: `LibraryItem` (`Book`, `Dvd`, `Magazine`), `Member`, `BorrowRecord`, `Fine`, and domain enums
- `com.library.factory`: `LibraryItemFactory` (`BookFactory`, `DvdFactory`, `MagazineFactory`) and `LibraryItemRequest`
- `com.library.service`: `LibraryService`, `BorrowingService`, `FineService`
- `com.library.strategy`: `FineStrategy` and patron-specific fine implementations
- `com.library.observer`: `LibraryObserver`, `LibrarySubject`, `InMemoryLibraryObserver`, and domain events
- `com.library.repository`: repository interfaces and in-memory implementations
- `com.library.contract`: `Borrowable` and `Searchable` interfaces
- `com.library.exception`: `LibraryException` base class and domain exceptions
- `com.library.validation`: `LibraryInput` argument checks

## Running Tests

Requires JDK 25 and Maven:

```powershell
mvn test
```
