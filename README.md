# Ticket Reservation Service

A Spring Boot API for looking up events and checking seat availability. The project explores how to prevent overselling when multiple customers try to reserve the last seat.

**Current status:** The API is read-only. It serves three predefined events from memory and recreates them on startup. Ticket reservations currently run only in [concurrency experiments](#concurrency-experiments) under `src/test`. The HTTP API cannot book or cancel tickets yet.

## Getting started

Use JDK 21 or a compatible newer JDK. The project targets Java 21 and has been tested locally with JDK 22. The Maven Wrapper downloads Maven and the required dependencies on the first build, so you’ll need internet access. You can run this version without a separate Maven installation, Docker or a database.

### Build and run

From the project root, build the executable JAR. The build also runs the automated tests.

**Windows (PowerShell)**

```powershell
.\mvnw.cmd clean package
```

**Linux or macOS**

```bash
./mvnw clean package
```

Start the server on either platform.

```sh
java -jar target/ticket-reservation-service-0.1.0-SNAPSHOT.jar
```

Open [http://localhost:8080/](http://localhost:8080/) to check that the server responds. You should see `Ticket Reservation Service is running.` Press Ctrl+C in the server terminal to stop it.

## API endpoints

The default base URL is `http://localhost:8080`.

| Method | Path | Successful response |
| --- | --- | --- |
| GET | `/` | `200 OK` with a plain-text startup message |
| GET | `/events/{id}` | `200 OK` with the event ID, name and available seat count as JSON |

### Look up an event

With the server running, open a second terminal. Use `curl.exe` in Windows PowerShell.

```sh
curl -i http://localhost:8080/events/1
```

The response has status `200 OK` and content type `application/json`.

```json
{
  "id": 1,
  "name": "Linkin Park",
  "availableSeats": 250
}
```

The sample event IDs are `1`, `2` and `3`. Spring MVC converts the path parameter to a Java `Long` before calling the controller.

| Request | Status | Reason |
| --- | --- | --- |
| `GET /events/hello` | `400 Bad Request` | The ID cannot be converted to a signed 64-bit integer. |
| `GET /events/42` | `404 Not Found` | No event has this ID. The response body is empty. |
| `GET /events/-1` | `404 Not Found` | A negative ID passes type conversion but matches no event. |
| `POST /events/1` | `405 Method Not Allowed` | The event endpoint does not support POST. |

## Architecture

```mermaid
flowchart TD
    Client[HTTP client] -->|"GET /events/{id}"| Controller[EventController]
    Controller -->|getEvent| Service[EventService]
    Service -->|findById| Repository[EventRepository interface]
    Memory[InMemoryEventRepository] -.->|implements| Repository
    Memory -->|looks up events by ID| Store[(In-memory map)]
    Controller -->|maps a matching Event to| DTO[EventResponse]
```

`EventService` depends on the `EventRepository` interface. Spring injects `InMemoryEventRepository` through the service constructor. A PostgreSQL implementation can later provide the same lookup operation without changing the controller or service.

The repository returns an `Optional<Event>`. When a match exists, `EventController` copies the public fields into an `EventResponse` and Jackson serializes it to JSON. An empty result becomes a `404` through `ResponseEntity.of()`. Keeping the response type separate lets the domain model gain internal fields without exposing them to clients.

## Technology stack

- Java 21, Spring Boot 4.2.1 and Spring MVC
- Embedded Apache Tomcat and Jackson
- Maven and the Maven Wrapper
- JUnit Jupiter, Spring Boot Test and MockMvc

## Testing

Run the tests without packaging the JAR. The tests run independently of any server listening on port 8080.

| Platform | Run tests | Run the full build and verification |
| --- | --- | --- |
| Windows PowerShell | `.\mvnw.cmd test` | `.\mvnw.cmd clean verify` |
| Linux or macOS | `./mvnw test` | `./mvnw clean verify` |

| Test class | Tests | What it checks |
| --- | ---: | --- |
| `TicketReservationApplicationTest` | 1 | Spring can load the application context and create the required beans. |
| `EventControllerTest` | 5 | MockMvc exercises routing, ID conversion, JSON responses and error statuses through the real service and in-memory repository. |
| `TicketInventoryTest` | 9 | Inventory initialization, invalid seat counts, exhaustion and independence between inventories. |
| `TicketInventoryConcurrencyTest` | 4 | Competing customers share one inventory without overselling or losing track of reservation outcomes. |

The 19 tests include 13 inventory experiments. MockMvc exercises Spring MVC without opening a network port. The curl request above checks the packaged application through the running HTTP server.

## Concurrency experiments

The code in [the concurrency test package](src/test/java/io/github/rt1811/ticketreservation/concurrency/) explores a race condition. If two customers each read a seat count of one before either updates it, both could conclude that they can book the last seat.

`TicketInventory` uses an `AtomicInteger` to store the remaining seats. Each attempt reads the count once and calls `compareAndSet` to decrement it only if the value still matches that reading. If another customer wins the race, the next attempt reads the updated count.

Each call makes at most five attempts to bound the work done under contention.

| Result | Meaning |
| --- | --- |
| `SUCCESS` | This customer claimed one seat. |
| `SOLD_OUT` | The customer observed zero remaining seats. |
| `RETRY_LIMIT_EXCEEDED` | All five updates lost a race. Seats may still be available. |

The tests use `CountDownLatch` to release competing workers together and wait for them to finish before checking the results. One scenario has 100 customers competing for a single seat. Exactly one must succeed. Across scenarios, the tests check that every customer receives an outcome, the seat count stays nonnegative and the inventory balances.

```text
successful reservations + remaining seats = initial seats
```

This approach coordinates threads sharing one inventory object. Separate JVMs each have their own memory, so three application instances could each believe they sold the same final seat. The next stage will move inventory updates into PostgreSQL transactions so every instance competes for the same stored inventory.

## Roadmap

- Run PostgreSQL locally with Docker Compose and manage schema changes with Flyway.
- Implement event lookup with JDBC and verify it against PostgreSQL using Testcontainers.
- Add transactional reservations and test competing requests for the last seat.
- Support cancellations and prevent duplicate bookings when clients retry requests.
