"""The same fixed values live in Python, Java and schema.js. This test fails when one of them changes alone."""
import re

import pytest

from pipeline import config, vocabulary

ENUMS = config.REPOSITORY / "apps/api/src/main/java/org/unipi/adopet/model/enums"


@pytest.mark.parametrize("enum, values", [
    ("Species", vocabulary.SPECIES), ("Size", vocabulary.SIZES), ("ExperienceLevel", vocabulary.EXPERIENCE),
    ("AnimalStatus", vocabulary.STATUSES), ("Trait", vocabulary.TRAITS),
])
def test_java_enum(enum, values):
    body = re.search(r"enum \w+ \{([^};]*)", (ENUMS / f"{enum}.java").read_text(encoding="utf-8"))[1]
    assert tuple(re.findall(r"\b[A-Z_]+\b", body)) == values


def test_database_validator():
    schema = (config.REPOSITORY / "db/mongodb/schema.js").read_text(encoding="utf-8")
    traits = re.search(r"const trait = \[([^\]]*)\]", schema)[1]
    assert tuple(re.findall(r'"([A-Z_]+)"', traits)) == vocabulary.TRAITS
