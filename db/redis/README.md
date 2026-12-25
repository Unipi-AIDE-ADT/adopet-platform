
# Redis keys

| Key pattern | Type | Lifetime | Holds | Deleted early when |
|---|---|---|---|---|
| `adopet:session:sessions:{id}` | Hash | 24 h without activity | Signed-in user's session | Sign-out, role change |
| `adopet:animal:{animalId}` | String (JSON) | 10 min | Public part of animal page | Animal changes |
| `adopet:search:{generation}:{hash}` | String (JSON) | 2 min | One page of search results | Any animal changes (generation +1) |
| `adopet:search:generation` | Counter | None | Current search generation | — |
| `adopet:match:{userId}` | Sorted Set | 30 min | Animal IDs scored by match % | Profile changes |
| `adopet:recommendation:{userId}:{list}` | List | 30 min | Recommendation list (`for-you`, `also-liked`) | Profile or saved animals change |
| `adopet:dashboard:{shelterId}` | Hash | 1 min | Dashboard numbers | An application or animal of shelter changes |
| `adopet:analytics:{scope}:{report}` | String (JSON) | 1 h | One analytics report | Expires |
| `adopet:photo:{objectKey}` | String | 15 min | Pre-signed MinIO URL for a photo | Photo deleted |
| `adopet:login:fail:{email}` | Counter | 15 min | Failed sign-ins | Successful sign-in |
| `adopet:lock:application:{applicationId}` | String | 5 min | ID of staff member reviewing | Review released or decided |

All Redis keys use the `adopet:` namespace so that Adopet can safely share a Redis server with other applications. Keys follow the `namespace:entity:id` convention, using colons (`:`) as delimiters and meaningful, whole-word entity names. Placeholder values in braces identify the variable part of each key. Use `SCAN` for operational iteration over keys rather than `KEYS`, and avoid broad scans in normal application logic when a key can be accessed directly.
