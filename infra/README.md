# Infrastructure

How Adopet is run, both on a developer's machine and on the project's servers.

- **Local development:** containers for MongoDB, Redis, Neo4j and MinIO, started with one command.
- **Deployment:** setup of the virtual machines, the MongoDB replica set, Redis, Neo4j and MinIO, and the deployment of the API and both web apps.
- **Operations:** environment configuration templates and backup scripts.

## Production files

| Path | Purpose |
|---|---|
| [`production/README.md`](production/README.md) | Services, ports and the setup steps for each VM |
| [`production/docker-compose.yml`](production/docker-compose.yml) | Every service; each VM starts only the ones it needs |
| [`production/scripts/`](production/scripts/) | One-time setup: key file, certificate, firewall, MinIO user |
| [`production/backup/`](production/backup/) | Backups of MongoDB, Neo4j and MinIO |

Real credentials never go in this folder: configuration is read from environment variables, documented in the root [`.env.example`](../.env.example).
