from datetime import datetime, timezone

from pipeline.files import rng
from pipeline.traits import age_in_months, medical_of, requirements_of, traits_of

NOW = datetime(2026, 12, 31, tzinfo=timezone.utc)


def animal(**changes):
    stay = {"intakeDate": "2026-12-01T10:00:00Z", "intakeType": "Stray", "intakeCondition": "Normal",
            "outcomeDate": None, "outcomeSubtype": None}
    return {"_id": "A1", "species": "DOG", "size": "LARGE", "birthDate": "2022-12-31", "stays": [{**stay, **changes}]}


def test_age():
    assert age_in_months(animal(), NOW.date()) == 48


def test_difficult_animals_need_an_expert_and_no_children():
    dog = animal(intakeCondition="Behavior")
    for number in range(50):
        random = rng(number)
        traits = traits_of(dog, ["Friendly", "Calm"], 48, random)
        need = requirements_of(dog, traits, 48, random)
        assert need["minExperience"] == "EXPERT" and not need["okWithChildren"] and not need["okWithOtherPets"]


def test_calm_and_energetic_exclude_each_other():
    for number in range(50):
        assert not {"CALM", "ENERGETIC"} <= set(traits_of(animal(), ["Calm", "Active"], 48, rng(number)))


def test_no_medical_record_after_the_animal_left():
    short = animal(outcomeDate="2026-12-01T10:30:00Z")
    assert medical_of(short, False, NOW, rng(1)) == {"vaccinated": False, "neutered": False, "records": []}
