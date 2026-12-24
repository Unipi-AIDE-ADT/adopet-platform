| Operation | Write concern | Read preference / concern | Why |
|---|---|---|---|
| Approve or reject an application | `majority` (transaction) | `majority`, `primary` | Must not be lost or decided twice |
| Submit or withdraw an application | `majority` (transaction) | `primary` | The adopter must see their own change |
| Registration, profile and shelter edits | `majority` | `primary` | Small, important writes |
| Animal profile and list pages 1–3 | — | `local`, `primaryPreferred` | Cached in Redis, so an old read could stay for minutes |
| Animal list, page 4 onwards | — | `local`, configurable: `primaryPreferred` by default, `nearest` under heavy load | Not cached, so old data normally lasts only milliseconds |
| Analytics reports | — | `local`, configurable: `secondaryPreferred` by default | Heavy reads stay off the primary; cached for an hour anyway |