"""AL-39: generated adopters with their home profile: data/interim/adopters.jsonl. No real person is in it."""
import logging
import re
import unicodedata
from datetime import timedelta

import bcrypt
from faker import Faker

from pipeline import config
from pipeline.files import format_time, object_id, parse_time, read_lines, rng, scaled, snapshot_time, write_lines

log = logging.getLogger("adopters")


def password_hash(password: str) -> str:
    """BCrypt as the API writes it ($2a$10$). Slow on purpose, so all generated accounts of a kind share one hash."""
    if len(password) < 12:
        raise SystemExit("The passwords of the generated accounts need at least 12 characters")
    return bcrypt.hashpw(password.encode(), bcrypt.gensalt(rounds=10, prefix=b"2a")).decode()


def email_of(name: str, number: int) -> str:
    """example.com is reserved for examples: a message sent there reaches nobody."""
    plain = unicodedata.normalize("NFKD", name).encode("ascii", "ignore").decode().lower()       # Nicolò -> nicolo
    return f"{re.sub(r'[^a-z]+', '.', plain).strip('.')}.{number}@example.com"


def profile(random, cities: list[str]) -> dict:
    house = random.random() < 0.55
    area = random.randrange(80, 260, 5) if house else random.randrange(30, 130, 5)
    garden = random.random() < (0.85 if house else 0.08)
    children = random.random() < (0.45 if house else 0.25)
    pets = random.choices(([], ["DOG"], ["CAT"], ["DOG", "CAT"], ["BIRD"]), (55, 18, 17, 6, 4))[0]
    species = random.choices((["DOG"], ["CAT"], ["DOG", "CAT"], ["RABBIT"], ["BIRD"], []), (42, 27, 17, 3, 2, 9))[0]

    sizes = ["SMALL", "MEDIUM", "LARGE"] if house and garden else ["SMALL", "MEDIUM"] if house else ["SMALL"]
    wanted = ["GOOD_WITH_CHILDREN"] if children else []
    wanted += ["GOOD_WITH_PETS"] if pets else []
    wanted += [] if house else ["APARTMENT_FRIENDLY"]
    character = random.sample(("CALM", "PLAYFUL", "ENERGETIC", "AFFECTIONATE", "INDEPENDENT", "HOUSE_TRAINED"), random.randint(1, 3))
    if {"CALM", "ENERGETIC"} <= set(character):
        character.remove("ENERGETIC")
    youngest, oldest = random.choices(((None, None), (None, 24), (6, 96), (12, None), (60, None)), (45, 20, 15, 14, 6))[0]
    return {
        "city": random.choice(cities),
        "housing": {"type": "HOUSE" if house else "APARTMENT", "areaSqm": area, "hasGarden": garden,
                    "isRented": random.random() < (0.25 if house else 0.7)},
        "household": {"hasChildren": children, "otherPets": list(pets)},
        "experience": random.choices(("BEGINNER", "INTERMEDIATE", "EXPERT"), (45, 40, 15))[0],
        "hoursAwayDaily": random.choices(range(0, 11), (6, 4, 6, 8, 14, 14, 14, 10, 14, 6, 4))[0],
        "preferences": {"species": list(species), "sizes": sizes, "minAgeMonths": youngest, "maxAgeMonths": oldest,
                        "traits": wanted + character},
    }


def adopters():
    names = {"Italy": Faker("it_IT"), "USA": Faker("en_US")}
    for fake in names.values():
        fake.seed_instance(config.SEED)
    shared = password_hash(config.env("SEED_PASSWORD"))
    cities: dict[str, list[str]] = {}
    for country, city in sorted({(s["address"]["country"], s["address"]["city"]) for s in read_lines(config.INTERIM / "shelters.jsonl")}):
        cities.setdefault(country, []).append(city)
    launch = parse_time(config.PLATFORM_START + "T00:00:00Z")
    days = (snapshot_time() - launch).total_seconds() / 86400
    for number in range(1, scaled(config.ADOPTERS) + 1):
        random = rng("adopter", number)
        country = "Italy" if random.random() < config.ITALY_SHARE else "USA"
        fake = names[country]
        name = f"{fake.first_name()} {fake.last_name()}"
        # A quarter signed up in the two months before the launch, the others evenly since then.
        after = random.uniform(-60, 0) if random.random() < 0.25 else random.uniform(0, days - 1)
        yield {"_id": object_id("adopter", number), "email": email_of(name, number), "passwordHash": shared, "name": name,
               "role": "ADOPTER", "createdAt": format_time(launch + timedelta(days=after)), "favorites": [],
               # Some people never fill in their profile. They can save animals but not apply.
               "adopterProfile": profile(random, cities[country]) if random.random() < 0.92 else None}


def main() -> None:
    count = write_lines(config.INTERIM / "adopters.jsonl", adopters())
    log.info("%s adopters", f"{count:,}")
