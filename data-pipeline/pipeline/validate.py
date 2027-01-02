"""AL-44: checks the import files. Ends with an error when a rule is broken, so a bad dataset is never imported."""
import csv
import logging
from collections import Counter, defaultdict

from pipeline import config
from pipeline.files import format_time, read_json, read_lines, snapshot_time
from pipeline.matching import same_country
from pipeline.vocabulary import EXPERIENCE, SIZES, SPECIES, STATUSES, TRAITS

log = logging.getLogger("validate")


class Report:
    def __init__(self):
        self.problems, self.examples = Counter(), {}

    def check(self, correct: bool, rule: str, example) -> None:
        if not correct:
            self.problems[rule] += 1
            self.examples.setdefault(rule, example)


def day(value: dict | None) -> str | None:
    return value["$date"] if value else None


def check_animals(report: Report, shelters: dict, now: str) -> dict[str, dict]:
    breeds = {(breed["species"], breed["name"]) for breed in read_json(config.BREED_CATALOG)}
    animals, inside = {}, Counter()
    for a in read_lines(config.OUT / "mongodb/animals.json"):
        key, shelter = a["_id"], shelters.get(a["shelter"]["_id"])
        report.check(key not in animals, "animal ids are unique", key)
        report.check(a["species"] in SPECIES and a["status"] in STATUSES and a["size"] in SIZES, "fixed values of animals", key)
        report.check((a["species"], a["breed"]) in breeds, "the breed is in breeds.json", key)
        report.check(set(a["traits"]) <= set(TRAITS) and len(set(a["traits"])) == len(a["traits"]), "traits are valid and unique", key)
        report.check(a["requirements"]["minExperience"] in EXPERIENCE, "experience is valid", key)
        report.check(shelter is not None and a["species"] in shelter["speciesAccepted"], "the shelter accepts the species", key)
        report.check(shelter is not None and a["shelter"] == {"_id": shelter["_id"], "name": shelter["name"],
                     "city": shelter["address"]["city"], "location": shelter["location"]}, "the shelter copy is correct", key)

        dates = [day(stay[field]) for stay in a["stays"] for field in ("intakeDate", "outcomeDate")]
        is_open = dates[-1] is None
        closed = dates[:-1] if is_open else dates
        report.check(None not in closed, "only the last stay may be open", key)
        report.check(None in closed or closed == sorted(closed), "stays are in date order", key)
        report.check(None in closed or closed[-1] <= now, "no date in the future", key)
        report.check(a["birthDate"] is None or day(a["birthDate"])[:10] <= dates[0][:10], "born before the first intake", key)
        report.check(all(dates[0] <= day(record["date"]) <= now for record in a["medical"]["records"]), "medical dates are possible", key)

        outcome = a["stays"][-1]["outcomeType"]
        right = a["status"] in ("AVAILABLE", "RESERVED") if is_open else a["status"] == ("ADOPTED" if outcome == "Adoption" else "CLOSED")
        report.check(right, "the status follows from the last stay", key)
        report.check(all(photo.startswith(f"animals/{a['shelter']['_id']}/{key}/") for photo in a["photos"]), "photo keys", key)
        inside[a["shelter"]["_id"]] += is_open
        animals[key] = {"status": a["status"], "intake": dates[-2], "outcome": dates[-1], "name": a["name"]}
    for key, count in inside.items():
        report.check(count <= shelters[key]["capacity"], "shelters are not over capacity", key)
    return animals


def check_users(report: Report, shelters: dict, animals: dict) -> dict[str, dict]:
    users, emails = {}, set()
    for u in read_lines(config.OUT / "mongodb/users.json"):
        key = u["_id"]["$oid"]
        report.check(key not in users and u["email"] not in emails, "user ids and emails are unique", key)
        report.check(u["email"].endswith("@example.com"), "no real email address", key)
        report.check(u["passwordHash"].startswith("$2a$10$") and len(u["passwordHash"]) == 60, "password hashes are BCrypt", key)
        report.check((u["role"] == "STAFF") == bool(u.get("shelter")), "staff, and only staff, have a shelter", key)
        report.check(not u.get("shelter") or u["shelter"]["_id"] in shelters, "the staff's shelter exists", key)
        saved = u.get("favorites", [])
        report.check(len(saved) <= 100 and len(set(saved)) == len(saved), "at most 100 different favourites", key)
        report.check(all(animal in animals for animal in saved), "favourites exist", key)
        emails.add(u["email"])
        users[key] = {"role": u["role"], "created": day(u["createdAt"]), "shelter": (u.get("shelter") or {}).get("_id")}
    return users


def check_applications(report: Report, animals: dict, users: dict, now: str) -> Counter:
    per_animal, open_pairs, statuses = defaultdict(Counter), Counter(), Counter()
    for a in read_lines(config.OUT / "mongodb/applications.json"):
        key, status = a["_id"]["$oid"], a["status"]
        adopter, animal = users.get(a["adopter"]["_id"]["$oid"]), animals.get(a["animal"]["_id"])
        if adopter is None or animal is None:
            report.check(False, "the application's adopter and animal exist", key)
            continue
        statuses[status] += 1
        per_animal[a["animal"]["_id"]][status] += 1
        history = [day(change["at"]) for change in a["history"]]
        report.check(adopter["role"] == "ADOPTER" and adopter["created"] <= day(a["createdAt"]), "the adopter had an account", key)
        report.check(a["adopter"]["profile"] is not None, "the adopter had a complete profile", key)
        report.check(history == sorted(history) and history[0] == day(a["createdAt"]) and history[-1] <= now, "history is in date order", key)
        report.check(a["history"][0]["status"] == "PENDING" and a["history"][-1]["status"] == status, "history ends with the status", key)
        report.check((status == "PENDING") == (a["decidedAt"] is None), "only decided applications have a decision date", key)
        report.check(animal["intake"] <= day(a["createdAt"]), "applied after the animal arrived", key)
        report.check(same_country(a["adopter"]["profile"], {"shelter": a["shelter"]}), "the adopter lives in the shelter's country", key)
        if status == "PENDING":
            open_pairs[a["adopter"]["_id"]["$oid"], a["animal"]["_id"]] += 1
        elif status in ("APPROVED", "REJECTED"):
            report.check(users[a["history"][-1]["by"]["$oid"]]["shelter"] == a["shelter"]["_id"], "decided by staff of the shelter", key)
        if status == "APPROVED":
            report.check(day(a["decidedAt"]) == animal["outcome"], "approved at the moment of the adoption", key)
    report.check(all(count == 1 for count in open_pairs.values()), "one open application per adopter and animal", "-")
    for key, animal in animals.items():
        mine = per_animal[key]
        report.check((animal["status"] == "RESERVED") == (mine["PENDING"] > 0), "reserved = has an open application", key)
        expected = animal["status"] == "ADOPTED" and animal["intake"] >= config.PLATFORM_START
        report.check(mine["APPROVED"] == int(expected), "one approval per adopted animal", key)
    return statuses


def check_graph(report: Report, animals: dict, users: dict, approved: int) -> None:
    def rows(name: str) -> list[dict]:
        with (config.OUT / "neo4j" / f"{name}.csv").open(encoding="utf-8", newline="") as file:
            return list(csv.DictReader(file))

    adopters = {key for key, user in users.items() if user["role"] == "ADOPTER"}
    report.check({row["id"] for row in rows("adopters")} == adopters, "the graph has every adopter", "adopters.csv")
    graph = {row["id"]: row for row in rows("animals")}
    report.check(graph.keys() == animals.keys(), "the graph has every animal", "animals.csv")
    report.check(all(row["status"] == animals[key]["status"] for key, row in graph.items()), "same status in both databases", "animals.csv")
    report.check(len(rows("adopted")) == approved, "one ADOPTED edge per approval", "adopted.csv")
    for name in ("favorited", "adopted"):
        for row in rows(name):
            report.check(row["adopterId"] in adopters and row["animalId"] in animals, "edges connect existing nodes", row)
    for row in rows("prefers"):
        report.check(row["adopterId"] in adopters and row["trait"] in TRAITS, "edges connect existing nodes", row)


def main() -> None:
    report, now = Report(), format_time(snapshot_time())
    shelters = {shelter["_id"]: shelter for shelter in read_lines(config.OUT / "mongodb/shelters.json")}
    animals = check_animals(report, shelters, now)
    users = check_users(report, shelters, animals)
    statuses = check_applications(report, animals, users, now)
    check_graph(report, animals, users, statuses["APPROVED"])
    log.info("%d shelters, %s users, %s animals, %s applications", len(shelters), f"{len(users):,}", f"{len(animals):,}",
             f"{statuses.total():,}")
    for rule, count in report.problems.most_common():
        log.error("BROKEN: %s (%d times, for example %s)", rule, count, report.examples[rule])
    if report.problems:
        raise SystemExit(f"{len(report.problems)} rules are broken: do not import this dataset")
    log.info("All rules hold")
