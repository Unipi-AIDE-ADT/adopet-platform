# Documentation

Project documentation for Adopet.

- **Design document:** requirements, UML diagrams, dataset description, the design of MongoDB, Redis and Neo4j, consistency between them, and the deployment architecture.
- **Diagrams:** use case diagram, class diagram, graph model and architecture diagrams.
- **User manual:** how guests, adopters, shelter staff and the super admin use Adopet.

## Design notes

| Document | Content |
|---|---|
| [MongoDB index performance](design/mongodb-index-performance.md) | Queries measured with and without each index |
| [MongoDB read and write concerns](design/mongodb-read-write-concerns.md) | The guarantees chosen for each operation, and why |
| [MongoDB sharding](design/mongodb-sharding.md) | The shard key for each collection if the data outgrows one replica set |
| [Neo4j query performance](design/neo4j-query-performance.md) | Cost of the graph queries |

The database schemas are described in [`db`](../db/README.md). API endpoint documentation is generated from the code by the API (OpenAPI), not kept here.
