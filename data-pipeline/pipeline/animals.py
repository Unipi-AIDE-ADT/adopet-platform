"""AL-29: breed, age, size and status of every animal: data/interim/animals.jsonl."""
import logging
from collections import Counter

from pipeline import config
from pipeline.files import read_json, read_lines, write_lines

log = logging.getLogger("animals")


def size_of(species: str, weight: float) -> str:
    if species == "DOG":
        return "SMALL" if weight < 10 else "MEDIUM" if weight < 25 else "LARGE"
    return "SMALL" if weight < 6 else "MEDIUM"


def status_of(last_stay: dict) -> str:
    """RESERVED needs an application, so it is decided in the applications step."""
    if last_stay["outcomeDate"] is None:
        return "AVAILABLE"
    return "ADOPTED" if last_stay["outcomeType"] == "Adoption" else "CLOSED"


def birth_date(animal: dict) -> str | None:
    """An animal cannot be born after its first intake: the estimate was entered later, so use the intake day."""
    birth, first_intake = animal["birthDate"], animal["stays"][0]["intakeDate"][:10]
    return min(birth, first_intake) if birth and birth >= "1980" else None


def animals(counts: Counter):
    breeds = {(breed["species"], breed["name"]): breed for breed in read_json(config.INTERIM / "breeds.json")}
    names = {(entry["species"], entry["text"]): entry["breed"] for entry in read_json(config.INTERIM / "breed_mapping.json")}
    for animal in read_lines(config.INTERIM / "stays.jsonl"):
        text = animal.pop("sourceBreed")
        animal["breed"] = names[animal["species"], text]
        animal["attributes"] = {"sourceBreed": text} if text else {}
        animal["birthDate"] = birth_date(animal)
        animal["size"] = size_of(animal["species"], breeds[animal["species"], animal["breed"]]["weightKg"])
        animal["status"] = status_of(animal["stays"][-1])
        counts[animal["species"], animal["status"]] += 1
        yield animal


def main() -> None:
    counts = Counter()
    write_lines(config.INTERIM / "animals.jsonl", animals(counts))
    for (species, status), count in sorted(counts.items()):
        log.info("%-7s %-10s %s", species, status, f"{count:,}")
