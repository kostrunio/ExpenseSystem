# ExpenseSystem

Expense tracking web app built with Spring Boot 4 and Vaadin Flow 25 (Java 21, PostgreSQL).

Production: https://new-expensesystem.herokuapp.com/

## Requirements

- Java 21
- Maven
- PostgreSQL with an existing `expensesystem` schema (Hibernate does not create tables)

## Configuration

| Variable | Default |
|---|---|
| `JDBC_DATABASE_URL` | `jdbc:postgresql://localhost:5432/expensesystem` |
| `PORT` | `8080` |

## Run

```bash
mvn spring-boot:run
```

Open http://localhost:8080/.

## Build

```bash
mvn clean package
```

This produces `target/expensesystem.war`, which you can run with `java -jar target/expensesystem.war`.
