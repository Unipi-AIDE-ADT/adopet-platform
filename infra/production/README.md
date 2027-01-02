# Production deployment

One Compose file for any number of VMs. Each VM runs the services named in its `host.env`.

| Profile | Service | Port |
|---|---|---|
| `mongo` | MongoDB (primary, secondary1, secondary2) | 27017 |
| `redis` | Redis (one primary, replicas elsewhere; the first primary is `REDIS_PRIMARY_HOST`) | 6379 |
| `sentinel` | Redis Sentinel (on three VMs, promotes a replica when the primary fails) | 26379 |
| `neo4j` | Neo4j | 7687 |
| `minio` | MinIO | 9000 |
| `api` | Adopet API | 8080 |
| `nginx` | HTTPS entry point (adopter app, admin console) | 80, `ADOPTER_PORT`, `ADMIN_PORT` |

```bash
cp .env.example .env            # shared, same on every VM
cp host.env.example host.env    # per VM
./scripts/make-keyfile.sh       # once; copy secrets/mongo-keyfile to every MongoDB VM
./scripts/make-cert.sh          # nginx VM
sudo ./scripts/firewall.sh
./compose.sh up -d --build
./compose.sh exec mongo mongosh --quiet /scripts/init-replica-set.js   # MONGO_PRIMARY_HOST, once
./scripts/create-minio-user.sh  # MinIO VM, once
```
