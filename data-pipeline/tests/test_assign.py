from pipeline import config
from pipeline.assign import move, place


def shelter(key, species, capacity, country="USA"):
    return {"_id": key, "speciesAccepted": species, "capacity": capacity, "address": {"country": country}}


SHELTERS = [shelter("S001", ["DOG", "CAT"], 10), shelter("S002", ["CAT"], 20)]


def test_species_and_capacity_are_respected():
    stays = [(f"2026-01-{day:02}", "", f"D{day}", "DOG") for day in range(1, 10)]
    stays += [(f"2026-02-{day:02}", "", f"C{day}", "CAT") for day in range(1, 15)]
    homes, highest = place(stays, SHELTERS)
    assert {homes[key] for key in homes if key.startswith("D")} == {"S001"}
    assert {homes[key] for key in homes if key.startswith("C")} == {"S002"}
    assert highest == {"S001": 9, "S002": 14}


def test_an_animal_returns_to_its_shelter_and_places_become_free():
    stays = [(f"2026-01-{day:02}", f"2026-01-{day + 1:02}", "D1", "DOG") for day in range(1, 20, 2)]
    homes, highest = place(stays, SHELTERS)
    assert homes == {"D1": "S001"} and highest["S001"] == 1


def test_the_share_of_italy():
    shelters = [shelter("S001", ["CAT"], 5000, "Italy"), shelter("S002", ["CAT", "BIRD"], 5000)]
    homes, _ = place([("2026-01-01", "", f"C{number}", "CAT") for number in range(2000)], shelters)
    share = list(homes.values()).count("S001") / 2000
    assert abs(share - config.ITALY_SHARE) < 0.05
    homes, _ = place([("2026-01-01", "", f"B{number}", "BIRD") for number in range(20)], shelters)
    assert set(homes.values()) == {"S002"}


def test_the_found_location_moves_with_the_animal():
    pisa = {"_id": "S001", "name": "Canile", "location": {}, "address": {"city": "Pisa", "province": "PI", "country": "Italy"}}
    animal = {"stays": [{"foundLocation": "Austin (TX)"}, {"foundLocation": None}]}
    assert [stay["foundLocation"] for stay in move(animal, pisa)["stays"]] == ["Pisa (PI)", None]
