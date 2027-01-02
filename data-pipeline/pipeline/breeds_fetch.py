"""AL-30: saves the answers of TheDogAPI and TheCatAPI to data/raw/breeds, once."""
import logging
import time

from pipeline import config
from pipeline.files import write_json
from pipeline.web import session

log = logging.getLogger("breeds_fetch")
SOURCES = {"dog": ("https://api.thedogapi.com/v1/breeds", "THEDOGAPI_KEY"),
           "cat": ("https://api.thecatapi.com/v1/breeds", "THECATAPI_KEY")}


def fetch(http, url: str, key: str) -> list[dict]:
    breeds: dict = {}
    for page in range(50):
        response = http.get(url, params={"limit": 100, "page": page}, headers={"x-api-key": key}, timeout=60)
        if response.status_code in (401, 403):
            raise SystemExit(f"{url} refused the key: check it in .env")
        response.raise_for_status()
        new = {str(breed["id"]): breed for breed in response.json() if str(breed["id"]) not in breeds}
        if not new:                 # an empty page, or a server that ignores "page"
            break
        breeds.update(new)
        time.sleep(1)               # stay far below the rate limit
    return list(breeds.values())


def main(mode: str = "") -> None:
    http = session()
    for name, (url, key) in SOURCES.items():
        path = config.RAW / "breeds" / f"{name}.json"
        if path.exists() and mode != "--force":
            log.info("%s: already downloaded", name)
            continue
        breeds = fetch(http, url, config.env(key))
        write_json(path, breeds)
        log.info("%s: %d breeds", name, len(breeds))
