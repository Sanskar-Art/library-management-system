# Library Management System

A Java application demonstrating enterprise patterns: **DAO**, **Singleton**, **Factory**, **HikariCP connection pooling**, **multithreaded concurrent access**, and a **REST API** layer.

## Architecture

```
com.library
├── entity/          Book, Student, Transaction (plain POJOs)
├── dao/             BookDAO + BookDAOImpl, StudentDAO + StudentDAOImpl, ...
├── factory/         DAOFactory (returns DAO implementations)
├── pool/            ConnectionPoolManager (Singleton + HikariCP)
├── service/         LibraryService (business logic, thread-safe borrow/return)
├── api/             REST layer (Javalin + Jackson)
│   ├── controller/  BookController, StudentController, TransactionController
│   ├── dto/         Request/response records
│   └── exception/   GlobalExceptionHandler
├── exception/       BookNotAvailableException, ValidationException, ...
├── util/            ValidationUtil
├── Main.java        Console demo + ExecutorService concurrency demo
└── api/LibraryApiServer.java   REST API entry point
```

## Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.x

## Setup

1. **Create the database** — run the schema script:

   ```bash
   mysql -u root -p < sql/schema.sql
   ```

2. **Configure credentials** — edit `src/main/resources/db.properties`:

   ```properties
   db.url=jdbc:mysql://localhost:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   db.username=root
   db.password=YOUR_PASSWORD
   ```

3. **Build and run** (console demo):

   ```bash
   mvn clean package
   java -jar target/library-management-system-1.0.0.jar
   ```

   Or run directly:

   ```bash
   mvn exec:java -Dexec.mainClass="com.library.Main"
   ```

4. **Start the REST API server**:

   ```bash
   mvn exec:java -Dexec.mainClass="com.library.api.LibraryApiServer"
   ```

   Or without Maven:

   ```bash
   java -cp "target/classes;lib/*" com.library.api.LibraryApiServer
   ```

   Server runs at `http://localhost:8080` (change `server.port` in `application.properties`).

## REST API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/health` | Health check |
| GET | `/api/books` | List all books |
| GET | `/api/books/{id}` | Get book by ID |
| GET | `/api/books/search?q=Java` | Search books by title |
| POST | `/api/books` | Create a book |
| PUT | `/api/books/{id}` | Update a book |
| DELETE | `/api/books/{id}` | Delete a book |
| GET | `/api/students` | List all students |
| GET | `/api/students/{id}` | Get student by ID |
| POST | `/api/students` | Create a student |
| PUT | `/api/students/{id}` | Update a student |
| DELETE | `/api/students/{id}` | Delete a student |
| POST | `/api/transactions/borrow` | Borrow a book |
| POST | `/api/transactions/return` | Return a book |
| GET | `/api/students/{id}/transactions` | List student transactions |

### Example requests

```bash
# List books
curl http://localhost:8080/api/books

# Borrow a book
curl -X POST http://localhost:8080/api/transactions/borrow \
  -H "Content-Type: application/json" \
  -d "{\"bookId\": 1, \"studentId\": 1}"

# Create a book
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d "{\"isbn\": \"978-0135166307\", \"title\": \"Core Java\", \"author\": \"Horstmann\", \"totalCopies\": 2}"
```

### HTTP status codes

| Code | Meaning |
|------|---------|
| 200 | Success |
| 201 | Created |
| 400 | Validation error |
| 404 | Book or student not found |
| 409 | Book not available |
| 422 | Business rule violation (e.g. no active borrow to return) |
| 500 | Database / server error |

## Design Patterns Used

| Pattern    | Class                     | Purpose                                      |
|------------|---------------------------|----------------------------------------------|
| DAO        | `BookDAO` / `BookDAOImpl` | Separates DB logic from business logic       |
| Singleton  | `ConnectionPoolManager`   | One HikariCP pool instance app-wide          |
| Factory    | `DAOFactory`              | Returns the correct DAO implementation     |

## Concurrency

`LibraryService.borrowBook()` uses a `ReentrantLock` per book ID so two threads cannot decrement the last available copy simultaneously. `Main` spawns 5 threads via `ExecutorService` racing for a single-copy book — exactly one succeeds.

## Custom Exceptions

- `BookNotAvailableException` — no copies left or race lost
- `BookNotFoundException` / `StudentNotFoundException` — entity lookup failed
- `ValidationException` — invalid input
- `DataAccessException` — JDBC errors wrapped at the DAO layer
