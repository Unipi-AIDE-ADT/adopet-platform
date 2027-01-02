"""AL-37 (1/2): collects photos, resizes them and notes author and licence: data/interim/photo_pool."""
import io
import logging
import re
import tarfile
import time
from collections import Counter

from PIL import Image, ImageOps

from pipeline import config
from pipeline.breeds import base_breed
from pipeline.files import write_lines
from pipeline.web import session

log = logging.getLogger("photos_fetch")
POOL = config.INTERIM / "photo_pool"

ARCHIVES = {
    "oxford": {"url": "https://thor.robots.ox.ac.uk/pets/images.tar.gz", "file": "oxford-pets.tar.gz",
               "author": "Oxford-IIIT Pet Dataset (Parkhi et al., 2012)", "licence": "CC BY-SA 4.0",
               "page": "https://www.robots.ox.ac.uk/~vgg/data/pets/"},
    "stanford": {"url": "http://vision.stanford.edu/aditya86/ImageNetDogs/images.tar", "file": "stanford-dogs.tar",
                 "author": "Stanford Dogs Dataset (Khosla et al., 2011), from ImageNet",
                 "licence": "Non-commercial research and education", "page": "http://vision.stanford.edu/aditya86/ImageNetDogs/"},
}
# The two archives have only pedigree cats and dogs. Wikimedia Commons adds the rest: (species, label, categories).
COMMONS = (
    ("CAT", "Domestic BLACK", ["Black cats"]), ("CAT", "Domestic WHITE", ["White cats"]),
    ("CAT", "Domestic BLACK_WHITE", ["Black and white cats"]), ("CAT", "Domestic ORANGE", ["Red tabby cats"]),
    ("CAT", "Domestic TORTIE", ["Tortoiseshell cats"]), ("CAT", "Domestic BLUE", ["Blue cats"]),
    ("CAT", "Domestic TABBY", ["Tabby cats"]),
    ("RABBIT", "Rabbit", ["Pet rabbits", "Domesticated rabbits"]), ("BIRD", "Chicken", ["Hens"]),
    ("BIRD", "Duck", ["Domestic ducks", "Anas platyrhynchos domesticus"]), ("BIRD", "Cockatiel", ["Nymphicus hollandicus"]),
    ("BIRD", "Parakeet", ["Melopsittacus undulatus"]), ("BIRD", "Mixed Breed", ["Pet birds"]),
)
COMMONS_API = "https://commons.wikimedia.org/w/api.php"
NOT_A_PHOTO = re.compile(r"art|paint|drawing|draw|stamp|statue|sculpture|logo|icon|poster|skull|skeleton|dead|diagram|meat|"
                         r"dish|food|map|book|museum|coin|cartoon|illustration|anatomy|breeds? of", re.IGNORECASE)


def save(content: bytes, species: str, base: str, number: int) -> str | None:
    """Turns, shrinks and compresses one photo. Writing it again also removes its metadata (GPS position)."""
    try:
        image = ImageOps.exif_transpose(Image.open(io.BytesIO(content))).convert("RGB")
    except OSError:
        return None
    if min(image.size) < 200:
        return None
    image.thumbnail((config.PHOTO_SIZE, config.PHOTO_SIZE))
    name = f"{species.lower()}-{re.sub(r'[^a-z]+', '-', base.lower()).strip('-')}-{number:03}.jpg"
    image.save(POOL / name, "JPEG", quality=80, optimize=True)
    return name


def download_archive(http, source: dict):
    path = config.RAW / "photos" / source["file"]
    if not path.exists():
        path.parent.mkdir(parents=True, exist_ok=True)
        part = path.with_suffix(".part")
        with http.get(source["url"], stream=True, timeout=120) as response, part.open("wb") as file:
            response.raise_for_status()
            for block in response.iter_content(1 << 20):
                file.write(block)
        part.replace(path)          # the final name exists only when the download is complete
    return path


def breed_in_path(path: str) -> tuple[str, str] | None:
    """Oxford: images/Maine_Coon_12.jpg, a capital means cat. Stanford: Images/n02085620-Chihuahua/n02085620_10074.jpg."""
    if match := re.fullmatch(r"images/([A-Za-z_]+)_\d+\.jpg", path):
        text, species = match[1], "CAT" if match[1][0].isupper() else "DOG"
    elif match := re.fullmatch(r"Images/n\d+-([^/]+)/n\d+_\d+\.jpg", path):
        text, species = match[1], "DOG"
    else:
        return None
    return species, base_breed(species, re.sub(r"[_-]", " ", text).title())[0]


def from_archive(path, source: dict, counts: Counter):
    """Reads the archive file by file. Nothing is unpacked to disk except the resized photos."""
    with tarfile.open(path, "r|*") as archive:
        for member in archive:
            breed = breed_in_path(member.name) if member.isfile() else None
            if breed is None or counts[breed] >= config.PHOTOS_PER_BREED:
                continue
            if name := save(archive.extractfile(member).read(), *breed, counts[breed] + 1):
                counts[breed] += 1
                yield {"file": name, "species": breed[0], "base": breed[1], "author": source["author"],
                       "licence": source["licence"], "url": source["page"]}


def commons_files(http, category: str, depth: int = 1):
    """The JPEG photos of a category, then those of its subcategories."""
    params = {"action": "query", "format": "json", "maxlag": 5, "generator": "categorymembers", "gcmtype": "file",
              "gcmtitle": f"Category:{category}", "gcmlimit": 50, "prop": "imageinfo", "iiprop": "url|extmetadata|mime",
              "iiurlwidth": 960, "iiextmetadatafilter": "LicenseShortName|Artist"}
    while True:
        answer = http.get(COMMONS_API, params=params, timeout=60).json()
        time.sleep(1)
        for page in answer.get("query", {}).get("pages", {}).values():
            info = page.get("imageinfo", [{}])[0]
            meta = info.get("extmetadata", {})
            licence = meta.get("LicenseShortName", {}).get("value", "")
            if info.get("mime") == "image/jpeg" and re.match(r"CC|Public domain", licence) and not NOT_A_PHOTO.search(page["title"]):
                author = re.sub(r"<[^>]+>|\s+", " ", meta.get("Artist", {}).get("value", "")).strip()
                yield {"download": info["thumburl"], "url": info["descriptionurl"], "licence": licence,
                       "author": author[:120] or "Unknown"}
        if "continue" not in answer:
            break
        params.update(answer["continue"])
    if depth:
        answer = http.get(COMMONS_API, timeout=60, params={
            "action": "query", "format": "json", "list": "categorymembers", "cmtype": "subcat", "cmlimit": 50,
            "cmtitle": f"Category:{category}"}).json()
        time.sleep(1)
        for member in answer.get("query", {}).get("categorymembers", []):
            if not NOT_A_PHOTO.search(member["title"]):
                yield from commons_files(http, member["title"].removeprefix("Category:"), depth - 1)


def from_commons(http, counts: Counter):
    for species, label, categories in COMMONS:
        seen = set()
        for photo in (photo for category in categories for photo in commons_files(http, category)):
            if counts[species, label] >= config.PHOTOS_PER_BREED:
                break
            if photo["url"] in seen:
                continue
            seen.add(photo["url"])
            response = http.get(photo.pop("download"), timeout=60)
            time.sleep(0.5)
            if response.ok and (name := save(response.content, species, label, counts[species, label] + 1)):
                counts[species, label] += 1
                yield {"file": name, "species": species, "base": label, **photo}
        log.info("Wikimedia Commons, %s %s: %d photos", species, label, counts[species, label])


def main() -> None:
    POOL.mkdir(parents=True, exist_ok=True)
    http, counts = session(), Counter()

    def photos():
        for name, source in ARCHIVES.items():
            path = download_archive(http, source)
            before = counts.total()
            yield from from_archive(path, source, counts)
            log.info("%s: %d photos kept", name, counts.total() - before)
        yield from from_commons(http, counts)

    total = write_lines(config.INTERIM / "photo_pool.jsonl", photos())
    log.info("%d photos of %d breeds", total, len(counts))
