"""AL-42: applications with their status history: data/interim/applications.jsonl and animals_final.jsonl."""
import bisect
import logging
from collections import Counter
from datetime import datetime, timedelta

from pipeline import config
from pipeline.files import format_time, object_id, parse_time, read_lines, rng, snapshot_time, write_lines
from pipeline.matching import allowed, same_country, taste

log = logging.getLogger("applications")

MESSAGES = (
    "We have been looking for a {species} like {name} for months.", "I work from home and have a lot of time for {name}.",
    "My last {species} lived to a good age with me. I am ready for a new friend.", "Could we visit {name} this weekend?",
    "The whole family fell in love with {name}'s photo.", "I live close to the shelter and can come for several visits.", None, None,
)
APPROVED = ("Good home visit. Ready for adoption.", "Calm first meeting, all papers complete.", "Experienced adopter, references checked.", None)
CHOSEN = "Another adopter was approved for this animal."
REJECTED = ("The home does not fit this animal's needs at the moment.", "Could not be reached after three calls.",
            "The animal needs someone at home for more hours a day.")


class Adopters:
    """Finds adopters for an animal among the accounts that existed at that moment."""

    def __init__(self, adopters: list[dict]):
        self.all = sorted((a for a in adopters if a["adopterProfile"]), key=lambda a: a["createdAt"])
        self.dates = [adopter["createdAt"] for adopter in self.all]
        self.adoptions = Counter()

    def choose(self, animal: dict, before: datetime, number: int, random) -> list[dict]:
        known = bisect.bisect_left(self.dates, format_time(before))
        some = [self.all[i] for i in random.sample(range(known), min(150, known))]
        weights = {a["_id"]: (a, taste(a["adopterProfile"], animal) / (1 + 5 * self.adoptions[a["_id"]])) for a in some
                   if allowed(a["adopterProfile"], animal) and same_country(a["adopterProfile"], animal)
                   and self.adoptions[a["_id"]] < 3}
        chosen = []
        while weights and len(chosen) < number:
            key = random.choices(list(weights), [weight for _, weight in weights.values()])[0]
            chosen.append(weights.pop(key)[0])
        return chosen


def application(animal: dict, adopter: dict, created: datetime, random, status: str = "PENDING",
                decided: datetime | None = None, by: str | None = None, note: str | None = None) -> dict:
    shelter = animal["shelter"]
    message = random.choice(MESSAGES)
    history = [{"status": "PENDING", "at": format_time(created), "by": adopter["_id"]}]
    if status != "PENDING":
        history.append({"status": status, "at": format_time(decided), "by": by})
    return {
        "_id": object_id("application", adopter["_id"], animal["_id"]), "status": status, "createdAt": format_time(created),
        "decidedAt": format_time(decided) if decided else None,
        "message": message and message.format(species=animal["species"].lower(), name=animal["name"] or "this animal"),
        "staffNote": note, "shelter": {key: shelter[key] for key in ("_id", "name", "city")},
        "adopter": {"_id": adopter["_id"], "name": adopter["name"], "profile": adopter["adopterProfile"]},
        "animal": {**{key: animal[key] for key in ("_id", "name", "species", "breed")},
                   "photo": animal["photos"][0] if animal["photos"] else None},
        "history": history,
    }


def between(random, start: datetime, end: datetime) -> datetime:
    return start + (end - start) * random.random()


def for_adopted(animal: dict, adopters: Adopters, staff: list[str], random) -> list[dict]:
    """One approved application, decided at the moment of the adoption, and sometimes others that lost."""
    stay = animal["stays"][-1]
    decided = parse_time(stay["outcomeDate"])
    start = max(parse_time(stay["intakeDate"]), decided - timedelta(days=10))
    people = adopters.choose(animal, start, 1 + random.choices((0, 1, 2), (65, 25, 10))[0], random)
    if not people:
        raise SystemExit(f"No adopter fits {animal['_id']}: raise ADOPTERS in config.py")
    winner, others = people[0], people[1:]
    adopters.adoptions[winner["_id"]] += 1
    member = random.choice(staff)
    result = [application(animal, winner, between(random, start, decided), random, "APPROVED", decided, member, random.choice(APPROVED))]
    for other in others:
        created = between(random, start, decided)
        if random.random() < 0.25:
            result.append(application(animal, other, created, random, "WITHDRAWN", between(random, created, decided), other["_id"]))
        else:
            result.append(application(animal, other, created, random, "REJECTED", decided, member, CHOSEN))
    return result


def for_available(animal: dict, adopters: Adopters, staff: list[str], now: datetime, random) -> list[dict]:
    """Nothing for most animals; some have open applications and become RESERVED, some had a rejected one."""
    arrived = parse_time(animal["stays"][-1]["intakeDate"])
    result, used = [], set()
    if now - arrived > timedelta(days=20) and random.random() < 0.3:
        for person in adopters.choose(animal, arrived, 1, random):
            created = between(random, arrived, now - timedelta(days=15))
            decided = between(random, created, min(now, created + timedelta(days=7)))
            result.append(application(animal, person, created, random, "REJECTED", decided, random.choice(staff), random.choice(REJECTED)))
            used.add(person["_id"])
    if random.random() < 0.3:
        start = max(arrived, now - timedelta(days=12))
        for person in adopters.choose(animal, start, random.choices((1, 2, 3), (60, 28, 12))[0], random):
            if person["_id"] not in used:
                result.append(application(animal, person, between(random, start, now), random))
    return result


def main() -> None:
    adopters = Adopters(list(read_lines(config.INTERIM / "adopters_favorites.jsonl")))
    staff: dict[str, list[str]] = {}
    for account in read_lines(config.INTERIM / "staff.jsonl"):
        if account["shelter"]:
            staff.setdefault(account["shelter"]["_id"], []).append(account["_id"])
    now, launch, counts, documents = snapshot_time(), config.PLATFORM_START, Counter(), []

    def animals():
        for animal in read_lines(config.INTERIM / "animals_photos.jsonl"):
            random = rng("applications", animal["_id"])
            team, last, new = staff[animal["shelter"]["_id"]], animal["stays"][-1], []
            if animal["status"] == "AVAILABLE":
                new = for_available(animal, adopters, team, now, random)
                if any(entry["status"] == "PENDING" for entry in new):
                    animal["status"] = "RESERVED"          # the API's rule (AnimalReservations)
            elif animal["status"] == "ADOPTED" and last["intakeDate"] >= launch:
                new = for_adopted(animal, adopters, team, random)
            documents.extend(new)
            counts.update(entry["status"] for entry in new)
            counts[f"animals {animal['status']}"] += 1
            dates = [date for stay in animal["stays"] for date in (stay["intakeDate"], stay["outcomeDate"]) if date]
            animal["updatedAt"] = max(dates + [change["at"] for entry in new for change in entry["history"]])
            animal["version"] = 1
            yield animal

    write_lines(config.INTERIM / "animals_final.jsonl", animals())
    write_lines(config.INTERIM / "applications.jsonl", sorted(documents, key=lambda entry: (entry["createdAt"], entry["_id"])))
    log.info("%s applications: %s", f"{len(documents):,}", dict(counts))
