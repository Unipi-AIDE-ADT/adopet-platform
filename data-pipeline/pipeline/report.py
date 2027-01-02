"""AL-45: size and formats of the dataset, as a Markdown file for the design document: data/out/dataset-report.md."""
import json
import logging
from pathlib import Path

from pipeline import config
from pipeline.files import manifest

log = logging.getLogger("report")
FORMATS = {".csv": "CSV", ".json": "JSON", ".jsonl": "JSON", ".geojson": "GeoJSON", ".jpg": "JPEG images",
           ".gz": "Image archives", ".tar": "Image archives"}


def megabytes(files: list[Path]) -> float:
    return sum(file.stat().st_size for file in files) / 1e6


def table(header: tuple, rows: list[tuple]) -> list[str]:
    lines = [f"| {' | '.join(header)} |", f"|{'---|' * len(header)}"]
    return lines + [f"| {' | '.join(str(cell) for cell in row)} |" for row in rows] + [""]


def count_lines(path: Path) -> int:
    with path.open("rb") as file:
        return sum(1 for _ in file)


def main() -> None:
    source, out = manifest(), config.OUT
    lines = ["# Dataset report", "", f"Shelter records downloaded on {source['downloadedAt'][:10]}"
             + (" (10% sample)." if source["sample"] else "."), "", "## Source records", ""]
    lines += table(("File", "Austin dataset", "Rows", "MB"),
                   [(name, file["dataset"], f"{file['rows']:,}", f"{file['bytes'] / 1e6:.1f}") for name, file in source["files"].items()])

    imports = sorted((out / "mongodb").glob("*.json")) + sorted((out / "neo4j").glob("*.csv"))
    lines += ["## Import files", ""]
    lines += table(("File", "Documents or rows", "MB"),
                   [(f"{file.parent.name}/{file.name}", f"{count_lines(file) - (file.suffix == '.csv'):,}", f"{megabytes([file]):.1f}")
                    for file in imports])
    lines += [f"Total without photos: **{megabytes(imports):.0f} MB**", ""]

    formats: dict[str, list[Path]] = {}
    for folder in (config.RAW, config.INTERIM, config.OUT):
        for file in folder.rglob("*"):
            if file.is_file() and file.suffix in FORMATS:
                formats.setdefault(FORMATS[file.suffix], []).append(file)
    lines += ["## Variety", ""]
    lines += table(("Format", "Files", "MB"), [(name, f"{len(files):,}", f"{megabytes(files):.1f}") for name, files in sorted(formats.items())])

    text = sum(len(json.loads(line)["description"]) for line in (out / "mongodb/animals.json").open(encoding="utf-8"))
    lines += [f"Free text: {text / 1e6:.1f} million characters of animal descriptions.", ""]
    (out / "dataset-report.md").write_text("\n".join(lines), encoding="utf-8", newline="\n")
    log.info("dataset-report.md written: %.0f MB to import", megabytes(imports))
