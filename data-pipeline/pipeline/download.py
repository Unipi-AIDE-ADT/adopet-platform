"""AL-26: downloads the Austin Animal Center records to data/raw/austin, unchanged."""
import csv
import hashlib
import io
import logging
from datetime import datetime, timezone

from pipeline import config
from pipeline.files import format_time, write_json
from pipeline.web import session

log = logging.getLogger("download")

# The shelter changed its software on 5 May 2025, so each record type has two datasets.
DATASETS = {
    "legacy_intakes": "wter-evkm",
    "legacy_outcomes": "9t4d-g238",
    "current_intakes": "pyqf-r2dc",
    "current_outcomes": "gsvs-ypi7",
}


def download(http, dataset: str, where: str | None) -> tuple[bytes, int]:
    """Reads the dataset page by page. Every page repeats the header, which is kept once."""
    content, rows = b"", 0
    while True:
        params = {"$limit": config.AUSTIN_PAGE, "$offset": rows, "$order": ":id"}
        if where:
            params["$where"] = where
        response = http.get(f"{config.AUSTIN_URL}/{dataset}.csv", params=params, timeout=180)
        response.raise_for_status()
        page = response.content
        count = sum(1 for _ in csv.reader(io.StringIO(page.decode("utf-8")))) - 1
        content += page if rows == 0 else page.split(b"\n", 1)[1]
        rows += count
        if count < config.AUSTIN_PAGE:
            return content, rows


def main(mode: str = "") -> None:
    if mode not in ("", "--sample"):
        raise SystemExit("Usage: run.py download [--sample]")
    sample = mode == "--sample"
    folder = config.RAW / "austin"
    folder.mkdir(parents=True, exist_ok=True)
    http = session()
    manifest = {"downloadedAt": format_time(datetime.now(timezone.utc)), "sample": sample, "files": {}}
    for name, dataset in DATASETS.items():
        # The last digit of the animal id picks the same 10% of the animals in every file.
        content, rows = download(http, dataset, "animal_id like '%7'" if sample else None)
        (folder / f"{name}.csv").write_bytes(content)
        manifest["files"][name] = {"dataset": dataset, "rows": rows, "bytes": len(content),
                                   "sha256": hashlib.sha256(content).hexdigest()}
        log.info("%s: %s rows, %.1f MB", name, f"{rows:,}", len(content) / 1e6)
    write_json(folder / "manifest.json", manifest)
