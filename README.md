# Campus Esports Tournament Management System

A production-clean Java 21 / Spring Boot 4.2.0 Object-Oriented Programming (OOP) web application for managing campus esports tournaments, player/squad registrations, automated brackets, match scoring, and live strategy-computed leaderboards.

> **Project Documentation:**
> - **Academic Project Report (Markdown):** [docs/PROJECT_DOCUMENTATION.md](docs/PROJECT_DOCUMENTATION.md)
> - **Print-Ready Report (PDF):** [docs/Campus_Esports_OOP_Project_Documentation.pdf](docs/Campus_Esports_OOP_Project_Documentation.pdf)
> - **Architecture & SOLID Design Deep Dive:** [docs/DESIGN.md](docs/DESIGN.md)

---

## Key Features

- **Command Center Dashboard:** Live KPI cards (Active Tournaments, Registered Players/Squads, Completed Matches, Total Prize Pool) with quick actions.
- **Tournament Manager:** Create, filter (by format & status), archive, delete, and export tournaments (`KNOCKOUT`, `LEAGUE`, `BATTLE_ROYALE`).
- **Polymorphic Competitor Registry:** Register individual `SoloPlayer`s or multi-member `Squad`s with live capacity (`TournamentFullException`) and duplicate (`DuplicateRegistrationException`) checks.
- **Automated Schedule & Bracket Generation:** One-click polymorphic schedule creation via `StrategyFactory` + `BracketGenerator` (including automatic Knockout round progression to the Grand Final).
- **Adaptive Match Scoring:** Interactive scoring modal adapting fields for Knockout (no draws), League (3/1/0 points), or Battle Royale (unique lobby placements + kills).
- **Live Strategy Leaderboard:** Real-time standings computed polymorphically by `ScoringStrategy`.
- **OOP Architecture Explorer:** Live runtime counts of polymorphic subtypes (`SoloPlayer` vs `Squad`, `KnockoutMatch` vs `LeagueMatch` vs `BattleRoyaleMatch`) and strategy dispatch details for live demos.
- **Zero-Setup Persistence:** Thread-safe in-memory + JSON file store (`data/store.json`) with Jackson polymorphic typing (`@JsonTypeInfo`) and automatic first-run seeding via `DataSeeder`.

---

## UML Class Diagram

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
    StrategyFactory --> ScoringStrategy : creates
    StrategyFactory --> BracketGenerator : creates
    Repository <|.. AbstractJsonRepository
```

---

## OOP Concepts Mapping Table

| OOP Pillar / Concept | Exact Implementation Files |
| :--- | :--- |
| **Abstraction** | `src/main/java/com/campus/esports/model/Participant.java`, `src/main/java/com/campus/esports/model/Match.java`, `src/main/java/com/campus/esports/strategy/ScoringStrategy.java`, `src/main/java/com/campus/esports/strategy/BracketGenerator.java` |
| **Inheritance** | `src/main/java/com/campus/esports/model/SoloPlayer.java`, `Squad.java` (`extends Participant`); `KnockoutMatch.java`, `LeagueMatch.java`, `BattleRoyaleMatch.java` (`extends Match`); `src/main/java/com/campus/esports/repository/AbstractJsonRepository.java` |
| **Polymorphism** | `@JsonTypeInfo` subtypes in `Participant.java` & `Match.java`; `RegisterParticipantRequest.java` sealed DTO interface; `ScoringStrategy` & `BracketGenerator` implementations; `src/main/java/com/campus/esports/factory/StrategyFactory.java` |
| **Encapsulation** | Private fields, constructor/setter validation & defensive copying in `Tournament.java`, `Squad.java`, `BattleRoyaleMatch.java`; immutable Java `record` DTOs in `src/main/java/com/campus/esports/dto/` |
| **Interfaces** | `src/main/java/com/campus/esports/model/Exportable.java`, `ScoringStrategy.java`, `BracketGenerator.java`, `src/main/java/com/campus/esports/repository/Repository.java`, `RegisterParticipantRequest.java` |
| **Generics** | `src/main/java/com/campus/esports/repository/Repository.java` (`Repository<T, ID>`), `AbstractJsonRepository.java` (`AbstractJsonRepository<T>`), `JsonDataStore.java` (`<R> R read(...)`, `<R> R writeAndPersist(...)`) |
| **Exception Handling** | `ResourceNotFoundException.java`, `TournamentFullException.java`, `DuplicateRegistrationException.java`, `InvalidMatchResultException.java`, `InsufficientParticipantsException.java`, `GlobalExceptionHandler.java` |

---

## REST API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/dashboard` | Live KPI metrics summary |
| `GET` | `/api/architecture` | Live polymorphic OOP metrics for the Explorer tab |
| `GET` | `/api/tournaments` | List tournaments (optional `?status=` and `?format=` filters) |
| `POST` | `/api/tournaments` | Create a new tournament |
| `GET` | `/api/tournaments/{id}` | Get tournament details, roster, matches, and standings |
| `PATCH` | `/api/tournaments/{id}/status` | Transition tournament status (e.g., `ARCHIVED`) |
| `DELETE` | `/api/tournaments/{id}` | Delete a tournament and its matches |
| `POST` | `/api/tournaments/{id}/enroll` | Enroll an eligible `SoloPlayer` or `Squad` |
| `POST` | `/api/tournaments/{id}/schedule` | Generate bracket/schedule polymorphically via `BracketGenerator` |
| `GET` | `/api/tournaments/{id}/standings` | Compute live standings via `ScoringStrategy` |
| `GET` | `/api/tournaments/{id}/export` | Export formatted summary & JSON via `Exportable` |
| `GET` | `/api/participants` | List competitors (optional `?type=SOLO` or `SQUAD`) |
| `POST` | `/api/participants` | Register a `SoloPlayer` or `Squad` polymorphically |
| `GET` | `/api/participants/{id}` | Get competitor by ID |
| `DELETE` | `/api/participants/{id}` | Remove a competitor |
| `GET` | `/api/matches` | List matches (optional `?tournamentId=` and `?status=`) |
| `GET` | `/api/matches/{id}` | Get match details |
| `POST` | `/api/matches/{id}/result` | Submit match result (Knockout, League, or Battle Royale) |

---

## Setup, Test & Run Commands

This repository includes the **Apache Maven Wrapper** (`mvnw` / `mvnw.cmd`), so no global Maven installation is required (if `mvn` is installed globally, `mvn` works interchangeably).

### 1. Run Unit & Integration Tests

```powershell
.\mvnw.cmd clean test
```
*(Or with global Maven: `mvn clean test`)*

### 2. Start the Web Application

```powershell
.\mvnw.cmd spring-boot:run
```
*(Or with global Maven: `mvn spring-boot:run`)*

Then open **http://localhost:8080** in your browser. Pre-seeded campus tournaments, squads, solo players, and matches are automatically stored in `data/store.json` on initial launch.

---

## Design Deep Dive

See [docs/DESIGN.md](docs/DESIGN.md) for detailed coverage of SOLID principles, Strategy/Factory dispatch, defensive copying, and thread-safe JSON persistence.
