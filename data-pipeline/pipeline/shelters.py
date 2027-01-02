"""AL-35: real shelters in Italy and Texas: data/interim/shelters.geojson and shelters.jsonl."""
import logging
import math
import re

from pipeline import config
from pipeline.files import read_json, rng, write_json, write_lines
from pipeline.web import session

log = logging.getLogger("shelters")
OVERPASS = "https://overpass-api.de/api/interpreter"
QUERY = """[out:json][timeout:90];
(nwr["amenity"="animal_shelter"]["name"]({area}); node["place"~"^(city|town|village)$"]["name"]({area}););
out center tags;"""
NOT_FOR_PETS = re.compile(r"wildlife|horse|equine|donkey|farm|sanctuary|raptor|primate|opossum|cages|pens|zoo|boarding|clinic|headquarters", re.IGNORECASE)


def distance_km(a: tuple[float, float], b: tuple[float, float]) -> float:
    """Distance between two (latitude, longitude) points on the globe (haversine formula)."""
    lat1, lng1, lat2, lng2 = map(math.radians, (*a, *b))
    h = math.sin((lat2 - lat1) / 2) ** 2 + math.cos(lat1) * math.cos(lat2) * math.sin((lng2 - lng1) / 2) ** 2
    return 12742 * math.asin(math.sqrt(h))


def position(element: dict) -> tuple[float, float]:
    point = element.get("center", element)          # a building has a centre, a node is a point itself
    return point["lat"], point["lon"]


def raw_elements() -> list[dict]:
    path = config.RAW / "osm" / "texas.json"
    if not path.exists():
        query = QUERY.format(area=",".join(map(str, config.SHELTER_AREA)))
        response = session().post(OVERPASS, data={"data": query}, timeout=120)
        response.raise_for_status()
        write_json(path, response.json())
    return read_json(path)["elements"]


def accepted_species(name: str, random) -> list[str]:
    for species, words in (("RABBIT", r"rabbit|bunny"), ("CAT", r"\bcats?\b|cattery|feline|kitt(y|en)"), ("DOG", r"canine|k-9|\bdogs?\b")):
        if re.search(words, name, re.IGNORECASE):
            return [species]
    species = ["DOG", "CAT"]
    if random.random() < 0.6:
        species.append("RABBIT")
    if random.random() < 0.5:
        species.append("BIRD")
    return species


def capacity(random) -> int:
    return random.randrange(60, 260, 10)


def italian_shelter(row: dict) -> dict:
    return {
        "name": row["name"],
        "address": {"street": row["street"], "city": row["city"], "province": row["province"], "zipCode": row["zipCode"],
                    "country": "Italy"},
        "location": {"type": "Point", "coordinates": [row["longitude"], row["latitude"]]},
        "contact": {"email": None, "phone": row["phone"], "website": row["website"]},
        "speciesAccepted": row["speciesAccepted"],
        "capacity": row["capacity"] or capacity(rng("shelter", row["name"])),
    }


def texan_shelter(element: dict, cities: list[dict], all_species: bool) -> dict:
    tags, place = element["tags"], position(element)
    random = rng("shelter", element["type"], element["id"])
    nearest = min(cities, key=lambda city: distance_km(place, position(city)))["tags"]["name"]
    street = " ".join(filter(None, (tags.get("addr:housenumber"), tags.get("addr:street"))))
    return {
        "name": tags["name"],
        "address": {"street": street or None, "city": tags.get("addr:city") or nearest, "province": "TX",
                    "zipCode": tags.get("addr:postcode"), "country": "USA"},
        "location": {"type": "Point", "coordinates": [round(place[1], 6), round(place[0], 6)]},
        "contact": {"email": tags.get("email") or tags.get("contact:email"),
                    "phone": tags.get("phone") or tags.get("contact:phone"),
                    "website": tags.get("website") or tags.get("contact:website")},
        # OpenStreetMap does not know these two: generated. One shelter takes every species.
        "speciesAccepted": ["DOG", "CAT", "RABBIT", "BIRD"] if all_species else accepted_species(tags["name"], random),
        "capacity": capacity(random),
    }


def main() -> None:
    elements = raw_elements()
    cities = [element for element in elements if "place" in element["tags"]]
    found: dict[str, dict] = {}
    for element in sorted((e for e in elements if e["tags"].get("amenity") == "animal_shelter"),
                          key=lambda e: (distance_km(config.AUSTIN, position(e)), e["id"])):
        name = element["tags"]["name"].lower()
        # "Austin Pets Alive! Cattery" is a building of "Austin Pets Alive!", which is already in the list.
        if not NOT_FOR_PETS.search(name) and not any(name.startswith(known) for known in found):
            found[name] = element
    italy = [italian_shelter(row) for row in read_json(config.ITALIAN_SHELTERS)]
    texas = [texan_shelter(element, cities, all_species=index == 0)
             for index, element in enumerate(list(found.values())[:config.TEXAS_SHELTERS])]
    shelters = [{"_id": f"S{number:03}", **shelter} for number, shelter in enumerate(italy + texas, start=1)]
    write_lines(config.INTERIM / "shelters.jsonl", shelters)
    write_json(config.INTERIM / "shelters.geojson", {"type": "FeatureCollection", "features": [
        {"type": "Feature", "id": shelter["_id"], "geometry": shelter["location"],
         "properties": {key: value for key, value in shelter.items() if key not in ("_id", "location")}}
        for shelter in shelters]})
    log.info("%d shelters: %d in Italy, %d of %d in Texas; capacity %s", len(shelters), len(italy), len(texas), len(found),
             f"{sum(shelter['capacity'] for shelter in shelters):,}")
