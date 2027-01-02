"""AL-41: favourites that follow each adopter's preferences: data/interim/adopters_favorites.jsonl."""
import logging
from collections import Counter
from datetime import timedelta

from pipeline import config
from pipeline.files import format_time, read_lines, rng, snapshot_time, write_lines
from pipeline.matching import taste

log = logging.getLogger("favorites")
CANDIDATES = 60


def main() -> None:
    since = format_time(snapshot_time() - timedelta(days=180))
    # People save animals they can see: those in the shelters now, and those adopted in the last six months.
    pool = [animal for animal in read_lines(config.INTERIM / "animals_photos.jsonl") if animal["status"] == "AVAILABLE"
            or (animal["status"] == "ADOPTED" and animal["stays"][-1]["outcomeDate"] >= since)]
    # Some animals are popular and some are overlooked, whatever their traits.
    charm = [rng("charm", animal["_id"]).lognormvariate(0, 0.8) for animal in pool]
    saves, liked, offered = Counter(), 0, 0

    def adopters():
        nonlocal liked, offered
        for adopter in read_lines(config.INTERIM / "adopters.jsonl"):
            random = rng("favorites", adopter["_id"])
            number = 0 if random.random() < 0.3 else min(25, 1 + int(random.expovariate(1 / 6)))
            seen = random.sample(range(len(pool)), min(CANDIDATES, len(pool)))
            profile, chosen = adopter["adopterProfile"], []
            weights = {index: charm[index] * taste(profile, pool[index]) for index in seen}
            for _ in range(min(number, len(seen))):
                index = random.choices(list(weights), list(weights.values()))[0]
                del weights[index]
                chosen.append(pool[index]["_id"])
                saves[pool[index]["_id"]] += 1
                if profile:
                    liked += len(set(profile["preferences"]["traits"]) & set(pool[index]["traits"]))
            if profile and number:
                offered += number * sum(len(set(profile["preferences"]["traits"]) & set(pool[i]["traits"])) for i in seen) / len(seen)
            yield {**adopter, "favorites": chosen}

    write_lines(config.INTERIM / "adopters_favorites.jsonl", adopters())
    log.info("%s favourites on %s of %s animals; saved animals share %.2f times as many wanted traits as random ones",
             f"{saves.total():,}", f"{len(saves):,}", f"{len(pool):,}", liked / offered)
