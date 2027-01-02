"""Reading and writing files, and everything that must come out the same in every run."""
import hashlib
import json
import random
from collections.abc import Iterable, Iterator
from datetime import datetime, timezone
from pathlib import Path

from pipeline import config


def read_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def write_json(path: Path, value) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")


def read_lines(path: Path) -> Iterator[dict]:
    """JSON Lines: one document per line, so a big file is never held in memory as a whole."""
    with path.open(encoding="utf-8") as file:
        for line in file:
            yield json.loads(line)


def write_lines(path: Path, documents: Iterable[dict]) -> int:
    path.parent.mkdir(parents=True, exist_ok=True)
    count = 0
    with path.open("w", encoding="utf-8", newline="\n") as file:
        for document in documents:
            file.write(json.dumps(document, ensure_ascii=False, separators=(",", ":")) + "\n")
            count += 1
    return count


def rng(*key) -> random.Random:
    """A random generator that depends only on the seed and the key, not on the order of the work."""
    return random.Random(":".join(map(str, (config.SEED, *key))))


def object_id(*key) -> str:
    """A MongoDB ObjectId that is the same in every run, so importing twice replaces, not duplicates."""
    return hashlib.sha256(":".join(map(str, key)).encode()).hexdigest()[:24]


def parse_time(text: str) -> datetime:
    return datetime.fromisoformat(text.replace("Z", "+00:00"))


def format_time(moment: datetime) -> str:
    return moment.astimezone(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")


def manifest() -> dict:
    return read_json(config.RAW / "austin" / "manifest.json")


def snapshot_time() -> datetime:
    """The moment the shelter records were downloaded. It is "now" for the whole dataset."""
    return parse_time(manifest()["downloadedAt"])


def scaled(number: int) -> int:
    """10% of the number when only the 10% sample was downloaded."""
    return max(1, number // 10) if manifest()["sample"] else number
