# Library Management System (Java OOP)

A production-structured, console-based **Library Management System** engineered in pure Java (Java 17+) demonstrating clean Object-Oriented Programming (OOP) principles, SOLID design, custom exception handling, Strategy pattern for fine calculation, Repository pattern for persistence, and zero external dependencies.

---

## Architecture & OOP Design

```text
library-management-system/
├── src/
│   ├── com/library/
│   │   ├── Main.java                          # Entry point & dependency wiring
│   │   ├── model/                             # Domain entities & value objects
│   │   │   ├── LibraryItem.java               # Abstract base class (Abstraction & Encapsulation)
│   │   │   ├── Book.java                      # Subclass for physical books
│   │   │   ├── Magazine.java                  # Subclass for periodicals
│   │   │   ├── Member.java                    # Abstract member class
│   │   │   ├── StudentMember.java             # Student borrow limits & privileges
│   │   │   ├── FacultyMember.java             # Faculty borrow limits & privileges
│   │   │   ├── LoanTransaction.java           # Active & historical loan records
│   │   │   └── ItemCategory.java              # Enum for item classification
│   │   ├── service/                           # Business logic & design patterns
│   │   │   ├── LibraryService.java            # Core library operations & orchestration
│   │   │   ├── FineStrategy.java              # Strategy interface for overdue fines
│   │   │   ├── StandardFineStrategy.java      # Daily flat-rate fine calculation
│   │   │   └── TieredFineStrategy.java        # Escalating fine rate for long delays
│   │   ├── repository/                        # Data access layer (In-memory / Extensible)
│   │   │   ├── Repository.java                # Generic CRUD repository interface
│   │   │   └── InMemoryRepository.java        # Thread-safe in-memory implementation
│   │   ├── exception/                         # Domain-specific checked/unchecked exceptions
│   │   │   ├── LibraryException.java          # Base domain exception
│   │   │   ├── ItemNotAvailableException.java # Thrown when all copies are checked out
│   │   │   ├── BorrowLimitExceededException.java
│   │   │   └── ResourceNotFoundException.java
│   │   └── ui/                                # Presentation layer
│   │       └── ConsoleUI.java                 # Interactive CLI menu & input validation
│   └── com/library/test/
│       └── LibrarySystemTest.java             # Self-contained unit & integration test suite
├── .gitignore
└── README.md
```

### Core OOP Pillars Applied
1. **Abstraction**: `LibraryItem` and `Member` define shared contracts and abstract methods (`getMaxLoanDays()`, `getMaxBorrowLimit()`).
2. **Inheritance**: `Book` and `Magazine` extend `LibraryItem`; `StudentMember` and `FacultyMember` extend `Member`.
3. **Polymorphism**: Fine calculation (`FineStrategy`) and member borrowing rules resolve dynamically at runtime.
4. **Encapsulation**: Domain state (e.g., `availableCopies`, `activeLoans`) is protected behind validated domain methods (`borrowCopy()`, `returnCopy()`), preventing invalid state transitions.

---

## Quick Start

### Prerequisites
- **Java Development Kit (JDK) 17** or higher (`javac -version`)

### 1. Compile the Application
From the root directory (`library-management-system/`):

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
```

*(On Windows PowerShell)*:
```powershell
New-Item -ItemType Directory -Force -Path out
Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName } | javac -d out @-
```

### 2. Run the Interactive CLI
```bash
java -cp out com.library.Main
```

### 3. Run the Automated Test Suite
```bash
java -ea -cp out com.library.test.LibrarySystemTest
```

---

## Features
- **Catalog Management**: Add books and magazines, search by title/author/ID, view live copy availability.
- **Member Management**: Register Student (max 3 items, 14 days) and Faculty (max 6 items, 30 days) members.
- **Circulation Engine**: Issue items, return items, automatic due-date tracking, and overdue fine computation.
- **Pre-Seeded Demo Data**: Launches ready to test with sample books, magazines, and members.
