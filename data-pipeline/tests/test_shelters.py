from pipeline import config
from pipeline.files import read_json
from pipeline.shelters import italian_shelter


def test_italian_shelters_are_complete_and_inside_italy():
    rows = read_json(config.ITALIAN_SHELTERS)
    assert len({row["name"] for row in rows}) == len(rows)
    for row in rows:
        assert 41.5 < row["latitude"] < 44.5 and 9.5 < row["longitude"] < 13, row["name"]      # not swapped
        assert row["source"] and set(row["speciesAccepted"]) <= {"DOG", "CAT"}
        assert 60 <= italian_shelter(row)["capacity"] < 260


def test_cities_for_the_demonstration():
    cities = [row["city"] for row in read_json(config.ITALIAN_SHELTERS)]
    assert cities.count("Pisa") >= 2
    assert {"Livorno", "Lucca", "Firenze", "Roma"} <= set(cities)
