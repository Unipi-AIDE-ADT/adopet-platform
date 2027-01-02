"""AL-37 (2/2): gives animals a photo of their breed: data/interim/animals_photos.jsonl, out/photos/photos.csv."""
import csv
import logging
from collections import Counter
from datetime import timedelta

from pipeline import config
from pipeline.animals import size_of
from pipeline.files import format_time, read_json, read_lines, rng, snapshot_time, write_lines

log = logging.getLogger("photos")


def cat_colour(color: str | None) -> str:
    text = (color or "").lower()
    if any(word in text for word in ("tortie", "calico", "torbie", "tortoise")):
        return "TORTIE"
    if "black" in text and "white" in text and "tabby" not in text:
        return "BLACK_WHITE"
    if any(word in text for word in ("orange", "cream", "red", "apricot", "flame")):
        return "ORANGE"
    if "tabby" in text or "brown" in text:
        return "TABBY"
    return next((name for word, name in (("black", "BLACK"), ("blue", "BLUE"), ("gray", "BLUE"), ("white", "WHITE"))
                 if word in text), "TABBY")


def candidates(animal: dict, base: str, pool: dict, sizes: dict) -> tuple[str, list[dict]]:
    """The breed's own photos, else a cat of the same colour or a dog of the same size, else any of the species."""
    species = animal["species"]
    if species == "CAT" and (base.startswith("Domestic") or not pool.get((species, base))):
        photos = pool.get((species, f"Domestic {cat_colour(animal['color'])}"), [])
        if photos:
            return "colour", photos
    if photos := pool.get((species, base)):
        return "breed", photos
    if species == "DOG":
        photos = [photo for (kind, name), some in pool.items() for photo in some
                  if kind == species and sizes.get((kind, name)) == animal["size"]]
        if photos:
            return "size", photos
    return "species", [photo for (kind, _), some in pool.items() if kind == species for photo in some]


def main() -> None:
    pool: dict[tuple, list[dict]] = {}
    for photo in read_lines(config.INTERIM / "photo_pool.jsonl"):
        pool.setdefault((photo["species"], photo["base"]), []).append(photo)
    breeds = read_json(config.INTERIM / "breeds.json")
    bases = {(breed["species"], breed["name"]): breed["base"] for breed in breeds}
    sizes = {(breed["species"], breed["base"]): size_of(breed["species"], breed["weightKg"]) for breed in breeds}
    since = format_time(snapshot_time() - timedelta(days=30.4 * config.PHOTO_MONTHS))
    counts, rows = Counter(), []

    def animals():
        for animal in read_lines(config.INTERIM / "animals_described.jsonl"):
            last = animal["stays"][-1]
            visible = animal["status"] == "AVAILABLE" or (animal["status"] == "ADOPTED" and last["outcomeDate"] >= since)
            animal["photos"] = []
            if visible:
                match, photos = candidates(animal, bases[animal["species"], animal["breed"]], pool, sizes)
                counts[match if photos else "none"] += 1
                if photos:
                    photo = rng("photo", animal["_id"]).choice(photos)
                    key = f"animals/{animal['shelter']['_id']}/{animal['_id']}/1.jpg"
                    animal["photos"] = [key]
                    rows.append([key, photo["file"], photo["author"], photo["licence"], photo["url"]])
            yield animal

    write_lines(config.INTERIM / "animals_photos.jsonl", animals())
    path = config.OUT / "photos" / "photos.csv"
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="") as file:
        writer = csv.writer(file)
        writer.writerow(["key", "file", "author", "licence", "url"])
        writer.writerows(rows)
    log.info("photos by kind of match: %s", dict(counts))
