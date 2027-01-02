"""How well an animal suits an adopter. Used to make favourites and applications realistic."""

from functools import cache

from pipeline import config
from pipeline.files import read_lines


@cache
def countries() -> dict[str, str]:
    return {shelter["address"]["city"]: shelter["address"]["country"] for shelter in read_lines(config.INTERIM / "shelters.jsonl")}


def same_country(profile: dict, animal: dict) -> bool:
    """Nobody flies from Texas to Pisa to adopt a cat."""
    return countries()[profile["city"]] == countries()[animal["shelter"]["city"]]


def allowed(profile: dict, animal: dict) -> bool:
    """The three rules of the API's match score that exclude an animal (MatchScoreCalculator)."""
    need = animal["requirements"]
    return not (need["needsGarden"] and not profile["housing"]["hasGarden"]
                or not need["okWithChildren"] and profile["household"]["hasChildren"]
                or not need["okWithOtherPets"] and profile["household"]["otherPets"])


def taste(profile: dict | None, animal: dict) -> float:
    """1 = no preference either way; every wanted trait doubles the chance, a wrong species or size lowers it."""
    if profile is None:
        return 1.0
    wanted = profile["preferences"]
    weight = 2.0 ** len(set(wanted["traits"]) & set(animal["traits"]))
    if wanted["species"] and animal["species"] not in wanted["species"]:
        weight *= 0.05
    if wanted["sizes"] and animal["size"] not in wanted["sizes"]:
        weight *= 0.3
    if not same_country(profile, animal):
        weight *= 0.02
    return weight if allowed(profile, animal) else weight * 0.1
