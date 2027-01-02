"""Folders and numbers used by the steps. Change a number here, never inside a step."""
import os
from pathlib import Path

from dotenv import load_dotenv

ROOT = Path(__file__).resolve().parents[1]
REPOSITORY = ROOT.parent
load_dotenv(REPOSITORY / ".env")

RAW = ROOT / "data" / "raw"            # downloads, never changed
INTERIM = ROOT / "data" / "interim"    # results passed from one step to the next
OUT = ROOT / "data" / "out"            # import files
BREED_CATALOG = REPOSITORY / "apps/api/src/main/resources/data/breeds.json"

SEED = 2026                            # same seed + same raw files = same dataset
USER_AGENT = os.getenv("PIPELINE_USER_AGENT", "student-data-pipeline/1.0 (python-requests)")

AUSTIN_URL = "https://data.austintexas.gov/resource"
AUSTIN_PAGE = 50_000
AUSTIN_TIMEZONE = "America/Chicago"

MIN_BREED_ANIMALS = 20                 # rarer breeds become "Mixed Breed"

ITALIAN_SHELTERS = ROOT / "sources" / "italian_shelters.json"
ITALY_SHARE = 0.4                      # part of the animals and of the adopters placed in Italy
TEXAS_SHELTERS = 42                    # the ones nearest to Austin
AUSTIN = (30.2672, -97.7431)           # latitude, longitude
SHELTER_AREA = (29.4, -98.9, 33.3, -94.9)   # south, west, north, east: inside Texas

ADOPTERS = 20_000
ADMINS = 2
PLATFORM_START = "2023-01-01"          # animals that arrived from this day on and were adopted have an application
PHOTO_MONTHS = 12                      # adoptable animals + adoptions of the last 12 months get a photo
PHOTOS_PER_BREED = 60
PHOTO_SIZE = 800                       # longest side, in pixels


def env(name: str) -> str:
    """A required setting from .env."""
    value = os.getenv(name, "").strip()
    if not value:
        raise SystemExit(f"{name} is missing: add it to the .env file in the repository root")
    return value
