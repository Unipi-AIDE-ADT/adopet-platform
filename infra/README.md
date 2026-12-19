# Infrastructure

How Adopet is run, both on a developer's machine and on the project's servers.

- **Local development:** containers for MongoDB, Redis, Neo4j and MinIO, started with one command.
- **Deployment:** setup of the virtual machines, the MongoDB replica set, Redis, Neo4j and MinIO, and the deployment of the API and both web apps.
- **Operations:** environment configuration templates and backup scripts.

Real credentials never go in this folder: configuration is read from environment variables, documented in the root [`.env.example`](../.env.example).
