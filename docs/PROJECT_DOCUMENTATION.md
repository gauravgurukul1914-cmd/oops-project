# Campus Esports Tournament Management System — Academic Project Documentation

## 1. Project Metadata

| Field | Details |
| :--- | :--- |
| **Project Title** | Campus Esports Tournament Management System (Java OOP Application) |
| **Student Name** | Gaurav Kumar |
| **Roll Number** | [YOUR ROLL NUMBER] |
| **Program & Institution** | B.Tech in Computer Engineering, National Institute of Advanced Manufacturing Technology (NIAMT), Hatia, Ranchi |
| **Course** | [COURSE NAME / CODE] |
| **Faculty / Guide** | [PROFESSOR NAME] |
| **GitHub Repository** | `https://github.com/gauravgurukul1914-cmd/oops-project` |
| **Submission Date** | December 2026 |

---

## 2. Executive Summary & Problem Statement

### Problem Statement
College and university esports clubs frequently manage inter-departmental gaming competitions using disconnected spreadsheets, ad-hoc chat polls, and manual bracket drawings. This approach leads to common operational failures:
- Duplicate registrations and broken team capacity limits.
- Inconsistent scoring formulas when switching across Knockout, Round-Robin League, and Battle Royale formats.
- Error-prone manual leaderboard updates and lack of persistent audit trails.
- Difficulty handling mixed competitor structures (solo entrants in 1v1 titles like EA FC alongside multi-player squads in tactical shooters or Battle Royale titles).

### Solution & Project Objectives
The **Campus Esports Tournament Management System** solves these challenges with a layered, object-oriented Java web application built on **Spring Boot 4.2.0** and an interactive dark-slate esports frontend. Key objectives achieved:
1. **Strict Object-Oriented Design:** Models competitors (`SoloPlayer`, `Squad`) and fixtures (`KnockoutMatch`, `LeagueMatch`, `BattleRoyaleMatch`) through abstract superclasses, polymorphic dispatch, and strict encapsulation.
2. **Extensible Design Patterns:** Eliminates format-specific `if/else` spaghetti via the **Strategy Pattern** (`ScoringStrategy`, `BracketGenerator`), **Factory Pattern** (`StrategyFactory`), and **Generic Repository Pattern** (`Repository<T, ID>`).
3. **Zero-Setup Thread-Safe Persistence:** Combines `ConcurrentHashMap` and `ReentrantReadWriteLock` with Jackson 3 `@JsonTypeInfo` polymorphic serialization to `data/store.json`, pre-seeded on startup via `DataSeeder`.
4. **Full Verification & Engineering Workflow:** Validated with 13 JUnit 5 + MockMvc tests, live HTTP E2E checks, complete academic/architecture documentation, and an incremental branch-and-Pull-Request GitHub workflow.

---

## 3. Technology Stack & Layered Architecture

### Technology Stack

| Layer | Technology / Version | Purpose |
| :--- | :--- | :--- |
| **Language & Runtime** | Java 21 LTS bytecode (`maven.compiler.release=21`) | Records, sealed interfaces, pattern-matching `switch`, strong typing |
| **Backend Framework** | Spring Boot `4.2.0` (`spring-boot-starter-webmvc`, `spring-boot-starter-validation`) | Embedded Tomcat 11 server, REST endpoints, Jakarta Bean Validation |
| **Build Tool** | Apache Maven Wrapper (`3.9.16`) | Reproducible zero-install builds via `mvnw` / `mvnw.cmd` |
| **Persistence** | Jackson 3 (`JsonMapper`) + `store.json` | Polymorphic JSON serialization (`@JsonTypeInfo` / `@JsonSubTypes`) |
| **Testing** | JUnit 5 (`spring-boot-starter-test`, `spring-boot-starter-webmvc-test`) | Unit tests, service workflow tests, and MockMvc REST integration tests |
| **Frontend UI** | Semantic HTML5, Modern CSS3, ES6 Vanilla JavaScript | Zero-build SPA served from `src/main/resources/static/` on port `8080` |

### Layered Package Architecture (`com.campus.esports`)

| Package | Role in Architecture | Key Classes |
| :--- | :--- | :--- |
| `model` | Core domain entities, enums, `Exportable` contract, invariant enforcement | `Participant`, `SoloPlayer`, `Squad`, `Match`, `KnockoutMatch`, `LeagueMatch`, `BattleRoyaleMatch`, `Tournament`, `Exportable` |
| `strategy` | Interchangeable tournament scheduling and scoring algorithms | `ScoringStrategy`, `KnockoutScoringStrategy`, `LeagueScoringStrategy`, `BattleRoyaleScoringStrategy`, `BracketGenerator`, `SingleEliminationGenerator`, `RoundRobinGenerator`, `BattleRoyaleLobbyGenerator` |
| `factory` | Central strategy/generator lookup factory | `StrategyFactory` |
| `repository` | Generic persistence contract and thread-safe JSON storage | `Repository<T, ID>`, `AbstractJsonRepository<T>`, `JsonDataStore`, `StoreSnapshot`, `JsonTournamentRepository`, `JsonParticipantRepository`, `JsonMatchRepository` |
| `dto` | Immutable Java `record` payloads and sealed polymorphic request types | `CreateTournamentRequest`, `RegisterParticipantRequest`, `RegisterSoloPlayerRequest`, `RegisterSquadRequest`, `MatchResponse`, `LeaderboardEntryResponse`, `ApiErrorResponse` |
| `service` | Business workflows, bracket progression, aggregation | `TournamentService`, `ParticipantService`, `MatchService`, `DashboardService` |
| `controller` | Thin HTTP controllers delegating strictly to services | `DashboardController`, `TournamentController`, `ParticipantController`, `MatchController` |
| `exception` | Domain exceptions and centralized JSON error handling | `GlobalExceptionHandler`, `ResourceNotFoundException`, `TournamentFullException`, `DuplicateRegistrationException`, `InvalidMatchResultException`, `InsufficientParticipantsException` |
| `config` | Externalized configuration and first-run sample data seeding | `StorageProperties`, `DataSeeder` |

---

## 4. Core Java OOP Concepts Mapping Table

| OOP Concept | Exact Classes & File Paths | Key Methods & Language Features Used |
| :--- | :--- | :--- |
| **Encapsulation** | `src/main/java/com/campus/esports/model/Tournament.java`<br>`src/main/java/com/campus/esports/model/Squad.java`<br>`src/main/java/com/campus/esports/model/BattleRoyaleMatch.java` | All fields `private`; constructor and `final` setter validation (`setContactEmail`, `setMaxParticipants`, `setPrizePool`); defensive copying in `getMemberNames()`, `getParticipantIds()`, `getMatchIds()`, `getPlacements()`, and `getKills()`. |
| **Abstraction** | `src/main/java/com/campus/esports/model/Participant.java`<br>`src/main/java/com/campus/esports/model/Match.java`<br>`src/main/java/com/campus/esports/strategy/ScoringStrategy.java`<br>`src/main/java/com/campus/esports/strategy/BracketGenerator.java` | Abstract classes declare shared state and abstract behavioral contracts (`getParticipantType()`, `getRosterSize()`, `validateEligibility()`, `calculatePoints(String)`, `getMatchFormat()`). |
| **Inheritance** | `SoloPlayer.java`, `Squad.java` (`extends Participant`)<br>`KnockoutMatch.java`, `LeagueMatch.java`, `BattleRoyaleMatch.java` (`extends Match`)<br>`AbstractJsonRepository.java` &rarr; concrete repositories | Subclasses inherit shared validation, IDs, and timestamps while specializing domain state (`gamerTag`/`studentId` vs `teamTag`/`memberNames`; `bestOf` vs `drawAllowed` vs `lobbyCode`/`placements`/`kills`). |
| **Polymorphism** | `Participant.java`, `Match.java`, `StrategyFactory.java`, `TournamentService.java`, `MatchService.java`, `ParticipantResponse.java`, `MatchResponse.java` | Runtime method dispatch on `calculatePoints()`, `computeStandings()`, and `generateSchedule()`; Java 21 pattern-matching `switch`; Jackson `@JsonTypeInfo` + `@JsonSubTypes` subtype binding. |
| **Interfaces** | `Exportable.java`, `ScoringStrategy.java`, `BracketGenerator.java`, `Repository.java`, `RegisterParticipantRequest.java` | `Tournament implements Exportable` (`exportSummary()`, `exportStructuredData()`); strategy/repository contracts decouple services from implementations. |
| **Generics** | `src/main/java/com/campus/esports/repository/Repository.java`<br>`AbstractJsonRepository.java`<br>`JsonDataStore.java` | Parameterized `Repository<T, ID>` and `AbstractJsonRepository<T>` eliminate CRUD boilerplate; generic lock helpers `<R> R read(Supplier<R>)` and `<R> R writeAndPersist(Supplier<R>)`. |
| **Exception Handling** | `src/main/java/com/campus/esports/exception/GlobalExceptionHandler.java` + 5 custom `RuntimeException` subclasses | Domain exceptions mapped cleanly via `@RestControllerAdvice` to HTTP `404`, `409`, and `400` `ApiErrorResponse` JSON payloads (`timestamp`, `status`, `error`, `message`). |
| **Records & Sealed Types** | `src/main/java/com/campus/esports/dto/*.java` (`RegisterParticipantRequest`, `CreateTournamentRequest`, `MatchResponse`, etc.) | Immutable Java `record` DTOs with Jakarta Validation; `sealed interface RegisterParticipantRequest permits RegisterSoloPlayerRequest, RegisterSquadRequest`. |

---

## 5. Design Patterns & SOLID Principles

### Design Patterns Implemented
1. **Strategy Pattern (`ScoringStrategy` & `BracketGenerator`):**
   - `KnockoutScoringStrategy` ranks competitors by bracket wins (`1` point per win) and deepest round reached.
   - `LeagueScoringStrategy` applies Win = `3`, Draw = `1`, Loss = `0` and resolves ties via score differential (`scored - conceded`), then total goals/rounds scored.
   - `BattleRoyaleScoringStrategy` combines tiered placement points (`12, 9, 7, 5, 4, 3, 2, 1` for ranks `1..8`) with `1` point per elimination, tie-broken by total kills and best placement.
   - `SingleEliminationGenerator` creates Round 1 brackets (with automatic top-seed byes for non-power-of-2 entrant counts), while `MatchService` automatically generates subsequent knockout rounds until a champion is crowned.
   - `RoundRobinGenerator` uses the circle rotation algorithm to pair every entrant once.
   - `BattleRoyaleLobbyGenerator` generates multi-game lobby fixtures (`BR-<CODE>-G1`, `BR-<CODE>-G2`) seeded with all participants.
2. **Factory Pattern (`StrategyFactory`):**
   - Uses immutable `EnumMap<TournamentFormat, ...>` dispatch tables so callers retrieve strategies cleanly via `getScoringStrategy(format)` and `getBracketGenerator(format)`.
3. **Repository & Template Method Pattern (`Repository<T, ID>`, `AbstractJsonRepository<T>`):**
   - Shared CRUD operations (`save`, `findById`, `findAll`, `existsById`, `deleteById`, `count`) reside in `AbstractJsonRepository<T>`, with concrete repositories supplying only their backing map inside `JsonDataStore`.
4. **Centralized Exception Handling (`GlobalExceptionHandler`):**
   - Intercepts `ResourceNotFoundException` (`404`), `TournamentFullException` & `DuplicateRegistrationException` (`409`), `InvalidMatchResultException` & `InsufficientParticipantsException` (`400`), plus Bean Validation errors (`MethodArgumentNotValidException`).

### SOLID Principles
- **Single Responsibility (SRP):** Controllers only bind HTTP/DTOs; services coordinate workflows; `JsonDataStore` manages locks and atomic persistence; strategies isolate format rules.
- **Open/Closed (OCP):** Adding a new tournament format requires adding a new `ScoringStrategy`/`BracketGenerator` and registering it in `StrategyFactory` without modifying `TournamentController` or `TournamentService`.
- **Liskov Substitution (LSP):** All `Participant` and `Match` subclasses honor parent behavioral invariants and can be substituted seamlessly across services and strategies.
- **Interface Segregation (ISP):** `Exportable`, `ScoringStrategy`, `BracketGenerator`, and `Repository<T, ID>` stay compact and single-purpose.
- **Dependency Inversion (DIP):** High-level services depend on `StrategyFactory`, `ScoringStrategy`, `BracketGenerator`, and repository abstractions rather than raw storage or concrete algorithms.

---

## 6. UML Class Diagram & Project Structure

### UML Class Diagram

```mermaid
classDiagram
    class Exportable {
        <<interface>>
        +exportSummary() String
        +exportStructuredData() Map~String, Object~
    }

    class Participant {
        <<abstract>>
        -String id
        -String name
        -String contactEmail
        -String department
        -Instant registeredAt
        +getParticipantType()* String
        +getRosterSize()* int
        +validateEligibility()* void
    }

    class SoloPlayer {
        -String gamerTag
        -String studentId
        -String rankTier
        +getParticipantType() String
        +getRosterSize() int
        +validateEligibility() void
    }

    class Squad {
        -String teamTag
        -String captainName
        -List~String~ memberNames
        -int maxSize
        +getParticipantType() String
        +getRosterSize() int
        +validateEligibility() void
    }

    class Match {
        <<abstract>>
        -String id
        -String tournamentId
        -int roundNumber
        -MatchStatus status
        -Instant scheduledTime
        -String winnerId
        +calculatePoints(String participantId)* int
        +getMatchFormat()* String
    }

    class KnockoutMatch {
        -String participantAId
        -String participantBId
        -int scoreA
        -int scoreB
        -int bestOf
        +recordResult(int scoreA, int scoreB) void
        +calculatePoints(String participantId) int
    }

    class LeagueMatch {
        -String participantAId
        -String participantBId
        -int scoreA
        -int scoreB
        -boolean drawAllowed
        +recordResult(int scoreA, int scoreB) void
        +calculatePoints(String participantId) int
    }

    class BattleRoyaleMatch {
        -String lobbyCode
        -Map~String, Integer~ placements
        -Map~String, Integer~ kills
        +recordResult(Map placements, Map kills) void
        +calculatePoints(String participantId) int
    }

    class Tournament {
        -String id
        -String title
        -String gameTitle
        -TournamentFormat formatType
        -int maxParticipants
        -TournamentStatus status
        -double registrationFee
        -double prizePool
        -List~String~ participantIds
        -List~String~ matchIds
        +enrollParticipant(String participantId) void
        +exportSummary() String
        +exportStructuredData() Map~String, Object~
    }

    class ScoringStrategy {
        <<interface>>
        +computeStandings(List~Match~, List~Participant~) Map~String, Integer~
    }

    class BracketGenerator {
        <<interface>>
        +generateSchedule(Tournament, List~Participant~) List~Match~
    }

    class StrategyFactory {
        +getScoringStrategy(TournamentFormat) ScoringStrategy
        +getBracketGenerator(TournamentFormat) BracketGenerator
    }

    class Repository~T, ID~ {
        <<interface>>
        +save(T entity) T
        +findById(ID id) Optional~T~
        +findAll() List~T~
        +deleteById(ID id) void
        +count() long
    }

    Participant <|-- SoloPlayer
    Participant <|-- Squad
    Match <|-- KnockoutMatch
    Match <|-- LeagueMatch
    Match <|-- BattleRoyaleMatch
    Exportable <|.. Tournament
    Tournament "1" o-- "*" Participant : enrolls
    Tournament "1" *-- "*" Match : schedules
    ScoringStrategy <|.. KnockoutScoringStrategy
    ScoringStrategy <|.. LeagueScoringStrategy
    ScoringStrategy <|.. BattleRoyaleScoringStrategy
    BracketGenerator <|.. SingleEliminationGenerator
    BracketGenerator <|.. RoundRobinGenerator
    BracketGenerator <|.. BattleRoyaleLobbyGenerator
    StrategyFactory --> ScoringStrategy : resolves
    StrategyFactory --> BracketGenerator : resolves
    Repository <|.. AbstractJsonRepository
```

### Project Directory Tree

```text
PRO/
├── .gitignore
├── .mvn/wrapper/maven-wrapper.properties
├── mvnw / mvnw.cmd
├── pom.xml
├── README.md
├── docs/
│   ├── DESIGN.md
│   ├── PROJECT_DOCUMENTATION.md
│   └── Campus_Esports_OOP_Project_Documentation.pdf
└── src/
    ├── main/
    │   ├── java/com/campus/esports/
    │   │   ├── CampusEsportsApplication.java
    │   │   ├── config/          (DataSeeder, StorageProperties)
    │   │   ├── controller/      (DashboardController, TournamentController, ParticipantController, MatchController)
    │   │   ├── dto/             (13 Java record DTOs + sealed RegisterParticipantRequest)
    │   │   ├── exception/       (5 custom exceptions + GlobalExceptionHandler)
    │   │   ├── factory/         (StrategyFactory)
    │   │   ├── model/           (Participant/Match hierarchies, Tournament, Exportable, enums)
    │   │   ├── repository/      (Repository<T, ID>, AbstractJsonRepository, JsonDataStore, StoreSnapshot, 3 repos)
    │   │   ├── service/         (DashboardService, TournamentService, ParticipantService, MatchService)
    │   │   └── strategy/        (ScoringStrategy & BracketGenerator interfaces + 6 implementations)
    │   └── resources/
    │       ├── application.properties
    │       └── static/          (index.html, css/styles.css, js/api.js, js/ui.js, js/app.js)
    └── test/java/com/campus/esports/
        ├── controller/ApiIntegrationTest.java
        ├── model/DomainValidationTest.java
        ├── service/TournamentServiceTest.java
        └── strategy/ScoringAndBracketStrategyTest.java
```

---

## 7. Functional Modules & REST API Reference

### UI Modules (`src/main/resources/static/`)
1. **Command Center Dashboard:** Live KPI cards (Active Tournaments, Registered Competitors, Matches Completed, Total Prize Pool) and quick-action navigation.
2. **Tournament Manager:** Filter by status/format, create tournaments, enroll competitors, one-click polymorphic bracket generation, live standings tab, `Exportable` report modal (with `.json` download), archive/delete controls.
3. **Competitor Registry:** Dynamic registration form switching between `SoloPlayer` (`gamerTag`, `studentId`, `rankTier`) and `Squad` (`teamTag`, `captainName`, `maxSize`, `memberNames`), plus filterable directory.
4. **Match Arena:** Filterable matches across tournaments with an adaptive Result Recording modal tailored to `KNOCKOUT`, `LEAGUE`, or `BATTLE_ROYALE` inputs.
5. **OOP Architecture Explorer:** Live runtime counts (`SoloPlayer` vs `Squad`, `KnockoutMatch` vs `LeagueMatch` vs `BattleRoyaleMatch`), active factory beans, and OOP mapping matrix for viva demonstrations.

### REST API Endpoints (`18` Endpoints Across `4` Controllers)

| Controller | Method | Endpoint | Purpose |
| :--- | :--- | :--- | :--- |
| `DashboardController` | `GET` | `/api/dashboard` | Live dashboard KPI counts and prize pool totals |
| `DashboardController` | `GET` | `/api/architecture` | Live polymorphic runtime counts & strategy metrics |
| `TournamentController` | `GET` | `/api/tournaments` | List tournaments (optional `?status=` and `?format=`) |
| `TournamentController` | `POST` | `/api/tournaments` | Create a new tournament (`201 Created`) |
| `TournamentController` | `GET` | `/api/tournaments/{id}` | Retrieve tournament details, roster, matches, and standings |
| `TournamentController` | `PATCH` | `/api/tournaments/{id}/status` | Update tournament lifecycle status (e.g., `ARCHIVED`) |
| `TournamentController` | `DELETE` | `/api/tournaments/{id}` | Delete tournament and cascade-remove its matches (`204`) |
| `TournamentController` | `POST` | `/api/tournaments/{id}/enroll` | Enroll an eligible participant with capacity/duplicate checks |
| `TournamentController` | `POST` | `/api/tournaments/{id}/schedule` | Generate polymorphic bracket/schedule via `BracketGenerator` |
| `TournamentController` | `GET` | `/api/tournaments/{id}/standings` | Compute live ordered standings via `ScoringStrategy` |
| `TournamentController` | `GET` | `/api/tournaments/{id}/export` | Export summary & structured data via `Exportable` |
| `ParticipantController` | `GET` | `/api/participants` | List competitors (optional `?type=SOLO` or `SQUAD`) |
| `ParticipantController` | `POST` | `/api/participants` | Register `SoloPlayer` or `Squad` polymorphically (`201 Created`) |
| `ParticipantController` | `GET` | `/api/participants/{id}` | Retrieve participant details by ID |
| `ParticipantController` | `DELETE` | `/api/participants/{id}` | Delete participant and clean up open tournament enrollments (`204`) |
| `MatchController` | `GET` | `/api/matches` | List matches (optional `?tournamentId=` and `?status=`) |
| `MatchController` | `GET` | `/api/matches/{id}` | Retrieve match details by ID |
| `MatchController` | `POST` | `/api/matches/{id}/result` | Submit match result and trigger knockout round/completion updates |

---

## 8. Persistence & Sample Data Seeding

- **Thread-Safe Storage (`JsonDataStore`):** Maintains `ConcurrentHashMap` in-memory indexes guarded by a `ReentrantReadWriteLock`. Reads run concurrently under `readLock()`; mutations execute inside `writeAndPersist(...)`, serialize `StoreSnapshot` with Jackson 3 `JsonMapper` (`SerializationFeature.INDENT_OUTPUT`), write to a temporary file, and atomically replace `data/store.json` via `Files.move(..., REPLACE_EXISTING)`.
- **Polymorphic Typing:** `Participant` uses `@JsonTypeInfo(property = "type")` (`SOLO`, `SQUAD`) and `Match` uses `@JsonTypeInfo(property = "matchType")` (`KNOCKOUT`, `LEAGUE`, `BATTLE_ROYALE`), preserving exact Java subclass types across restarts.
- **First-Run Seeding (`DataSeeder`):** Runs only when `dataStore.isEmpty()` is `true`, seeding:
  - **6 Squads:** Nova Vanguard (`NVG`), CyberTitans (`CYB`), Apex Phantoms (`APX`), Quantum Surge (`QSG`), Shadow Wolves (`SHW`), Crimson Horizon (`CRH`).
  - **6 Solo Players:** Vikram Menon (`VikStrike`), Zoya Khan (`ZoyaKicks`), Devansh Patel (`DevGoal`), Meera Krishnan (`MeeraFC`), Arjun Rao (`ArjunGG`), Tanya Joshi (`TanyaAce`).
  - **4 Tournaments & 11 Matches:** *Campus Valorant Masters* (`KNOCKOUT`), *Inter-Dept EA FC League* (`LEAGUE`), *Apex Campus Royale Cup* (`BATTLE_ROYALE`), and *Freshers CS2 Open Cup* (`REGISTRATION_OPEN`).

---

## 9. Testing & Verification Results

### Automated JUnit 5 & MockMvc Suite (`.\mvnw.cmd -o clean test`)
All **13 tests** across **4 test classes** compiled and passed with **0 failures, 0 errors, and 0 skipped tests**:

| Test Class | Tests | Scope Covered |
| :--- | :---: | :--- |
| `DomainValidationTest` | 5 | Defensive copying on `Squad` & `Tournament`; `DuplicateRegistrationException` & `TournamentFullException`; `InvalidMatchResultException` on negative/tied/duplicate scores; constructor validation; `JsonDataStore` `@TempDir` polymorphic reload |
| `ScoringAndBracketStrategyTest` | 5 | `StrategyFactory` resolution; `KnockoutScoringStrategy` ranking; `LeagueScoringStrategy` 3/1/0 scoring + differential tie-breaker; `BattleRoyaleScoringStrategy` placement + kill accumulation; `SingleEliminationGenerator` (including byes), `RoundRobinGenerator`, `BattleRoyaleLobbyGenerator`, and `InsufficientParticipantsException` |
| `TournamentServiceTest` | 1 | Full Knockout lifecycle: squad registration, duplicate/capacity enforcement, Round 1 generation, automatic Round 2 Final creation, `COMPLETED` transition, standings, and `Exportable` output |
| `ApiIntegrationTest` | 2 | Full Spring Boot `@SpringBootTest` + `@AutoConfigureMockMvc` with `@TempDir` storage: `/api/dashboard`, `/api/architecture`, tournament creation, insufficient participants (`400`), duplicate/full conflict (`409`), negative score (`400`), match scoring, standings, export, and missing resource (`404`) |

### Live Runtime & E2E HTTP Verification
- Launched the application on `http://localhost:8080` (`CampusEsportsApplication` started in `1.841 s` on Tomcat `11.0.27`).
- Verified `200 OK` on static assets (`/`, `/css/styles.css`, `/js/app.js`, `/js/api.js`, `/js/ui.js`) and tested an end-to-end tournament flow (`POST /api/participants` &rarr; `POST /api/tournaments` &rarr; `POST /enroll` &rarr; `POST /schedule` &rarr; `POST /result` &rarr; `GET /standings` &rarr; `GET /api/architecture`).
- Verified `data/store.json` serialization and stopped the server cleanly.

---

## 10. GitHub Version Control & Collaborative Workflow Log

All deliverables were committed incrementally onto `main` and four feature/documentation Pull Requests (`https://github.com/gauravgurukul1914-cmd/oops-project`):

| PR / Commit | Branch | Scope | Status |
| :--- | :--- | :--- | :--- |
| Base (`5a3cd5f`) | `main` | Spring Boot `pom.xml`, `.gitignore`, Maven Wrapper (`mvnw`, `mvnw.cmd`), `application.properties`, `CampusEsportsApplication` (7 files) | Merged / Pushed |
| **PR #1** (`9114883`) | `feat/oop-domain-and-strategies` | `model`, `exception`, `strategy`, and `factory` packages (27 files) | **MERGED** |
| **PR #2** (`7b6f8b4`) | `feat/persistence-and-rest-api` | `config`, `repository`, `dto`, `service`, and `controller` packages (33 files) | **MERGED** |
| **PR #3** (`6534ba5`) | `feat/esports-frontend-ui` | Responsive dark esports UI (`index.html`, `styles.css`, `api.js`, `ui.js`, `app.js`) (5 files) | **MERGED** |
| **PR #4** (`01cda2d`) | `docs/tests-and-documentation` | JUnit 5/MockMvc test suite, `docs/DESIGN.md`, and `README.md` (6 files) | **MERGED** |

---

## 11. Setup, Build & Run Guide

### Prerequisites
- Java 21+ JDK (verified on Java `26.0.2.1` compiling to `--release 21` bytecode).
- No global Maven installation needed — the included **Maven Wrapper** automatically provisions Apache Maven `3.9.16`.

### Run Automated Tests
```powershell
.\mvnw.cmd clean test
```

### Start the Web Application
```powershell
.\mvnw.cmd spring-boot:run
```
Open **http://localhost:8080** in any modern browser. Pre-seeded campus tournaments, squads, solo players, and matches load automatically into `data/store.json`.

---

## 12. Conclusion & Future Scope

### Conclusion
The **Campus Esports Tournament Management System** demonstrates clean application of Object-Oriented Programming principles—Abstraction, Inheritance, Polymorphism, Encapsulation, Generics, and structured Exception Handling—inside a modern Spring Boot web architecture. Every requirement from bracket generation to polymorphic persistence and interactive match scoring works end-to-end with verified unit and integration tests.

### Future Scope
- **Swiss & Double-Elimination Brackets:** Add `SwissBracketGenerator` and `DoubleEliminationGenerator` implementations registered via `StrategyFactory` without modifying existing services.
- **Role-Based Campus Auth (Spring Security):** Authenticate student captains and tournament admins using campus OAuth2/SSO credentials.
- **Live WebSocket Scoreboards:** Stream real-time match score updates to spectator screens via Spring WebSocket / STOMP.
- **Relational Database Profile:** Add a JPA/PostgreSQL repository profile alongside the zero-setup `JsonDataStore` for multi-campus deployments.
