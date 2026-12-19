# Databases

Everything that defines Adopet's three databases, kept separate from the application code so the data design can be reviewed on its own.

| Database | What is defined here |
|---|---|
| **MongoDB** | Collections (`users`, `shelters`, `animals`, `applications`), validation rules, indexes (including the 2dsphere index for nearby animals) and sample documents |
| **Redis** | The key patterns, value types and lifetimes (sessions, failed sign-in counters, match and recommendation lists, dashboard and analytics caches, review locks) |
| **Neo4j** | Constraints, the Trait and Breed seed, and the Cypher queries for "Also liked", "For you" and overlooked animals |

MongoDB holds the main copy of the data. Neo4j and Redis hold only what their queries need, and are kept in step by the API.
