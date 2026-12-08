# Library Management System

Advanced OOP final project. Java 21, Maven and JUnit 5. The system manages library items, patrons, loans and overdue fines. There is no main method or user interface; tests execute the business logic.

## Run tests

Open pom.xml as a Maven project in IntelliJ IDEA and run Maven Lifecycle > clean, then test. With Maven installed, run `mvn clean test`.

## Business rules

| Item | Loan period |
|---|---:|
| Book | 14 days |
| DVD | 7 days |
| Magazine | 3 days |

| Patron | Borrowing limit | Daily fine (TRY) |
|---|---:|---:|
| Student | 3 | 5.00 |
| Faculty | 5 | 2.00 |

Fines are charged on return; partial payments are supported. Dates are supplied explicitly. New borrowing cannot precede previous loan events for the same patron. Data is stored in memory.

## Design

- `model`: entities and library operations.
- `strategy`: borrowing limits and fine calculation policies (Strategy pattern).
- `factory`: object creation (Simple Factory).
- `exception`: custom unchecked exception hierarchy.
- `src/test/java`: JUnit 5 tests for normal and exceptional behavior.
