# Library Management System (OOP Version)

Java console project demonstrating OOP concepts: inheritance, polymorphism, interfaces, lambdas, custom annotations, inner classes, and custom exceptions.

## Packages

- `com.library.model` — Book, Member, Librarian, Transaction, Person, Searchable, Borrowable
- `com.library.service` — LibraryService, AuditHelper
- `com.library.exception` — Domain-specific exceptions
- `com.library.annotation` — `@Auditable`

## Run

```powershell
cd "Library Management System"
$sources = Get-ChildItem -Path "src\main\java" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force -Path out | Out-Null
javac -d out $sources
java -cp out com.library.LibraryApp
```

## Requirements

- Java 8 or later
