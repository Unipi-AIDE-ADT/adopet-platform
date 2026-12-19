# Adopet API

The Spring Boot backend of Adopet. It exposes the REST API used by the adopter and admin web apps, and it is the only component that reads and writes the databases.

## Responsibilities

- **Accounts and security:** registration, sign-in with sessions stored in Redis, sign-in protection, and role-based access (adopter, shelter staff, super admin).
- **Adopter features:** match % and ranked match lists, nearby animals, saved animals and comparison, applications and their tracking.
- **Shelter features:** animal records with medical history and stays, application review with fit checks and review locks, approvals, and the shelter dashboard.
- **Analytics:** MongoDB aggregations for adoptions, length of stay, outcomes and approval rates, cached in Redis.
- **Recommendations:** Neo4j queries for "Also liked", "For you" and overlooked animals.
- **Consistency:** MongoDB is the main copy of the data; every change the graph or caches depend on is also written to Neo4j or invalidated in Redis.

## Code organization

Layered architecture: `controller` → `service` → `repository` → database.

- **controller:** REST endpoints, grouped into public, `staff/` and `admin/`.
- **service:** business logic; interfaces, with implementations in `service/impl` and business exceptions in `service/exception`.
- **repository:** data access. Spring Data repositories for MongoDB (`repository/mongodb`) and Neo4j (`repository/neo4j`);  Redis (`repository/redis`), MinIO photos (`repository/storage`) and the breed list.
- **model:** documents, the classes embedded in them (`model/embedded`), enums (`model/enums`) and Neo4j nodes and relationships (`model/graph`).
- **dto / mapper:** request and response objects, and the conversion between them and the model.
- **sync, config, security, util:** Neo4j outbox, framework setup, signed-in user, helpers.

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
