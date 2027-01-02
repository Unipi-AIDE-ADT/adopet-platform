"""Runs one step of the data pipeline. From the repository root: python data-pipeline/run.py <step>"""
import importlib
import logging
import sys

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(name)s: %(message)s", datefmt="%H:%M:%S")


def run(step: str, *args: str) -> None:
    importlib.import_module(f"pipeline.{step}").main(*args)


if __name__ == "__main__":
    if len(sys.argv) < 2:
        sys.exit(__doc__)
    run(*sys.argv[1:])
