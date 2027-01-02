"""AL-28: pairs every intake with its outcome: one line per animal in data/interim/stays.jsonl."""
import logging
from collections import Counter

import pandas as pd

from pipeline import config
from pipeline.clean import DEAD
from pipeline.files import parse_time, write_lines

log = logging.getLogger("stays")
HOUR = 3600


def read(name: str) -> dict[str, list[dict]]:
    """The records of each animal. Empty cells become None."""
    frame = pd.read_csv(config.INTERIM / f"{name}.csv", dtype=str, keep_default_na=False)
    animals: dict[str, list[dict]] = {}
    for row in frame.to_dict("records"):
        animals.setdefault(row["animalId"], []).append({key: value or None for key, value in row.items()})
    return animals


def pair(intakes: list[dict], outcomes: list[dict], counts: Counter) -> list[dict]:
    """Walks through one animal's records in date order. An intake opens a stay, an outcome closes it."""
    intakes = list(intakes)
    for outcome in outcomes:
        # New records name their own intake date. Add the intake when its row is missing:
        # the animal arrived before the shelter changed its software.
        start = outcome["intakeTime"]
        if start and start <= outcome["time"] and not any(
                abs((parse_time(i["time"]) - parse_time(start)).total_seconds()) < 48 * HOUR for i in intakes):
            intakes.append({"time": start, "type": None, "condition": None, "place": None, "system": "new"})
            counts["intakes taken from the outcome row"] += 1
    events = sorted([(i["time"], 0, i) for i in intakes] + [(o["time"], 1, o) for o in outcomes],
                    key=lambda event: event[:2])
    stays, opened = [], None
    for _, kind, record in events:
        if kind == 0:
            if opened:
                counts["intakes without an outcome"] += 1
            opened = record
        elif opened is None:
            counts["outcomes without an intake"] += 1
        else:
            stays.append((opened, record))
            opened = None
    if opened:
        if opened["system"] == "new":
            stays.append((opened, None))          # still in the shelter
        else:
            counts["left open in the old files"] += 1
    kept = [(i, o) for i, o in stays if i["condition"] != DEAD and not (o and o["type"] == DEAD)]
    counts["dead on arrival"] += len(stays) - len(kept)
    return [{"intakeDate": i["time"], "intakeType": i["type"], "intakeCondition": i["condition"],
             "foundLocation": i["place"], "outcomeDate": o and o["time"], "outcomeType": o and o["type"],
             "outcomeSubtype": o and o["subtype"]} for i, o in kept]


def latest(records: list[dict], field: str):
    """The newest value that is filled in."""
    return next((r[field] for r in reversed(records) if r.get(field) not in (None, "UNKNOWN")), None)


def animals():
    intakes, outcomes, counts = read("intakes"), read("outcomes"), Counter()
    for animal_id in sorted(intakes.keys() | outcomes.keys()):
        mine, theirs = intakes.get(animal_id, []), outcomes.get(animal_id, [])
        stays = pair(mine, theirs, counts)
        if not stays:
            counts["animals without any complete stay"] += 1
            continue
        records = sorted(mine + theirs, key=lambda record: record["time"])
        counts["animals"] += 1
        counts["stays"] += len(stays)
        counts["open stays"] += stays[-1]["outcomeDate"] is None
        yield {"_id": animal_id, "name": latest(records, "name"), "species": latest(records, "species"),
               "sourceBreed": latest(records, "breed"), "color": latest(records, "color"),
               "sex": latest(records, "sex") or "UNKNOWN", "birthDate": latest(records, "birthDate"),
               "neutered": any(r["neutered"] == "True" for r in records), "stays": stays}
    for label, count in counts.most_common():
        log.info("%s: %s", label, f"{count:,}")


def main() -> None:
    write_lines(config.INTERIM / "stays.jsonl", animals())
