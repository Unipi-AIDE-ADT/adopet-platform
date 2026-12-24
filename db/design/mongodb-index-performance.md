# MongoDB index performance

Dataset: <number> animals, <number> applications, <number> users. Measured with `db/mongodb/explain.js` on <machine>.

| Query | Index | With index: plan / docs examined / ms | Collection scan: docs examined / ms |
|---|---|---|---|
| Animal list: dogs, medium | `idx_search` | | |
| Animal list: dogs with a trait | `idx_traits` | | |
| Animal list: dogs of one breed | `idx_breed` | | |
| Shelter's available animals | `idx_shelter_status` | | |
| Review queue | `idx_shelter_queue` | | |
| My applications | `idx_adopter_created` | | |
| Sign-in by email | `uq_email` | | |

Conclusion:.
