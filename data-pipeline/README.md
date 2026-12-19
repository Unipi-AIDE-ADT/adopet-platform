# Data pipeline

The scripts that build Adopet's dataset: they collect the real sources, clean and combine them, enrich every animal, generate the users and their activity, and produce the files imported into the databases.

## Sources

| Source | Used for |
|---|---|
| Austin Animal Center intakes and outcomes (City of Austin Open Data) | Real shelter histories: intake and outcome type, condition, breed, age, sex, colour |
| TheDogAPI and TheCatAPI | Breeds: temperament, weight, life span |
| OpenStreetMap | Shelter names, addresses and locations |
| Oxford-IIIT Pet, Stanford Dogs, Wikimedia Commons | Breed-matched animal photos |
| Faker | Generated adopters, home profiles, favourites and applications |

## What the pipeline does

1. Cleans the shelter records and joins intakes with outcomes into each animal's stays.
2. Maps breeds and derives each animal's size, traits and care requirements.
3. Assigns animals to shelters and matches a photo to each one.
4. Generates adopters, staff accounts, favourites and applications.
5. Validates the result and writes the import files for MongoDB and Neo4j.

Raw downloads and generated files are not committed (see `.gitignore`); only the scripts are. API keys are read from `.env`.

## Tech stack

- Python
- pandas for cleaning and joining the records
- requests for TheDogAPI, TheCatAPI and OpenStreetMap
- Faker for generated users and activity
- Pillow for resizing photos, MinIO client for uploading them
- pymongo and the Neo4j Python driver for the import
