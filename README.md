
# Library Management System

A Java-based Library Management System developed as an individual final project for the **Advanced Object-Oriented Programming** course at Istanbul Arel University, Department of Computer Engineering.

The project focuses on applying object-oriented programming principles, SOLID principles, design patterns, exception handling, and unit testing to a library management system.

## Features

- Management of books, DVDs, and magazines
- Student and faculty patron registration
- Item availability and active loan tracking
- Borrowing and returning operations
- Overdue fine calculation and payment management
- Input validation and custom exception handling
- Comprehensive unit testing with JUnit 5

## Technologies

- Java 21
- Apache Maven
- JUnit 5
- IntelliJ IDEA
- Git & GitHub

## Project Structure

```text
library-management-system/
├── src/
│   ├── main/
│   │   └── java/com/library/
│   │       ├── model/
│   │       │   ├── Library.java
│   │       │   ├── LibraryItem.java
│   │       │   ├── Book.java
│   │       │   ├── DVD.java
│   │       │   ├── Magazine.java
│   │       │   ├── Patron.java
│   │       │   ├── Loan.java
│   │       │   ├── FineAccount.java
│   │       │   ├── ItemType.java
│   │       │   └── PatronType.java
│   │       ├── strategy/
│   │       │   ├── BorrowingPolicy.java
│   │       │   ├── StudentBorrowingPolicy.java
│   │       │   └── FacultyBorrowingPolicy.java
│   │       ├── factory/
│   │       │   ├── LibraryItemFactory.java
│   │       │   └── PatronFactory.java
│   │       └── exception/
│   │           ├── LibraryException.java
│   │           └── ...
│   └── test/
│       └── java/com/library/
│           ├── model/
│           ├── strategy/
│           ├── factory/
│           └── exception/
├── pom.xml
├── .gitignore
└── README.md
```

## Business Rules

### Loan Periods

| Item Type | Loan Period |
|---|---:|
| Book | 14 days |
| DVD | 7 days |
| Magazine | 3 days |

### Borrowing Policies

| Patron Type | Borrowing Limit | Daily Fine |
|---|---:|---:|
| Student | 3 items | 5.00 TRY |
| Faculty | 5 items | 2.00 TRY |

Overdue fines are calculated upon return based on the number of overdue days and the patron's daily fine rate. Partial payments are supported.

Dates are supplied explicitly using `LocalDate`, monetary calculations use `BigDecimal`, and all data is stored in memory.

## Software Design

### Object-Oriented Programming

- **Encapsulation:** Controlled access to object state.
- **Abstraction:** Abstract classes and interfaces.
- **Inheritance:** Specialized library item classes.
- **Polymorphism:** Item-specific and patron-specific behavior.

### Design Patterns

| Pattern | Implementation |
|---|---|
| Strategy | Student and faculty borrowing policies |
| Simple Factory | Centralized creation of library items and patrons |

### SOLID Principles

The system applies SOLID principles through separated responsibilities, abstract dependencies, interchangeable borrowing policies, and extensible domain models.

### Exception Handling

A custom unchecked exception hierarchy based on `LibraryException` handles invalid inputs, missing records, duplicate registrations, borrowing limit violations, unavailable items, and invalid return or payment operations.

## Unit Testing

The project includes **243 JUnit 5 tests** across 10 test classes, covering normal operations, exceptional scenarios, business rules, and boundary conditions.

| Test Result | Count |
|---|---:|
| Total tests | 243 |
| Passed | 243 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |

```text
Tests run: 243, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Getting Started

### Requirements

- JDK 21
- Apache Maven

### Clone the Repository

```bash
git clone https://github.com/gulcinyzglc/library-management-system.git
cd library-management-system
```

### Run Tests

```bash
mvn clean test
```

Alternatively, open `pom.xml` in IntelliJ IDEA and execute the `clean` and `test` goals from the Maven Lifecycle panel.

The project intentionally does not include a graphical user interface, database, or main method. All business logic is executed and verified through unit tests.
