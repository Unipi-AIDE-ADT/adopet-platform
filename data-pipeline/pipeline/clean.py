"""AL-27: brings the four Austin files to one clean form: data/interim/intakes.csv and outcomes.csv."""
import logging

import numpy as np
import pandas as pd

from pipeline import config
from pipeline.files import snapshot_time

log = logging.getLogger("clean")

DEAD = "Dead on arrival"     # never in care: the next step drops these stays
SPECIES = {"Dog": "DOG", "Puppy": "DOG", "Cat": "CAT", "Kitten": "CAT",
           "Rabbit": "RABBIT", "Bird": "BIRD", "Fowl": "BIRD"}

# The old files list rabbits as "Other", mixed with bats and raccoons: only the breed tells.
RABBITS = ("Rabbit", "Lop", "Rex", "Angora", "Californian", "Lionhead", "English Spot", "New Zealand", "Havana",
           "Netherlnd Dwarf", "American", "Dutch", "Flemish Giant", "Hotot", "Dwarf Hotot", "Himalayan",
           "Jersey Wooly", "Cinnamon", "Polish", "Harlequin", "Chinchilla-", "Belgian Hare", "Checkered Giant",
           "Florida White", "Beveren", "Britannia Petit", "Rhinelander")
# Wild birds (hawks, grackles, owls) are treated and released, not adopted.
PET_BIRDS = ("Chicken", "Parakeet", "Duck", "Pigeon", "Dove", "Cockatiel", "Finch", "Peafowl", "Bantam", "Lovebird",
             "Parrot", "Quaker", "Conure", "Silkie", "Muscovy", "Turkey", "Rhode Island", "Barred Rock", "Budgerigar",
             "Cockatoo", "Guinea", "Macaw", "Pheasant", "Australorp", "Goose", "Leghorn", "Quail", "Orpington",
             "Canary", "Gamefowl", "Chinese Silky", "Rooster")

INTAKE_TYPES = {
    "ACO - Impound": "Stray", "Ambulance": "Stray", "Returns": "Owner Surrender", "Agency": "Public Assist",
    "Community Animal - Program": "Stray", "Community Animal - Field Services": "Stray",
    "Community Animal - General Public": "Stray", "ACO - Owner Surrender": "Owner Surrender",
    "Ambulance - Owner Surrender": "Owner Surrender", "Humane Officer Surrendered": "Owner Surrender",
    "Humane Officer": "Public Assist", "Shelter Offspring": "Born in Care", "Foster Offspring": "Born in Care",
    "Cruelty Case Offspring": "Born in Care", "ACO - Euthanasia Request": "Euthanasia Request",
    "Ambulance - Euthanasia Request": "Euthanasia Request", "Ambulance - Wildlife": "Wildlife",
}
CONDITIONS = {
    "Neonate": "Neonatal", "Med Attn": "Medical", "Med Urgent": "Medical", "Neurologic": "Sick", "Parvo": "Sick",
    "Panleuk": "Sick", "Agonal": "Sick", "Congenital": "Medical", "Space": "Normal", "Unknown": None, "Dead": DEAD,
}
# New status -> the old files' outcome type and subtype.
OUTCOMES = {
    "Adopted": ("Adoption", None), "Adopted Altered": ("Adoption", None), "Adopted Unaltered": ("Adoption", None),
    "Adopted Offsite": ("Adoption", "Offsite"), "Adopted Offsite(Altered)": ("Adoption", "Offsite"),
    "Adopted Offsite(Unaltered)": ("Adoption", "Offsite"), "Adopted to Finder": ("Adoption", None),
    "Transfer Out": ("Transfer", "Partner"), "Return to Habitat": ("Transfer", "Snr"), "Relocate": ("Transfer", None),
    "Reclaimed": ("Return to Owner", None), "Redemption (Offsite)": ("Return to Owner", "Field"),
    "Returned To Owner": ("Return to Owner", None), "Bite Quarantine (Home)": ("Return to Owner", None),
    "Rto-Adopt": ("Return to Owner", None), "Euthanized": ("Euthanasia", None), "Euthanasia - RTO": ("Euthanasia", None),
    "Unassisted Death": ("Died", "In Kennel"), "Unassisted Death - In Transit": ("Died", "Enroute"),
    "Unassisted Death - In Foster": ("Died", "In Foster"), "Lost": ("Missing", None), "Escaped": ("Missing", None),
    "Stolen": ("Missing", "Possible Theft"), "Unresolved File": ("Missing", None),
    **dict.fromkeys(("DOA", "DOA - Final Disposition", "DOA - Released to Owner", "Interred", "Cremated",
                     "Cremation - Communal", "Disposal"), (DEAD, None)),
}
OLD_OUTCOMES = ("Adoption", "Transfer", "Return to Owner", "Euthanasia", "Died", "Missing")


def load(name: str) -> pd.DataFrame:
    """Everything as text. Only empty cells and "NULL" count as missing, not names such as "Na"."""
    frame = pd.read_csv(config.RAW / "austin" / f"{name}.csv", dtype=str, keep_default_na=False, na_values=["", "NULL"])
    return frame.apply(lambda column: column.str.strip())


def to_utc(column: pd.Series) -> pd.Series:
    """Austin local time -> UTC. Some old rows carry a wrong "-05:00", so only the local part is read."""
    local = pd.to_datetime(column.str[:19], errors="coerce")
    first = np.zeros(len(local), dtype=bool)      # the hour that exists twice in autumn: take the second one
    return local.dt.tz_localize(config.AUSTIN_TIMEZONE, ambiguous=first, nonexistent="shift_forward").dt.tz_convert("UTC")


def species_of(kind: pd.Series, breed: pd.Series) -> pd.Series:
    species = kind.map(SPECIES)
    breed = breed.fillna("")
    species = species.mask((kind == "Other") & breed.str.startswith(RABBITS), "RABBIT")
    return species.mask((species == "BIRD") & ~breed.str.startswith(PET_BIRDS))


def clean_name(column: pd.Series) -> pd.Series:
    """"*Sterling" -> "Sterling". The star marks a name given by the shelter. Codes are not names."""
    names = column.str.lstrip("*").str.strip().str.title().str.replace(r"'S\b", "'s", regex=True)
    return names.where(names.str.fullmatch(r"[A-Za-zÀ-ÿ][A-Za-zÀ-ÿ' .\-]{1,24}", na=False))


def clean_place(column: pd.Series) -> pd.Series:
    """Keeps only the city: the source has full street addresses, also of the owners."""
    old = column.str.extract(r"^(?:.*\bin )?([A-Za-z .]+) \(TX\)$")[0]
    new = column.str.extract(r", ([A-Za-z .]+), TX\b")[0]
    city = old.fillna(new).str.strip().str.title()
    return (city + " (TX)").where(city.notna())


def finish(frame: pd.DataFrame, name: str) -> pd.DataFrame:
    """Drops what cannot be used and reports how much."""
    steps = [("rows read", len(frame))]
    frame = frame[frame["species"].notna()]
    steps.append(("dogs, cats, rabbits, pet birds", len(frame)))
    frame = frame[frame["animalId"].notna() & frame["time"].between("2013-10-01", snapshot_time())]
    steps.append(("with an id and a possible date", len(frame)))
    frame = frame.drop_duplicates()
    steps.append(("without duplicates", len(frame)))
    log.info("%s: %s", name, ", ".join(f"{count:,} {label}" for label, count in steps))
    return frame.sort_values(["animalId", "time"], kind="stable")


def intakes() -> pd.DataFrame:
    old, new = load("legacy_intakes"), load("current_intakes")
    old = pd.DataFrame({
        "animalId": old["animal_id"], "time": to_utc(old["datetime"]), "type": old["intake_type"],
        "condition": old["intake_condition"], "place": old["found_location"], "name": old["name"],
        "species": species_of(old["animal_type"], old["breed"]), "breed": old["breed"], "color": old["color"],
        "sex": old["sex_upon_intake"].str.extract(r"(Male|Female)$")[0],
        "neutered": old["sex_upon_intake"].str.startswith(("Neutered", "Spayed")), "birthDate": None, "system": "old"})
    new = pd.DataFrame({
        "animalId": "SB" + new["animal_id"], "time": to_utc(new["source_date"]), "type": new["source_name"],
        "condition": new["intake_health_condition"], "place": new["found_address"], "name": new["name_at_intake"],
        "species": species_of(new["type"], new["primary_breed"]), "breed": new["primary_breed"],
        "color": new["primary_color"].str.cat(new["secondary_color"], sep="/", na_rep="").str.strip("/"),
        "sex": new["sex"], "neutered": new["ispreviouslyspayedneutered"] == "true",
        "birthDate": new["date_of_birth"].str[:10], "system": "new"})
    frame = pd.concat([old, new], ignore_index=True)
    frame["type"] = frame["type"].replace(INTAKE_TYPES)
    frame["condition"] = frame["condition"].str.title().replace(CONDITIONS)
    frame["place"] = clean_place(frame["place"])
    frame["species"] = frame["species"].mask(frame["type"] == "Wildlife")
    return finish(tidy(frame), "intakes")


def outcomes() -> pd.DataFrame:
    old, new = load("legacy_outcomes"), load("current_outcomes")
    new = new.drop_duplicates("id")               # every refresh of the source adds its rows again
    old_time = to_utc(old["datetime"])
    no_clock = old["datetime"].str[11:19] == "00:00:00"     # date only: count it as the end of that day
    old = pd.DataFrame({
        "animalId": old["animal_id"], "time": old_time.mask(no_clock, old_time + pd.Timedelta(hours=23, minutes=59)),
        "type": old["outcome_type"], "subtype": old["outcome_subtype"], "intakeTime": pd.NaT, "name": old["name"],
        "species": species_of(old["animal_type"], old["breed"]), "breed": old["breed"], "color": old["color"],
        "sex": old["sex_upon_outcome"].str.extract(r"(Male|Female)$")[0],
        "neutered": old["sex_upon_outcome"].str.startswith(("Neutered", "Spayed")),
        "birthDate": old["date_of_birth"].str[:10], "system": "old"})
    new = pd.DataFrame({
        "animalId": "SB" + new["animal_id"], "time": to_utc(new["outcome_date"]), "type": new["outcome_status"],
        "subtype": new["euthanasia_reason"], "intakeTime": to_utc(new["intake_date"]), "name": new["name"],
        "species": species_of(new["type"], new["primary_breed"]), "breed": new["primary_breed"],
        "color": new["primary_color"].str.cat(new["secondary_color"], sep="/", na_rep="").str.strip("/"),
        "sex": new["sex"], "neutered": new["spayed_neutered"].str.lower() == "yes",
        "birthDate": new["date_of_birth"].str[:10], "system": "new"})
    frame = pd.concat([old, new], ignore_index=True)
    subtype = frame["type"].map(lambda value: OUTCOMES.get(value, (value, None))[1])
    frame["type"] = frame["type"].map(lambda value: OUTCOMES.get(value, (value, None))[0])
    frame["subtype"] = subtype.fillna(frame["subtype"])
    unknown = frame[~frame["type"].isin((*OLD_OUTCOMES, DEAD))]
    log.info("outcomes without a usable type: %s %s", len(unknown), sorted(unknown["type"].dropna().unique()))
    return finish(tidy(frame.drop(unknown.index)), "outcomes")


def tidy(frame: pd.DataFrame) -> pd.DataFrame:
    frame["name"] = clean_name(frame["name"])
    frame["sex"] = frame["sex"].str.upper().where(frame["sex"].isin(["Male", "Female"]), "UNKNOWN")
    frame["color"] = frame["color"].map(lambda text: "/".join(dict.fromkeys(text.title().split("/"))), na_action="ignore")
    frame["color"] = frame["color"].replace("", None)
    frame["neutered"] = frame["neutered"].fillna(False).astype(bool)
    return frame


def main() -> None:
    config.INTERIM.mkdir(parents=True, exist_ok=True)
    for name, frame in (("intakes", intakes()), ("outcomes", outcomes())):
        frame.to_csv(config.INTERIM / f"{name}.csv", index=False, date_format="%Y-%m-%dT%H:%M:%SZ", lineterminator="\n")
