# Databases

Definitions for Adopet's three databases.

| Database | What is defined here |
|---|---|
| [**MongoDB**](mongodb/README.md) | Collections (`users`, `shelters`, `animals`, `applications`, `graph_outbox`), validation rules, indexes (including the 2dsphere index for nearby animals) and sample documents |
| [**Redis**](redis/README.md) | The key patterns, value types and lifetimes (refresh tokens, failed sign-in counters, match and recommendation lists, animal, search, dashboard and analytics caches, review locks) |
| [**Neo4j**](neo4j/schema.cypher) | Uniqueness constraints for animals, adopters, traits and breeds, and the index on the animal's status |

MongoDB holds the main copy of the data. Neo4j and Redis hold only what their queries need, and are kept in step by the API. Changes for Neo4j wait in `graph_outbox` until the API has applied them.
