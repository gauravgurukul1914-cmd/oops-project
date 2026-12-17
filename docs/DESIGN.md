# Architecture & OOP Design Document

## 1. Layered Package Architecture

The codebase follows strict separation of concerns under `com.campus.esports`:

| Package | Responsibility |
| :--- | :--- |
| `model` | Core domain aggregates, entities, enums, `Exportable` contract, and invariant enforcement |
| `strategy` | Interchangeable `ScoringStrategy` and `BracketGenerator` algorithms |
| `factory` | `StrategyFactory` resolving strategies and generators dynamically from `TournamentFormat` |
| `repository` | Generic `Repository<T, ID>`, `AbstractJsonRepository<T>`, and thread-safe `JsonDataStore` |
| `service` | Application workflows (`TournamentService`, `ParticipantService`, `MatchService`, `DashboardService`) |
| `controller` | Thin `@RestController` endpoints delegating validation and execution to services |
| `dto` | Immutable Java `record` request/response contracts with Jakarta Validation constraints |
| `exception` | Domain-specific custom exceptions and `@RestControllerAdvice` (`GlobalExceptionHandler`) |
| `config` | Externalized storage properties (`StorageProperties`) and idempotent `DataSeeder` |

---

## 2. Four Pillars of Object-Oriented Programming

### Abstraction
- **`Participant`** abstracts common competitor attributes (`id`, `name`, `contactEmail`, `department`, `registeredAt`) and declares abstract behavioral contracts: `getParticipantType()`, `getRosterSize()`, and `validateEligibility()`.
- **`Match`** abstracts shared fixture metadata (`id`, `tournamentId`, `roundNumber`, `status`, `scheduledTime`, `winnerId`) and declares `calculatePoints(String participantId)`, `getMatchFormat()`, `involvesParticipant(String)`, and `getParticipantIds()`.
- **`ScoringStrategy`**, **`BracketGenerator`**, **`Exportable`**, and **`Repository<T, ID>`** define focused contracts decoupled from concrete implementations.

### Inheritance
- **`SoloPlayer extends Participant`**: adds individual attributes (`gamerTag`, `studentId`, `rankTier`) with `getRosterSize() == 1`.
- **`Squad extends Participant`**: adds team attributes (`teamTag`, `captainName`, `memberNames`, `maxSize`) with dynamic roster sizing (`2..12`).
- **`KnockoutMatch extends Match`**: head-to-head elimination series (`bestOf`, no ties allowed).
- **`LeagueMatch extends Match`**: round-robin fixtures (`drawAllowed`, 3/1/0 points).
- **`BattleRoyaleMatch extends Match`**: multi-entrant lobby tracking `placements` and `kills`.

### Polymorphism
- **Runtime Behavioral Dispatch:** `TournamentService` and `MatchService` operate on `Participant`, `Match`, `ScoringStrategy`, and `BracketGenerator` references without duplicating format-specific branches across controllers.
- **Polymorphic DTOs:** `RegisterParticipantRequest` is a Java `sealed interface` permitted by `RegisterSoloPlayerRequest` and `RegisterSquadRequest` records, routed cleanly via `@JsonTypeInfo`.
- **Polymorphic Persistence:** Jackson 3 `@JsonTypeInfo` + `@JsonSubTypes` serializes and restores concrete `Participant` and `Match` subtypes cleanly in `data/store.json`.

### Encapsulation
- All domain fields are `private` with validation inside constructors and `final` setters (preventing invalid states such as malformed emails, negative prize pools, even `bestOf` counts, or negative scores).
- Mutable collections (`Squad.memberNames`, `BattleRoyaleMatch.placements`, `BattleRoyaleMatch.kills`, `Tournament.participantIds`, `Tournament.matchIds`) are defensively copied on input and returned as unmodifiable views.
- API boundaries expose immutable Java `record` DTOs.

---

## 3. SOLID Principles Applied

- **Single Responsibility Principle (SRP):** Controllers handle only HTTP mapping and `@Valid` binding; services coordinate business rules; `JsonDataStore` manages locking and atomic disk persistence; strategies isolate tournament format algorithms.
- **Open/Closed Principle (OCP):** Supporting a new format (e.g., Swiss System) only requires adding a new `ScoringStrategy`, `BracketGenerator`, and registering it in `StrategyFactory` without modifying `TournamentController` or `TournamentService`.
- **Liskov Substitution Principle (LSP):** Every `Participant` subtype honors `validateEligibility()`, and every `Match` subtype honors `calculatePoints(participantId)` consistently so polymorphic loops behave predictably.
- **Interface Segregation Principle (ISP):** `Exportable`, `ScoringStrategy`, `BracketGenerator`, and `Repository<T, ID>` remain cohesive single-purpose contracts.
- **Dependency Inversion Principle (DIP):** Services depend on `ScoringStrategy`, `BracketGenerator`, and `Repository` abstractions injected by Spring DI.

---

## 4. Design Patterns & Thread-Safe Persistence

1. **Strategy Pattern:** `ScoringStrategy` (`KnockoutScoringStrategy`, `LeagueScoringStrategy`, `BattleRoyaleScoringStrategy`) and `BracketGenerator` (`SingleEliminationGenerator`, `RoundRobinGenerator`, `BattleRoyaleLobbyGenerator`).
2. **Factory Pattern:** `StrategyFactory` uses immutable `EnumMap<TournamentFormat, ...>` lookups to return the matching strategy and generator.
3. **Repository & Template Method Pattern:** `Repository<T, ID>` defines generic CRUD; `AbstractJsonRepository<T>` centralizes shared map/lock operations for concrete repositories.
4. **Thread-Safe Atomic File Storage:** `JsonDataStore` protects in-memory `ConcurrentHashMap` caches with a `ReentrantReadWriteLock` and writes snapshots via a temporary file followed by atomic `Files.move(..., REPLACE_EXISTING)` to `data/store.json`.
