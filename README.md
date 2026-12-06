# Zwei Bank — Refactored Bank Application (JavaFX)

[![CI](https://github.com/Mohamed31this/Software-Engineering---Refactoring-Project/actions/workflows/ci.yml/badge.svg)](https://github.com/Mohamed31this/Software-Engineering---Refactoring-Project/actions/workflows/ci.yml)

Refactoring of the open-source desktop application [thederickff/BankApplication](https://github.com/thederickff/BankApplication)
(MIT licence), done for the **Software Engineering** module at UM6P College of Computing.

The original Swing application mixed screens, business rules and SQL in the same generated windows.
This version keeps the same features but:

- replaces **Swing with JavaFX** (hand-written views and a CSS stylesheet);
- reorganises the code as a **layered architecture** (view → service → repository → database);
- applies the **SOLID** principles and **7 design patterns** (Singleton, Builder, Abstract Factory, Proxy,
  Template Method, Strategy, Observer);
- removes defects of the original (SQL injection, money stored as `double`, swallowed errors, …);
- is protected by **53 JUnit 5 tests** with a **coverage check**, a **GitHub Actions** pipeline and a **Dockerfile**.

## Features

| Who | Logs in with | Can do |
|-----|--------------|--------|
| Employee | username | search, create, edit and delete customers; search and create users; export any table (CSV or HTML) |
| Administrator | username | everything an employee can do, plus edit and delete users and create administrators |
| Customer | account number | deposit, withdraw (confirmed with the password), see the balance and the history, export the history |

Data is stored in an embedded H2 database; demo data is generated at the first start.

## Requirements

- **JDK 17** or later
- **Maven 3.9** or later (JavaFX, H2, JUnit and JaCoCo are downloaded automatically)
- Optional: **Docker**, to build and test without installing Java or Maven

## Setup and usage

```bash
git clone https://github.com/Mohamed31this/Software-Engineering---Refactoring-Project.git
cd Software-Engineering---Refactoring-Project

mvn javafx:run                 # start the application
```

Or build an executable jar and run it:

```bash
mvn package
java -jar target/BankApplication-2.0.0.jar
```

The H2 database is created in `~/.zweibank/`. Optional settings (with the jar):

```bash
java -Dbank.db.url="jdbc:h2:mem:demo;DB_CLOSE_DELAY=-1" -jar target/BankApplication-2.0.0.jar   # in-memory database
java -Dbank.seed=false -jar target/BankApplication-2.0.0.jar                                     # no demo data
```

### Default accounts

| Role | Login | Password |
|------|-------|----------|
| Administrator | `root` | `admin` |
| Demo employees | any username from *Records → Users* | `123456` |
| Demo customers | any account number from *Records → Customers* | `123456` |

## Tests and coverage

```bash
mvn test      # runs the 53 tests and writes the coverage report
mvn verify    # same, and fails if line coverage is below 80 %
```

- Unit tests of the services with hand-written in-memory repositories (test doubles) and a fixed clock
- Parameterized tests built from equivalence classes and boundary values (amounts, balance, permissions)
- One integration test of the JDBC repositories on an in-memory H2 database
- Coverage measured by **JaCoCo**: **81.8 %** of lines of the business, data and infrastructure code.
  The report is in `target/site/jacoco/index.html`. The JavaFX views are excluded (tested manually).

## Continuous integration (GitHub Actions)

The workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml) runs on every push and pull request to `main`:

1. **Build, test and check coverage**: `mvn -B verify` on JDK 17 (Ubuntu); publishes the coverage report
   and the executable jar as downloadable artifacts.
2. **Build and test inside Docker**: builds the Docker image, which runs the tests again in a container.

Results are visible in the [Actions tab](https://github.com/Mohamed31this/Software-Engineering---Refactoring-Project/actions)
and in the badge at the top of this page.

## Docker

```bash
docker build -t bank-application .     # compiles the project and runs the tests (fails if a test fails)
docker run --rm bank-application       # runs the tests again
```

The container gives a reproducible build and test environment. It does not run the user interface:
Zwei Bank is a JavaFX desktop application that needs a screen.

## Project structure

```
src/main/java/com/github/derickfelix/bankapplication/
  model/        immutable entities (Builder), enums Role, AccountType, OperationType
  database/     AppConfig (Singleton), ConnectionProvider, JdbcTemplate (PreparedStatement), schema, demo data
  repository/   interfaces (Repository, Searchable, ...) + RepositoryFactory (Abstract Factory) + jdbc/
  security/     PasswordHasher (SHA-256), Session
  service/      business rules; transaction/ (Template Method), event/ (Observer), SecuredUserService (Proxy)
  export/       ExportFormat (Strategy): CSV, HTML
  view/         JavaFX: Navigator, HomeView (Template Method), reusable SearchTablePane, dialogs
  AppContext    composition root (manual dependency injection)
src/test/java/...  53 JUnit 5 tests
```

## Team

- Mohammed Daldouli
- Hamza Chqaf

Supervised by Pr. Fahd Kalloubi — Software Engineering, UM6P College of Computing, 2026–2027.

## Licence

MIT, as the original project — see [LICENSE](LICENSE).
