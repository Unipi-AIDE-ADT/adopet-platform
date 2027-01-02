"""Runs the data pipeline. From the repository root:

python data-pipeline/run.py <step>            one step, for example: clean
python data-pipeline/run.py all [--sample]    everything except the upload; downloads only what is missing
"""
import importlib
import logging
import sys
import time
from pathlib import Path

DATA = Path(__file__).resolve().parent / "data"
STEPS = ("download", "clean", "stays", "breeds_fetch", "breeds", "animals", "traits", "shelters", "assign", "descriptions",
         "photos_fetch", "photos", "adopters", "staff", "favorites", "applications", "export", "validate", "report")
# These steps are skipped when their result exists: the same raw files give the same dataset.
DOWNLOADS = {"download": DATA / "raw/austin/manifest.json", "photos_fetch": DATA / "interim/photo_pool.jsonl"}

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(name)s: %(message)s", datefmt="%H:%M:%S")
log = logging.getLogger("run")


def run(step: str, *args: str) -> None:
    importlib.import_module(f"pipeline.{step}").main(*args)


def run_all(*args: str) -> None:
    started = time.monotonic()
    for step in STEPS:
        if step in DOWNLOADS and DOWNLOADS[step].exists():
            log.info("%s: already done", step)
            continue
        run(step, *(args if step == "download" else ()))
    log.info("Finished in %.0f seconds", time.monotonic() - started)


if __name__ == "__main__":
    if len(sys.argv) < 2:
        sys.exit(__doc__)
    (run_all if sys.argv[1] == "all" else lambda *args: run(sys.argv[1], *args))(*sys.argv[2:])
