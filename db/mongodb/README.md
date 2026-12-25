# MongoDB

MongoDB holds the primary copy of all data. Documents are structured around query patterns: most queries retrieve data from a single collection, and `$lookup` is rarely used.

| File | Purpose |
|---|---|
| `schema.js` | Validators and indexes for every collection. Re-runnable. |
| `import.ps1` | Runs `schema.js`, then imports the dataset. |
| `explain.js` | Index measurements (`explain` with and without each index). |
| `analytics.js` | The analytics pipelines, as run in `mongosh`. |
| `samples/` | Complete example documents for every collection. |

## Collections

| Collection | One document per | Embeds | Copies |
|---|---|---|---|
| `animals` | animal | requirements, medical data and records, stays, photo keys | shelter summary `{_id, name, city, location}` |
| `shelters` | shelter | address, contact | — |
| `users` | user (adopter, staff or admin) | adopter profile with housing, household and preferences | staff: shelter summary `{_id, name, city}` |
| `applications` | adoption application | status history | adopter `{_id, name, profile}`, animal `{_id, name, species, breed, photo}`, shelter `{_id, name, city}` |
| `graph_outbox` | pending change for Neo4j | payload | — |

Fixed values (species, statuses, roles, traits, experience, housing) are stored in upper case: `DOG`, `AVAILABLE`, `STAFF`, `GOOD_WITH_CHILDREN`. Breeds keep the dataset's spelling (`Labrador Retriever Mix`); species and breed together must match an entry in the API's `data/breeds.json`. Coordinates are GeoJSON, `[longitude, latitude]`.

Field notes:

- `animals._id` and `shelters._id` are strings (dataset ids such as `A812345` and `S017`); `users._id` and `applications._id` are ObjectIds.
- `animals.requirements` holds the care rules used by the match % and the fit checks: `minExperience`, `maxHoursAlone`, `okWithChildren`, `okWithOtherPets`, `needsGarden`.
- `animals.stays` has one entry per period in the shelter (intake to outcome). At most one stay is open (`outcomeDate: null`).
- `animals.photos` holds MinIO object keys, never image data.
- `animals.version` is used for optimistic locking.
- `users.favorites` holds at most 100 animal ids.

## Copies and references

| Field | Kind | Why | Kept correct by |
|---|---|---|---|
| `animals.shelter` | live summary | Shown on every animal card and page; `location` lets nearby search run on `animals` alone | Shelter edit updates every copy in the same transaction |
| `users.shelter` (staff) | live summary | Console header and access token; "own shelter only" checks without a look-up | same |
| `applications.shelter` | live summary | Shelter name on the adopter's tracker; approval rate per shelter without `$lookup` | same |
| `applications.adopter` | historical snapshot | The shelter reviews the household **as submitted**, even if the adopter later moves | never updated |
| `applications.animal` | historical snapshot | Tracker and review queue show the animal without loading it; the record shows what was applied for | never updated |
| `applications.history.by` | reference (id) | Only needed for auditing; who acted is rarely displayed | — |
| `users.favorites` | reference (ids) | See below | Neo4j `FAVORITED` mirrors it |
| `graph_outbox.payload` ids | reference (ids) | An entry is an instruction for Neo4j, not data to display | deleted 7 days after it is applied |
| `_id` inside every copy | reference (id) | Identifies the original for links and updates | — |

**Why `favorites` keeps ids, not copies.** The Saved page must show each animal's current status and photo. A copy would go stale every time a saved animal changes, and fixing that would mean updating every user who saved it. With ids, the Saved page runs one indexed query, `animals.find({ _id: { $in: favorites } })`: a look-up by primary key, not a `$lookup` join, on a list of at most 100.

**Why the animal's status is never copied.** Status changes often and must always be right, so every page reads it from the animal itself.
