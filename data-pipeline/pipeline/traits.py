"""AL-33: traits, care requirements and medical records: data/interim/animals_traits.jsonl."""
import logging
from collections import Counter
from datetime import date, timedelta

from pipeline import config
from pipeline.files import format_time, parse_time, read_json, read_lines, rng, snapshot_time, write_lines
from pipeline.vocabulary import TRAIT_WORDS, TRAITS

log = logging.getLogger("traits")
DIFFICULT = {"Aggressive", "Aggression", "Behavior", "Court/Investigation", "Court Order"}
MEDICAL = {"Injured", "Sick", "Medical"}


def age_in_months(animal: dict, today: date) -> int | None:
    """Age now, or at the last outcome for animals that left."""
    if not animal["birthDate"]:
        return None
    end = animal["stays"][-1]["outcomeDate"]
    end = date.fromisoformat(end[:10]) if end else today
    return max(0, (end - date.fromisoformat(animal["birthDate"])).days // 30)


def is_difficult(animal: dict) -> bool:
    return any(stay["outcomeSubtype"] in DIFFICULT or stay["intakeCondition"] == "Behavior" for stay in animal["stays"])


def traits_of(animal: dict, temperament: list[str], months: int | None, random) -> list[str]:
    words = {word.lower() for word in temperament}
    # Animals of one breed are alike, not identical: each breed trait is kept with 75% probability.
    traits = {trait for trait, matches in TRAIT_WORDS.items() if words & matches and random.random() < 0.75}
    species, size = animal["species"], animal["size"]
    if months is not None and months < 12 and random.random() < 0.7:
        traits.add("PLAYFUL")
    if months is not None and months >= 96:
        traits.discard("ENERGETIC")
        if random.random() < 0.7:
            traits.add("CALM")
    if "ENERGETIC" in traits:
        traits.discard("CALM")
    if random.random() < 0.08:
        traits.add("SHY")

    from_home = animal["stays"][0]["intakeType"] == "Owner Surrender"
    if species in ("DOG", "CAT") and (months or 0) >= 8 and random.random() < (0.8 if species == "CAT" or from_home else 0.45):
        traits.add("HOUSE_TRAINED")
    apartment = {"SMALL": 0.75, "MEDIUM": 0.25, "LARGE": 0.05}[size] if species == "DOG" else 0.85
    if random.random() < (apartment / 2 if "ENERGETIC" in traits and species == "DOG" else apartment):
        traits.add("APARTMENT_FRIENDLY")
    friendly = 0.25 + 0.3 * ("AFFECTIONATE" in traits) + 0.15 * ("CALM" in traits) - 0.2 * ("SHY" in traits)
    if not is_difficult(animal):
        if random.random() < friendly:
            traits.add("GOOD_WITH_CHILDREN")
        if random.random() < friendly:
            traits.add("GOOD_WITH_PETS")
    return [trait for trait in TRAITS if trait in traits]


def requirements_of(animal: dict, traits: list[str], months: int | None, random) -> dict:
    species, size, difficult = animal["species"], animal["size"], is_difficult(animal)
    young = months is not None and months < 6
    if species == "DOG":
        alone = 4 if young else 8 if "CALM" in traits or "INDEPENDENT" in traits else 6
    else:
        alone = {"CAT": 6 if young else 12, "RABBIT": 10}.get(species, 8)
    if difficult or (species == "DOG" and size == "LARGE" and {"INDEPENDENT", "ENERGETIC"} <= set(traits)):
        experience = "EXPERT"
    elif ("ENERGETIC" in traits and size == "LARGE") or "SHY" in traits or species == "BIRD" \
            or animal["stays"][-1]["intakeCondition"] in MEDICAL:
        experience = "INTERMEDIATE"
    else:
        experience = "BEGINNER"
    return {
        "minExperience": experience,
        "maxHoursAlone": alone,
        "okWithChildren": "GOOD_WITH_CHILDREN" in traits or (not difficult and random.random() < 0.75),
        "okWithOtherPets": "GOOD_WITH_PETS" in traits or (not difficult and random.random() < 0.75),
        "needsGarden": species == "DOG" and size == "LARGE" and "APARTMENT_FRIENDLY" not in traits and random.random() < 0.5,
    }


def medical_of(animal: dict, neutered: bool, now, random) -> dict:
    """Standard care of a shelter: a check-up on arrival, then vaccination. Only what had time to happen."""
    records = []
    for stay in animal["stays"]:
        start = parse_time(stay["intakeDate"])
        end = parse_time(stay["outcomeDate"]) if stay["outcomeDate"] else now
        condition = stay["intakeCondition"] or "Not recorded"
        for kind, after, note in (("Checkup", timedelta(hours=random.randint(1, 12)), f"Condition on arrival: {condition}"),
                                  ("Vaccination", timedelta(hours=random.randint(24, 72)), "Core vaccines")):
            if start + after <= end:
                records.append({"type": kind, "date": format_time(start + after), "note": note})
    return {"vaccinated": any(record["type"] == "Vaccination" for record in records), "neutered": neutered, "records": records}


def enrich(counts: Counter):
    temperaments = {(b["species"], b["name"]): b["temperament"] for b in read_json(config.INTERIM / "breeds.json")}
    now = snapshot_time()
    for animal in read_lines(config.INTERIM / "animals.jsonl"):
        random = rng("traits", animal["_id"])
        months = age_in_months(animal, now.date())
        animal["traits"] = traits_of(animal, temperaments[animal["species"], animal["breed"]], months, random)
        animal["requirements"] = requirements_of(animal, animal["traits"], months, random)
        animal["medical"] = medical_of(animal, animal.pop("neutered"), now, random)
        counts.update(animal["traits"])
        counts["animals"] += 1
        yield animal


def main() -> None:
    counts = Counter()
    write_lines(config.INTERIM / "animals_traits.jsonl", enrich(counts))
    for trait in TRAITS:
        log.info("%-19s %5.1f%%", trait, 100 * counts[trait] / counts["animals"])
