# Adopet API

The Spring Boot backend of Adopet. It exposes the REST API used by the adopter and admin web apps, and it is the only component that reads and writes the databases.

## Responsibilities

- **Accounts and security:** registration, sign-in with sessions stored in Redis, sign-in protection, and role-based access (adopter, shelter staff, super admin).
- **Adopter features:** match % and ranked match lists, nearby animals, saved animals and comparison, applications and their tracking.
- **Shelter features:** animal records with medical history and stays, application review with fit checks and review locks, approvals, and the shelter dashboard.
- **Analytics:** MongoDB aggregations for adoptions, length of stay, outcomes and approval rates, cached in Redis.
- **Recommendations:** Neo4j queries for "Also liked", "For you" and overlooked animals.
- **Consistency:** MongoDB is the main copy of the data; every change the graph or caches depend on is also written to Neo4j or invalidated in Redis.

## Tech stack

- Java, Spring Boot
- Spring Data MongoDB, Spring Data Redis, Neo4j Java driver
- MinIO client for animal photos
- OpenAPI (Swagger) for API documentation
