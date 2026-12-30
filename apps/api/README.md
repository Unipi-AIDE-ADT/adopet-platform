# Adopet API

The Spring Boot backend of Adopet. It exposes the REST API used by the adopter and admin web apps.

## Responsibilities

- **Accounts and security:** registration, sign-in with JWT (access and refresh tokens in HttpOnly cookies), sign-in protection, and role-based access (adopter, shelter staff, super admin).
- **Adopter features:** match % and ranked match lists, nearby animals, saved animals and comparison, applications and their tracking.
- **Shelter features:** animal records with medical history and stays, application review with fit checks and review locks, approvals, and the shelter dashboard.
- **Analytics:** MongoDB aggregations for adoptions, length of stay, outcomes and approval rates, cached in Redis.
- **Recommendations:** Neo4j queries for "Also liked", "For you" and overlooked animals.
- **Consistency:** MongoDB is the main copy of the data; every change the graph or caches depend on is also written to Neo4j or invalidated in Redis.

## Code organization

Layered architecture: `controller` → `service` → `repository` → database.

- **controller:** REST endpoints, grouped into public, `staff/` and `admin/`.
- **service:** business logic; interfaces, with implementations in `service/impl` and business exceptions in `service/exception`.
- **repository:** data access. Spring Data repositories for MongoDB (`repository/mongodb`) and Neo4j (`repository/neo4j`); Redis (`repository/redis`), MinIO photos (`repository/storage`) and the breed list.
- **model:** documents, the classes embedded in them (`model/embedded`), enums (`model/enums`) and Neo4j nodes and relationships (`model/graph`).
- **dto / mapper:** request and response objects, and the conversion between them and the model.
- **sync, config, security, util:** Neo4j outbox, framework setup, signed-in user, helpers.

## Folder structure

```
apps/api/
├── pom.xml                          Spring Boot, MongoDB, Neo4j, Redis, Security (JWT), springdoc, MinIO
└── src/
    ├── main/
    │   ├── java/org/unipi/adopet/
    │   │   ├── AdopetApplication.java
    │   │   │
    │   │   ├── controller/                      REST endpoints (/api/v1/...)
    │   │   │   ├── AuthController.java          register, sign in, refresh, sign out, me
    │   │   │   ├── ProfileController.java       adopter's home profile and preferences
    │   │   │   ├── FavoriteController.java      saved animals, compare
    │   │   │   ├── MatchController.java         ranked match list
    │   │   │   ├── RecommendationController.java   For you, Also liked
    │   │   │   ├── AnimalController.java        public search, profile, nearby
    │   │   │   ├── ShelterController.java
    │   │   │   ├── BreedController.java
    │   │   │   ├── AdopterApplicationController.java   submit, track, withdraw
    │   │   │   ├── GlobalExceptionHandler.java  errors as Problem Details
    │   │   │   ├── staff/                       /api/v1/staff/... (shelter admin)
    │   │   │   │   ├── StaffAnimalController.java       animals, medical records, stays, photos
    │   │   │   │   ├── StaffApplicationController.java  review queue, fit checks, decision
    │   │   │   │   ├── DashboardController.java         dashboard, overlooked animals
    │   │   │   │   └── StaffAnalyticsController.java
    │   │   │   └── admin/                       /api/v1/admin/... (super admin)
    │   │   │       ├── UserAdminController.java
    │   │   │       ├── ShelterAdminController.java
    │   │   │       └── AdminAnalyticsController.java
    │   │   │
    │   │   ├── service/                         business logic (interfaces)
    │   │   │   ├── AuthService, UserService, FavoriteService, ShelterService,
    │   │   │   │   AnimalService, ApplicationService,
    │   │   │   │   ReviewService, MatchService, RecommendationService,
    │   │   │   │   DashboardService, AnalyticsService
    │   │   │   ├── impl/                        one ...ServiceImpl per interface
    │   │   │   │   ├── MatchScoreCalculator.java    match % logic used by MatchServiceImpl
    │   │   │   │   └── FitCheckCalculator.java      requirement checks used by ReviewServiceImpl
    │   │   │   └── exception/
    │   │   │       ├── BusinessException.java   parent of the three below
    │   │   │       ├── NotFoundException.java   404
    │   │   │       ├── ConflictException.java   409
    │   │   │       └── ForbiddenException.java  403
    │   │   │
    │   │   ├── repository/                      data access
    │   │   │   ├── mongodb/                     Spring Data MongoDB
    │   │   │   │   ├── UserRepository.java
    │   │   │   │   ├── ShelterRepository.java
    │   │   │   │   ├── AnimalRepository.java
    │   │   │   │   ├── AnimalRepositoryCustom.java       search with filters, $geoNear
    │   │   │   │   ├── AnimalRepositoryCustomImpl.java
    │   │   │   │   ├── ApplicationRepository.java
    │   │   │   │   └── AnalyticsRepository.java          aggregation pipelines
    │   │   │   ├── neo4j/                       Spring Data Neo4j
    │   │   │   │   └── AnimalNodeRepository.java         Also liked, For you, Overlooked
    │   │   │   ├── redis/                       key-value data with lifetimes
    │   │   │   │   ├── RedisKeys.java           every key pattern and lifetime
    │   │   │   │   ├── LoginAttemptStore.java   login:fail:{email}
    │   │   │   │   ├── RefreshTokenStore.java   refresh:{tokenHash}
    │   │   │   │   ├── MatchListStore.java      match:{userId}
    │   │   │   │   ├── RecommendationCache.java rec:{userId}
    │   │   │   │   ├── DashboardCache.java      dash:{shelterId}
    │   │   │   │   ├── AnalyticsCache.java      analytics:{scope}:{report}
    │   │   │   │   └── ReviewLockStore.java     lock:app:{applicationId}
    │   │   │   ├── storage/
    │   │   │   │   └── PhotoStorage.java        animal photos in MinIO
    │   │   │   └── BreedCatalog.java            breeds loaded from data/breeds.json
    │   │   │
    │   │   ├── model/
    │   │   │   ├── User.java                    "users": adopters, staff and admins, told apart by role
    │   │   │   ├── Shelter.java                 "shelters"
    │   │   │   ├── Animal.java                  "animals"
    │   │   │   ├── Application.java             "applications"
    │   │   │   ├── Breed.java                   reference data, not a collection
    │   │   │   ├── GraphOutboxEntry.java        "graph_outbox"
    │   │   │   ├── embedded/                    stored inside the documents above
    │   │   │   │   ├── AdopterProfile.java      in User (adopters)
    │   │   │   │   ├── Preferences.java         in User (adopters)
    │   │   │   │   ├── Stay.java                in Animal
    │   │   │   │   ├── MedicalRecord.java       in Animal
    │   │   │   │   ├── CareRequirements.java    in Animal
    │   │   │   │   └── StatusChange.java        in Application
    │   │   │   ├── enums/
    │   │   │   │   ├── Role, Species, Size, Trait, AnimalStatus,
    │   │   │   │   │   ApplicationStatus, GraphOutboxType
    │   │   │   └── graph/                       Neo4j nodes and relationships
    │   │   │       ├── AdopterNode.java
    │   │   │       ├── AnimalNode.java
    │   │   │       ├── TraitNode.java
    │   │   │       ├── BreedNode.java
    │   │   │       └── AdoptedRelationship.java     ADOPTED {date}
    │   │   │
    │   │   ├── dto/
    │   │   │   ├── request/                     bodies the API receives (RegisterRequest, AnimalRequest, ...)
    │   │   │   └── response/                    bodies the API returns (AnimalSummaryResponse, PageResponse, ...)
    │   │   ├── mapper/                          model ↔ DTO (User, Animal, Shelter, Application)
    │   │   │
    │   │   ├── sync/                            keeps Neo4j in step with MongoDB
    │   │   │   ├── GraphOutboxWriter.java       adds an outbox entry in the MongoDB transaction
    │   │   │   ├── GraphOutboxProcessor.java    applies pending entries to Neo4j
    │   │   │   └── GraphSchemaInitializer.java  constraints, Trait and Breed nodes at startup
    │   │   │
    │   │   ├── config/                          MongoDB, Neo4j, MinIO, security, OpenAPI
    │   │   ├── security/
    │   │   │   ├── AuthenticatedUser.java       the signed-in user, as stored in the access token
    │   │   │   ├── CurrentUser.java             injects it into controller methods
    │   │   │   ├── JwtService.java              creates and checks access tokens
    │   │   │   ├── JwtCookieFilter.java         signs the user in for each request
    │   │   │   ├── AuthCookies.java             writes the two sign-in cookies
    │   │   │   └── SignInResult.java            the user and both tokens, from service to controller
    │   │   └── util/
    │   │       ├── ApiPaths.java                /api/v1, /api/v1/staff, /api/v1/admin
    │   │       └── DateUtils.java               ages, lengths of stay
    │   │
    │   └── resources/
    │       ├── application.yml                  shared settings, secrets from environment variables
    │       ├── application-dev.yml              local Docker databases
    │       ├── application-prod.yml             deployed servers
    │       ├── logback-spring.xml               logging
    │       └── data/
    │           └── breeds.json                  produced by the data pipeline
    │
    └── test/java/org/unipi/adopet/
        └── AdopetApplicationTests.java
```

## Tests

Many tests use real databases. The `test` profile (`src/test/resources/application-test.yml`) connects them to temporary containers, defined in [`infra/test`](../../infra/test/docker-compose.yml). GitHub Actions runs all tests this way on every pull request.

To run them the same way on your machine, stop the local databases first (they use the same ports). In the main folder:

```powershell
docker compose -f infra/test/docker-compose.yml up -d --wait
docker compose -f infra/test/docker-compose.yml exec -T -e MONGO_DATABASE=adopet_test mongo mongosh --quiet /scripts/schema.js
cd apps/api
$env:SPRING_PROFILES_ACTIVE = "test"
.\mvnw.cmd verify
Remove-Item Env:SPRING_PROFILES_ACTIVE
cd ../..
docker compose -f infra/test/docker-compose.yml down
```

## Business modeling

- **Aggregates as documents:** each MongoDB document holds the data that changes together (an animal with its stays and medical records, an application with its household copy and status history).
- **Inheritance:** `User` is abstract, with `Adopter`, `ShelterAdmin` and `SuperAdmin`, all stored in the `users` collection.
- **Anemic model:** model classes hold data; rules live in the services.
- **Read models:** MongoDB is the main copy; Neo4j and Redis are kept up to date from it (transactional outbox for Neo4j, cache invalidation for Redis).

## Tech stack

- Java, Spring Boot
- Spring Data MongoDB, Spring Data Neo4j, Spring Data Redis
- MinIO client for animal photos
- OpenAPI (Swagger) for API documentation
