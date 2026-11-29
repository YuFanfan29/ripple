# 0004. Access MySQL with MyBatis

- Status: Accepted
- Date: 2026-11-29

## Context

`content` is the system of record, and it keeps its data in MySQL ([ADR 0003](0003-data-and-messaging-stack.md)). Its Java code needs a way to run SQL and map the rows to Java objects.

The project wants to work with InnoDB specifics: clustered indexes, MVCC, gap locks, and replication lag. That works only if every query is visible. A reviewer should be able to read the exact SQL, run `EXPLAIN` on it, and see which locks it takes. The project also wants to use what large internet companies commonly run.

## Decision

`content` accesses MySQL through MyBatis, with the official Spring Boot starter.

- SQL lives in XML mapper files under `src/main/resources/mapper/`. Each XML file belongs to a Java interface with the same name, annotated with `@Mapper`.
- Columns in snake_case map to fields in camelCase, so `author_id` fills `authorId`.
- Times are `Instant` in Java and `DATETIME(6)` in MySQL. The JDBC connection converts times in UTC and sets the MySQL session time zone to UTC, so the JVM's time zone never matters. Tests run with the JVM in the Asia/Tokyo time zone to catch any conversion that uses it.
- Flyway manages the schema. MyBatis never creates or changes tables.

## Alternatives considered

- **Spring's `JdbcClient`.** Also plain SQL, and built into Spring, so it needs no extra library. It is less common in industry than MyBatis, and long SQL in Java strings is harder to read than SQL in mapper files.
- **Spring Data JPA (Hibernate).** The least code for simple queries. But the framework writes the SQL, which hides the queries and locks that this project wants to study, and it makes mistakes such as N+1 queries easy.
- **MyBatis-Plus.** A popular extension of MyBatis. It writes the SQL for common queries, which hides them for the same reason as JPA.
- **SQL in mapper annotations (`@Select`) instead of XML.** Shorter for one-line queries, but dynamic SQL is awkward in annotations, and mixing both styles makes queries harder to find.

## Consequences

- Every query is written by hand, so it is easy to review, explain, and tune. It also means more code than JPA.
- MyBatis reads the XML mappers at startup, but it finds a missing statement, a wrong column, or an SQL syntax error only when the query runs. Integration tests must run every mapper method against a real MySQL, using Testcontainers.
- The newest starter, 4.1.0, is built for Spring Boot 4.1, and `content` uses Spring Boot 4.2. The integration tests show that it works. When a starter for Spring Boot 4.2 is released, upgrade to it.
