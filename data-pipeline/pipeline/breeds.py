"""AL-31: turns Austin's breed texts into one clean list of breeds and describes each breed."""
import csv
import logging
import re
from collections import Counter

from pipeline import config
from pipeline.files import read_json, read_lines, write_json

log = logging.getLogger("breeds")
MIXED = "Mixed Breed"

# The two Austin systems and the photo collections name the same breed differently. Key: lower case.
ALIASES = {
    "DOG": {
        "american pit bull terrier": "Pit Bull", "chihuahua - smooth": "Chihuahua Shorthair",
        "chihuahua": "Chihuahua Shorthair", "chihuahua - long-hair": "Chihuahua Longhair",
        "poodle - miniature": "Miniature Poodle", "poodle - toy": "Toy Poodle", "poodle - standard": "Standard Poodle",
        "poodle - unspecified": "Miniature Poodle", "staffordshire": "American Staffordshire Terrier",
        "staffordshire bullterrier": "Staffordshire Bull Terrier", "catahoula": "Catahoula Leopard Dog",
        "maltese": "Maltese Terrier", "maltese dog": "Maltese Terrier", "anatol shepherd": "Anatolian Shepherd",
        "chinese sharpei": "Shar Pei", "dachshund - standard": "Dachshund", "dachshund - miniature": "Dachshund",
        "dachshund - miniature smooth haired": "Dachshund", "dachshund longhair": "Dachshund",
        "dachshund wirehair": "Dachshund", "schnauzer - miniature": "Miniature Schnauzer",
        "schnauzer - standard": "Standard Schnauzer", "schnauzer - giant": "Giant Schnauzer",
        "doberman pinsch": "Doberman Pinscher", "doberman": "Doberman Pinscher", "rhod ridgeback": "Rhodesian Ridgeback",
        "pbgv": "Petit Basset Griffon Vendeen", "cavalier span": "Cavalier King Charles Spaniel",
        "queensland heeler": "Australian Cattle Dog", "parson russell terrier": "Parson Russell Terrier",
        "jack russell": "Jack Russell Terrier", "german shorthaired": "German Shorthair Pointer",
        "german short-haired pointer": "German Shorthair Pointer", "german shorthaired pointer": "German Shorthair Pointer",
        "alsatian": "German Shepherd", "german shepherd dog": "German Shepherd", "saint bernard": "St. Bernard",
        "st. bernard rough coat": "St. Bernard", "st. bernard smooth coat": "St. Bernard", "malamute": "Alaskan Malamute",
        "pembroke": "Pembroke Welsh Corgi", "cardigan": "Cardigan Welsh Corgi", "collie rough": "Collie",
        "collie smooth": "Collie", "collie - rough": "Collie", "collie - smooth": "Collie", "west highland": "West Highland White Terrier",
        "soft coated wheaten terrier": "Soft Coated Wheaten Terrier", "wheaten terrier": "Soft Coated Wheaten Terrier",
        "blue lacy": "Blue Lacy", "bluetick": "Bluetick Hound", "redbone": "Redbone Hound", "plott hound": "Plott Hound",
        "collie": "Collie", "english bulldog": "Bulldog", "old english bulldog": "Bulldog", "flat coat retriever": "Flat-Coated Retriever",
        "flat coated retriever": "Flat-Coated Retriever", "wire hair fox terrier": "Wire Fox Terrier",
        "fox terrier - wire": "Wire Fox Terrier", "fox terrier - smooth": "Smooth Fox Terrier", "smooth fox terrier": "Smooth Fox Terrier",
        "english pointer": "Pointer", "bruss griffon": "Brussels Griffon", "schnauzer giant": "Giant Schnauzer",
        "belgian shepherd dog - malinois": "Belgian Malinois", "belgian shepherd dog": "Belgian Malinois",
        "dachshund - smooth": "Dachshund", "jack russell terrier - wire-haired": "Jack Russell Terrier", "shepherd": "German Shepherd",
        "welsh corgi car": "Cardigan Welsh Corgi", "welsh corgi pem": "Pembroke Welsh Corgi", "terrier": MIXED, "hound": MIXED,
        "mixed breed": MIXED, "unknown": MIXED, "unknown - dispatch only": MIXED, "unspecified": MIXED, "bull terrier": "Bull Terrier",
        "chinese crested dog": "Chinese Crested", "mexican hairless": "Mexican Hairless", "shih-tzu": "Shih Tzu",
    },
    "CAT": {
        "domestic long hair": "Domestic Longhair", "domestic shorthair": "Domestic Shorthair", "russian": "Russian Blue",
        "siamese cat": "Siamese", "pixiebob shorthair": "Pixiebob",
    },
    "RABBIT": {
        "bunny rabbit": "Rabbit", "rabbit sh": "Rabbit", "rabbit lh": "Rabbit", "lop-holland": "Holland Lop",
        "lop-mini": "Mini Lop", "lop-english": "English Lop", "lop-french": "French Lop", "lop eared": "Mini Lop",
        "dwarf lop": "Mini Lop", "lop-amer fuzzy": "American Fuzzy Lop", "netherlnd dwarf": "Netherland Dwarf",
        "new zealand wht": "New Zealand", "rex-mini": "Mini Rex", "dwarf hotot": "Hotot",
    },
    "BIRD": {
        "budgerigar": "Parakeet", "budgerigar/budgie": "Parakeet", "parakeet (other)": "Parakeet", "quaker parrot": "Quaker",
        "bantam": "Chicken", "rooster": "Chicken", "rhode island": "Chicken", "barred rock": "Chicken",
        "silkie": "Chicken", "australorp": "Chicken", "leghorn": "Chicken", "orpington": "Chicken", "gamefowl": "Chicken",
        "chinese silky bantam": "Chicken", "muscovy": "Duck", "muscovy duck": "Duck", "duck - peking": "Duck",
    },
}
# Names that the breed APIs use for our breeds.
API_NAMES = {
    "Pit Bull": "American Pit Bull Terrier", "Chihuahua Shorthair": "Chihuahua", "Chihuahua Longhair": "Chihuahua",
    "German Shepherd": "German Shepherd Dog", "Maltese Terrier": "Maltese", "Anatolian Shepherd": "Anatolian Shepherd Dog",
    "Shar Pei": "Chinese Shar-Pei", "German Shorthair Pointer": "German Shorthaired Pointer", "Miniature Poodle": "Poodle (Miniature)",
    "Toy Poodle": "Poodle (Toy)", "Standard Poodle": "Poodle (Standard)", "St. Bernard": "Saint Bernard", "Bluetick Hound": "Bluetick Coonhound",
    "Redbone Hound": "Redbone Coonhound", "Brussels Griffon": "Griffon Bruxellois", "Domestic Shorthair": "American Shorthair",
}
# Breeds that the APIs do not have: temperament, weight in kg, life span. Written by the team.
OWN = {
    "DOG": {
        "": ("Friendly, Playful, Loyal", 18, "10 - 14 years"),
        "Chihuahua Shorthair": ("Devoted, Lively, Alert, Self-confidence", 2.5, "12 - 16 years"),
        "Chihuahua Longhair": ("Devoted, Lively, Alert, Self-confidence", 2.5, "12 - 16 years"),
        "Collie": ("Gentle, Loyal, Active, Friendly", 27, "12 - 14 years"),
        "Miniature Poodle": ("Intelligent, Active, Playful, Loving", 6, "12 - 15 years"),
        "Toy Poodle": ("Intelligent, Active, Playful, Loving", 3, "12 - 15 years"),
        "Standard Poodle": ("Intelligent, Active, Alert, Proud", 26, "12 - 15 years"),
        "Mastiff": ("Calm, Gentle, Protective, Dignified", 85, "6 - 10 years"),
        "Bulldog": ("Calm, Gentle, Affectionate, Willful", 22, "8 - 10 years"),
        "Dachshund": ("Clever, Stubborn, Playful, Lively", 9, "12 - 15 years"),
        "Jack Russell Terrier": ("Energetic, Playful, Stubborn, Lively", 7, "13 - 16 years"),
        "Blue Lacy": ("Energetic, Alert, Independent", 20, "12 - 16 years"),
        "Black Mouth Cur": ("Energetic, Protective, Loving", 30, "12 - 16 years"),
        "Plott Hound": ("Alert, Active, Loyal", 23, "12 - 14 years"),
        "Carolina Dog": ("Shy, Independent, Gentle", 18, "12 - 15 years"),
        "Pointer": ("Active, Affectionate, Even Tempered", 27, "12 - 17 years"),
    },
    "CAT": {
        "": ("Independent, Playful, Affectionate", 4.5, "12 - 18 years"),
        "Domestic Medium Hair": ("Affectionate, Calm, Independent", 4.5, "12 - 18 years"),
        "Domestic Longhair": ("Gentle, Calm, Affectionate", 5, "12 - 18 years"),
        "Snowshoe": ("Affectionate, Social, Playful", 4.5, "14 - 19 years"),
    },
    "RABBIT": {
        "": ("Gentle, Shy, Curious", 2.5, "8 - 12 years"),
        "Rabbit": ("Gentle, Shy, Curious", 2.5, "8 - 12 years"),
        "Flemish Giant": ("Calm, Gentle, Friendly", 6.5, "8 - 10 years"),
        "Holland Lop": ("Playful, Friendly, Gentle", 1.6, "7 - 12 years"),
        "Lionhead": ("Shy, Playful, Affectionate", 1.5, "7 - 10 years"),
        "Rex": ("Calm, Affectionate, Playful", 3.8, "8 - 12 years"),
        "Californian": ("Calm, Gentle, Shy", 4.2, "5 - 10 years"),
        "English Spot": ("Energetic, Playful, Curious", 2.9, "5 - 9 years"),
    },
    "BIRD": {
        "": ("Social, Active, Curious", 0.3, "5 - 15 years"),
        "Chicken": ("Social, Calm, Curious", 2.5, "5 - 8 years"),
        "Duck": ("Social, Active, Shy", 3, "8 - 12 years"),
        "Parakeet": ("Playful, Social, Active", 0.04, "5 - 10 years"),
        "Cockatiel": ("Affectionate, Social, Playful", 0.1, "10 - 20 years"),
        "Pigeon": ("Calm, Gentle, Social", 0.35, "6 - 15 years"),
        "Dove": ("Calm, Gentle, Shy", 0.15, "8 - 15 years"),
    },
    "OTHER": {"": ("Curious", 2, None)},
}


def base_breed(species: str, text: str | None) -> tuple[str, bool]:
    """"Border Terrier/Border Collie" -> ("Border Terrier", True). The flag says "a mix"."""
    text = (text or "").strip().replace("Black/Tan Hound", "Black and Tan Coonhound")
    aliases = ALIASES.get(species, {})
    if text.lower() in aliases:
        return aliases[text.lower()], False
    mix = text.endswith(" Mix") or "/" in text
    first = text.removesuffix(" Mix").split("/")[0].strip()
    # "Mixed Breed" is used for anything that names no breed.
    return aliases.get(first.lower(), first.title() if first.isupper() else first) or MIXED, mix


def breed_name(species: str, base: str, mix: bool) -> str:
    """Only dogs keep "Mix": every domestic cat is a mix, and for rabbits and birds it says nothing."""
    return f"{base} Mix" if mix and species == "DOG" and base != MIXED else base


def key_of(name: str) -> str:
    return re.sub(r"[^a-z]", "", name.lower())


def numbers(text) -> list[float]:
    return [float(n) for n in re.findall(r"\d+(?:\.\d+)?", str(text or ""))]


def from_api(breed: dict) -> dict | None:
    weights = numbers((breed.get("weight") or {}).get("metric"))
    temperament = breed.get("temperament") or ""
    words = temperament if isinstance(temperament, list) else temperament.split(",")
    words = [word.strip() for word in words if word.strip()]
    if not weights or not words:
        return None
    return {"temperament": words, "weightKg": round(sum(weights) / len(weights), 1), "lifeSpan": breed.get("life_span")}


def describe(species: str, base: str, api: dict) -> tuple[dict, str]:
    found = api.get((species, key_of(API_NAMES.get(base, base)))) or api.get((species, key_of(base)))
    if found:
        return found, "api"
    words, weight, life = OWN[species].get(base) or OWN[species][""]
    return {"temperament": words.split(", "), "weightKg": weight, "lifeSpan": life}, "team" if base in OWN[species] else "default"


def main() -> None:
    minimum = 2 if (read_json(config.RAW / "austin" / "manifest.json"))["sample"] else config.MIN_BREED_ANIMALS
    api = {}
    for species, name in (("DOG", "dog"), ("CAT", "cat")):
        for breed in read_json(config.RAW / "breeds" / f"{name}.json"):
            if described := from_api(breed):
                api[species, key_of(breed["name"])] = described

    texts = Counter((animal["species"], animal["sourceBreed"]) for animal in read_lines(config.INTERIM / "stays.jsonl"))
    per_base = Counter()
    for (species, text), count in texts.items():
        per_base[species, base_breed(species, text)[0]] += count

    mapping, breeds, unmatched = [], {}, Counter()
    for (species, text), count in sorted(texts.items(), key=lambda item: (item[0][0], item[0][1] or "")):
        base, mix = base_breed(species, text)
        if per_base[species, base] < minimum:
            base = MIXED
        name = breed_name(species, base, mix)
        mapping.append({"species": species, "text": text, "breed": name, "animals": count})
        if (species, name) not in breeds:
            described, source = describe(species, base, api)
            breeds[species, name] = {"code": f"{species}_{re.sub(r'[^A-Z]+', '_', name.upper()).strip('_')}", "name": name,
                                     "base": base, "species": species, **described, "source": source, "animals": 0}
        breeds[species, name]["animals"] += count
        if breeds[species, name]["source"] == "default" and base != MIXED:
            unmatched[species, base] += count
    for species in OWN:                            # staff can always choose "Mixed Breed"
        described, source = describe(species, MIXED, {})
        breeds.setdefault((species, MIXED), {"code": f"{species}_MIXED_BREED", "name": MIXED, "base": MIXED,
                                             "species": species, **described, "source": source, "animals": 0})

    breeds = [breeds[key] for key in sorted(breeds)]
    write_json(config.INTERIM / "breeds.json", breeds)
    write_json(config.INTERIM / "breed_mapping.json", mapping)
    write_json(config.BREED_CATALOG, [{"name": breed["name"], "species": breed["species"]} for breed in breeds])
    with (config.INTERIM / "breeds_unmatched.csv").open("w", encoding="utf-8", newline="") as file:
        writer = csv.writer(file)
        writer.writerow(["species", "breed", "animals"])
        writer.writerows([*key, count] for key, count in unmatched.most_common())
    total = sum(texts.values())
    log.info("%s breed texts -> %d breeds; %d breeds (%.1f%% of the animals) use the species' default description",
             f"{len(texts):,}", len(breeds), len(unmatched), 100 * sum(unmatched.values()) / total)
