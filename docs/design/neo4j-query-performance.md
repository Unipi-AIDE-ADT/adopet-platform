# Neo4j query performance

Dataset: <n> Adopter, <n> Animal nodes, <n> FAVORITED relationships. Measured with PROFILE in Neo4j Browser.

| Query | First operator | Total db hits | Time (ms) | Notes |
|---|---|---|---|---|
| Also liked | | | | |
| Similar animals (scan of species) | | | | |
| Similar animals (start from traits) | | | | |
| For you | | | | |
| Adopters like you adopted | | | | |
| Overlooked (one shelter's ids) | | | | |

Conclusion: <which variant of Similar animals is kept, and whether any query needed a change>.
