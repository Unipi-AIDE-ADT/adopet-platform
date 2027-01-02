"""AL-43: the import files: data/out/mongodb/*.json and data/out/neo4j/*.csv."""
import csv
import logging

from pipeline import config
from pipeline.files import read_lines, write_lines

log = logging.getLogger("export")


# ------------------------------------------------------------------ MongoDB: Extended JSON, one document per line

def date(text: str | None) -> dict | None:
    return {"$date": text} if text else None


def oid(text: str | None) -> dict | None:
    return {"$oid": text} if text else None


def mongo_animal(a: dict) -> dict:
    return {
        "_id": a["_id"], "name": a["name"], "species": a["species"], "breed": a["breed"], "color": a["color"], "sex": a["sex"],
        "birthDate": date(a["birthDate"] and a["birthDate"] + "T00:00:00Z"), "size": a["size"], "status": a["status"],
        "shelter": a["shelter"], "traits": a["traits"], "requirements": a["requirements"], "attributes": a["attributes"],
        "medical": {**a["medical"], "records": [{**r, "date": date(r["date"])} for r in a["medical"]["records"]]},
        "stays": [{**s, "intakeDate": date(s["intakeDate"]), "outcomeDate": date(s["outcomeDate"])} for s in a["stays"]],
        "photos": a["photos"], "description": a["description"], "updatedAt": date(a["updatedAt"]),
        "version": {"$numberLong": str(a["version"])},
    }


def mongo_user(u: dict) -> dict:
    return {**u, "_id": oid(u["_id"]), "createdAt": date(u["createdAt"])}


def mongo_application(a: dict) -> dict:
    return {**a, "_id": oid(a["_id"]), "createdAt": date(a["createdAt"]), "decidedAt": date(a["decidedAt"]),
            "adopter": {**a["adopter"], "_id": oid(a["adopter"]["_id"])},
            "history": [{**h, "at": date(h["at"]), "by": oid(h["by"])} for h in a["history"]]}


# ------------------------------------------------------------------ Neo4j: CSV

def write_csv(name: str, header: list[str], rows) -> None:
    path = config.OUT / "neo4j" / f"{name}.csv"
    path.parent.mkdir(parents=True, exist_ok=True)
    count = 0
    with path.open("w", encoding="utf-8", newline="") as file:
        writer = csv.writer(file, lineterminator="\n")
        writer.writerow(header)
        for count, row in enumerate(rows, start=1):
            writer.writerow(row)
    log.info("neo4j/%s.csv: %s rows", name, f"{count:,}")


def main() -> None:
    interim, mongodb = config.INTERIM, config.OUT / "mongodb"
    adopters, animals = interim / "adopters_favorites.jsonl", interim / "animals_final.jsonl"
    applications = interim / "applications.jsonl"

    def users():
        yield from read_lines(interim / "staff.jsonl")
        yield from read_lines(adopters)

    for name, documents in (("shelters", read_lines(interim / "shelters.jsonl")), ("users", map(mongo_user, users())),
                            ("animals", map(mongo_animal, read_lines(animals))),
                            ("applications", map(mongo_application, read_lines(applications)))):
        log.info("mongodb/%s.json: %s documents", name, f"{write_lines(mongodb / f'{name}.json', documents):,}")

    write_csv("adopters", ["id", "name"], ([a["_id"], a["name"]] for a in read_lines(adopters)))
    write_csv("animals", ["id", "name", "species", "status", "breed", "traits"],
              ([a["_id"], a["name"], a["species"], a["status"], a["breed"], ";".join(a["traits"])] for a in read_lines(animals)))
    write_csv("favorited", ["adopterId", "animalId"], ([a["_id"], animal] for a in read_lines(adopters) for animal in a["favorites"]))
    write_csv("adopted", ["adopterId", "animalId", "date"],
              ([a["adopter"]["_id"], a["animal"]["_id"], a["decidedAt"][:10]] for a in read_lines(applications) if a["status"] == "APPROVED"))
    write_csv("prefers", ["adopterId", "trait"], ([a["_id"], trait] for a in read_lines(adopters) if a["adopterProfile"]
                                                  for trait in a["adopterProfile"]["preferences"]["traits"]))
