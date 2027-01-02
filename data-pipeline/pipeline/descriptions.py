"""AL-34: a short text for every animal, built from its own data: data/interim/animals_described.jsonl."""
import logging
from collections import Counter

from pipeline import config
from pipeline.files import read_lines, rng, snapshot_time, write_lines
from pipeline.traits import age_in_months

log = logging.getLogger("descriptions")

YOUNG = {"DOG": "puppy", "CAT": "kitten", "RABBIT": "young rabbit", "BIRD": "young bird"}
ADULT = {"DOG": "dog", "CAT": "cat", "RABBIT": "rabbit", "BIRD": "bird"}
OPENINGS = ("Meet {name}, {who}.", "This is {name}, {who}.", "{name} is {who}.", "Say hello to {name}, {who}.")
ARRIVALS = {
    "Stray": ("{name} was found as a stray{place}.", "{name} came to us from the streets{place}."),
    "Owner Surrender": ("{name}'s family could not keep {them} any longer.", "{name} was brought in by the previous owner."),
    "Abandoned": ("{name} was left behind and is ready for a fresh start.",),
    "Born in Care": ("{name} was born in our care.",),
}
CHARACTER = {
    "CALM": ("enjoys quiet evenings", "has a calm way about {them}"),
    "PLAYFUL": ("never says no to a game", "loves toys"),
    "ENERGETIC": ("needs plenty of exercise", "is always ready for the next adventure"),
    "AFFECTIONATE": ("loves to be close to people", "gives affection freely"),
    "INDEPENDENT": ("likes to do things {their} own way", "is happy to spend some time alone"),
    "SHY": ("needs a little time to trust new people", "is shy at first"),
}
HABITS = {"HOUSE_TRAINED": "is house trained", "APARTMENT_FRIENDLY": "is comfortable in an apartment",
          "GOOD_WITH_CHILDREN": "gets along with children", "GOOD_WITH_PETS": "gets along with other pets"}
PRONOUNS = {"MALE": ("He", "him", "his"), "FEMALE": ("She", "her", "her")}


def join(parts: list[str]) -> str:
    return parts[0] if len(parts) == 1 else f"{', '.join(parts[:-1])} and {parts[-1]}"


def article(text: str) -> str:
    return ("an " if text[0].lower() in "aeiou" or text.startswith(("8", "11-", "18-")) else "a ") + text


def describe(animal: dict, months: int | None, random) -> str:
    species = animal["species"]
    name = animal["name"] or f"this {ADULT[species]}"
    subject, them, their = PRONOUNS.get(animal["sex"], (name[0].upper() + name[1:], "them", "their"))
    noun = YOUNG[species] if months is not None and months < 8 else ADULT[species]
    age = "" if months is None or months < 12 else f"{months // 12}-year-old "
    color = f"{animal['color'].replace('/', ' and ').lower()} " if animal["color"] else ""
    breed = "" if animal["breed"] == "Mixed Breed" else f" ({animal['breed']})"
    who = article(f"{age}{color}{noun}") + breed
    words = {"name": name, "who": who, "them": them, "their": their}

    sentences = [random.choice(OPENINGS).format(**words) if animal["name"] else f"This is {who}."]
    stay = animal["stays"][-1]
    if stay["intakeType"] in ARRIVALS:
        place = f" in {stay['foundLocation'].split(' (')[0]}" if stay["foundLocation"] else ""
        sentences.append(random.choice(ARRIVALS[stay["intakeType"]]).format(place=place, **words))
    character = [random.choice(CHARACTER[trait]).format(**words) for trait in animal["traits"] if trait in CHARACTER]
    if character:
        sentences.append(f"{subject} {join(character[:3])}.")
    habits = [HABITS[trait] for trait in animal["traits"] if trait in HABITS]
    if habits:
        sentences.append(f"{subject} {join(habits)}.")
    need = animal["requirements"]
    wishes = [text for wanted, text in (
        (need["needsGarden"], "a garden"), (not need["okWithChildren"], "no small children"),
        (not need["okWithOtherPets"], "no other pets"), (need["minExperience"] == "EXPERT", "an experienced owner")) if wanted]
    if wishes:
        sentences.append(f"The best home has {join(wishes)}.")
    return " ".join(sentence[0].upper() + sentence[1:] for sentence in sentences)


def names_by_species() -> dict[str, list[str]]:
    """The most common real names, for adoptable animals that arrived without one."""
    counts: dict[str, Counter] = {}
    for animal in read_lines(config.INTERIM / "animals_placed.jsonl"):
        if animal["name"]:
            counts.setdefault(animal["species"], Counter())[animal["name"]] += 1
    return {species: [name for name, _ in names.most_common(300)] for species, names in counts.items()}


def enrich():
    names, today = names_by_species(), snapshot_time().date()
    for animal in read_lines(config.INTERIM / "animals_placed.jsonl"):
        random = rng("description", animal["_id"])
        if not animal["name"] and animal["status"] == "AVAILABLE":
            animal["name"] = random.choice(names[animal["species"]])
        animal["description"] = describe(animal, age_in_months(animal, today), random)
        yield animal


def main() -> None:
    count = write_lines(config.INTERIM / "animals_described.jsonl", enrich())
    log.info("%s descriptions", f"{count:,}")
