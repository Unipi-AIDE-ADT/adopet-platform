# Data pipeline

The scripts that build Adopet's dataset: they collect the real sources, clean and combine them, enrich every animal, generate the users and their activity, and produce the files imported into the databases.

## Run it

Python 3.12 or newer is needed. From the repository root:

```powershell
python -m venv data-pipeline/.venv
data-pipeline/.venv/Scripts/Activate.ps1
pip install -r data-pipeline/requirements.txt
python data-pipeline/run.py all
```

Settings are read from `.env` in the repository root (names in `.env.example`): the keys of TheDogAPI and TheCatAPI, and the passwords of the generated accounts.

`run.py all` downloads what is missing and then runs every step. `run.py all --sample` works with 10% of the animals. One step runs with its name, for example `run.py clean`. `run.py upload` copies the photos to MinIO.

The same raw files always give the same dataset, except for the password hashes. To work with newer shelter records, run `run.py download` and then `run.py all`.

## Sources

| Source | Used for |
|---|---|
| Austin Animal Center intakes and outcomes (City of Austin Open Data, public domain) | Real shelter histories: intake and outcome type, condition, breed, age, sex, colour |
| TheDogAPI and TheCatAPI | Breeds: temperament, weight, life span |
| OpenStreetMap (© OpenStreetMap contributors, ODbL) and city websites | Shelter names, addresses and locations; the Italian ones are in `sources/italian_shelters.json` |
| Oxford-IIIT Pet, Stanford Dogs, Wikimedia Commons | Animal photos; author and licence of each one are in `photos.csv` |
| Faker | Generated adopters, staff, home profiles, favourites and applications |

## Steps

| Step | Result |
|---|---|
| `download` | `raw/austin`: the shelter records, unchanged, with a manifest (date, rows, checksums) |
| `clean`, `stays` | One form for the old and the new records; each animal with its stays |
| `breeds_fetch`, `breeds` | One list of breeds with temperament and weight; the API's `breeds.json` |
| `animals`, `traits` | Age, size, status, traits, care requirements, medical records |
| `shelters`, `assign`, `descriptions` | Shelters in Italy and Texas with capacity; every animal in a shelter that accepts it; a text for each animal |
| `photos_fetch`, `photos` | Resized photos; a photo key for the animals people can see |
| `adopters`, `staff`, `favorites`, `applications` | Accounts and their activity |
| `export`, `validate`, `report` | Import files, checks, size of the dataset |

## Results

| Folder | Content |
|---|---|
| `data/out/mongodb` | `shelters`, `users`, `animals`, `applications`: Extended JSON, one document per line |
| `data/out/neo4j` | `adopters`, `animals`, `favorited`, `adopted`, `prefers`: CSV |
| `data/out/photos` | `photos.csv`: key, file, author, licence and source of every photo |
| `data/out/dataset-report.md` | Rows, sizes and formats |

Everything under `data/` is generated and not committed.

## Tests

```powershell
python -m pytest data-pipeline
```
