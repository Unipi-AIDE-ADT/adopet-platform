# MongoDB sharding design

Not deployed; this is how the collections would be sharded if the data outgrew one replica set.

| Collection | Shard key | Reason |
|---|---|---|
| `animals` | `{ "shelter._id": "hashed" }` | Staff queries always filter by shelter, so they reach one shard. Public search by species and status goes to all shards, which is acceptable for a paged list. The embedded shelter copy is what makes this key possible without a join. |
| `applications` | `{ "shelter._id": 1, createdAt: 1 }` | The review queue is per shelter and sorted by date; ranges keep one shelter's queue together. |
| `users` | `{ _id: "hashed" }` | Look-ups by id; hashing spreads sign-ups. A unique index on a sharded collection must include the shard key, so email uniqueness would then need a small separate collection keyed by email. |
| `shelters` | not sharded | A few hundred documents. |
| `graph_outbox` | not sharded | Small and short-lived (7-day TTL). |

Keys that only grow, such as `createdAt` alone, are avoided: every new document would land on the same shard. The nearby-animals `$geoNear` query cannot target one shard; with sharding it would run on all shards in parallel.
