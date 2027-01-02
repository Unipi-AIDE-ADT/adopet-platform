"""AL-40: shelter staff and super admins: data/interim/staff.jsonl."""
import logging
from datetime import timedelta

from faker import Faker

from pipeline import config
from pipeline.adopters import password_hash
from pipeline.files import format_time, object_id, parse_time, read_lines, write_lines

log = logging.getLogger("staff")


def accounts():
    names = {"Italy": Faker("it_IT"), "USA": Faker("en_US")}
    for fake in names.values():
        fake.seed_instance(config.SEED + 1)
    created = format_time(parse_time(config.PLATFORM_START + "T00:00:00Z") - timedelta(days=90))

    def account(role: str, email: str, secret: str, shelter: dict | None, country: str) -> dict:
        fake = names[country]
        return {"_id": object_id(role, email), "email": email, "passwordHash": secret,
                "name": f"{fake.first_name()} {fake.last_name()}", "role": role, "createdAt": created, "shelter": shelter}

    secret = password_hash(config.env("SEED_STAFF_PASSWORD"))
    for shelter in read_lines(config.INTERIM / "shelters.jsonl"):
        link = {"_id": shelter["_id"], "name": shelter["name"], "city": shelter["address"]["city"]}
        for number in range(1, 2 + shelter["capacity"] // 80):        # 1 to 4 people, by size
            yield account("STAFF", f"staff{number}.{shelter['_id'].lower()}@example.com", secret, link,
                          shelter["address"]["country"])
    secret = password_hash(config.env("SEED_ADMIN_PASSWORD"))
    for number in range(1, config.ADMINS + 1):
        yield account("ADMIN", f"admin{number}@example.com", secret, None, "Italy")


def main() -> None:
    count = write_lines(config.INTERIM / "staff.jsonl", accounts())
    log.info("%d staff and admin accounts", count)
