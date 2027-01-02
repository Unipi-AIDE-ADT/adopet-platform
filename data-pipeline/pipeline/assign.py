"""AL-36: gives every animal a shelter that accepts it and has room: data/interim/animals_placed.jsonl."""
import heapq
import logging

from pipeline import config
from pipeline.files import read_lines, rng, write_lines

log = logging.getLogger("assign")
FOREVER = "9999"


def place(stays: list[tuple], shelters: list[dict]) -> tuple[dict[str, str], dict[str, int]]:
    """Plays all stays in date order, so that each shelter's occupancy is known at every intake.

    stays: (intake date, outcome date, animal id, species). An animal returns to the same shelter.
    """
    homes: dict[str, str] = {}
    inside = {shelter["_id"]: 0 for shelter in shelters}
    highest = dict(inside)
    leaving: list[tuple[str, str]] = []
    for start, end, animal_id, species in sorted(stays):
        while leaving and leaving[0][0] <= start:
            inside[heapq.heappop(leaving)[1]] -= 1
        if animal_id not in homes:
            accepting = [shelter for shelter in shelters if species in shelter["speciesAccepted"]]
            # 10% of the places stay free for animals that come back. More free places = more likely.
            free = [max(0.0, 0.9 * shelter["capacity"] - inside[shelter["_id"]]) for shelter in accepting]
            if not any(free):
                raise SystemExit(f"No room for a {species} on {start}: raise TEXAS_SHELTERS in config.py")
            # First the country, then the shelter. The other country is used when no place fits (rabbits, birds).
            random = rng("home", animal_id)
            country = "Italy" if random.random() < config.ITALY_SHARE else "USA"
            local = [places if shelter["address"]["country"] == country else 0 for shelter, places in zip(accepting, free)]
            homes[animal_id] = random.choices(accepting, local if any(local) else free)[0]["_id"]
        home = homes[animal_id]
        inside[home] += 1
        highest[home] = max(highest[home], inside[home])
        heapq.heappush(leaving, (end or FOREVER, home))
    return homes, highest


def move(animal: dict, shelter: dict) -> dict:
    """Adds the copy of the shelter. In Italy, "found in Austin" becomes "found in Pisa"."""
    address = shelter["address"]
    if address["country"] == "Italy":
        for stay in animal["stays"]:
            stay["foundLocation"] = stay["foundLocation"] and f"{address['city']} ({address['province']})"
    return {**animal, "shelter": {"_id": shelter["_id"], "name": shelter["name"], "city": address["city"],
                                  "location": shelter["location"]}}


def main() -> None:
    shelters = list(read_lines(config.INTERIM / "shelters.jsonl"))
    source = config.INTERIM / "animals_traits.jsonl"
    homes, highest = place([(stay["intakeDate"], stay["outcomeDate"] or "", animal["_id"], animal["species"])
                            for animal in read_lines(source) for stay in animal["stays"]], shelters)
    by_id = {shelter["_id"]: shelter for shelter in shelters}
    write_lines(config.INTERIM / "animals_placed.jsonl",
                (move(animal, by_id[homes[animal["_id"]]]) for animal in read_lines(source)))
    for shelter in shelters:
        if highest[shelter["_id"]] > shelter["capacity"]:
            raise SystemExit(f"{shelter['name']} was over capacity")
    fullest = max(shelters, key=lambda shelter: highest[shelter["_id"]] / shelter["capacity"])
    log.info("%s animals in %d shelters; fullest: %s, %d of %d places", f"{len(homes):,}", len(shelters),
             fullest["name"], highest[fullest["_id"]], fullest["capacity"])
