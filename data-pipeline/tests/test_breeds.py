import pytest

from pipeline.breeds import base_breed, breed_name, from_api


@pytest.mark.parametrize("species, text, expected", [
    ("DOG", "Labrador Retriever Mix", "Labrador Retriever Mix"),
    ("DOG", "Border Terrier/Border Collie", "Border Terrier Mix"),
    ("DOG", "American Pit Bull Terrier", "Pit Bull"),
    ("DOG", "Pit Bull Mix", "Pit Bull Mix"),
    ("DOG", "Black/Tan Hound Mix", "Black and Tan Coonhound Mix"),
    ("DOG", "Chihuahua - Smooth", "Chihuahua Shorthair"),
    ("DOG", None, "Mixed Breed"),
    ("CAT", "Domestic Shorthair Mix", "Domestic Shorthair"),
    ("CAT", "RUSSIAN BLUE", "Russian Blue"),
    ("RABBIT", "Rabbit Sh Mix", "Rabbit"),
])
def test_one_name_per_breed(species, text, expected):
    assert breed_name(species, *base_breed(species, text)) == expected


def test_api_breed():
    breed = from_api({"weight": {"metric": "25 - 36"}, "temperament": "Kind, Gentle", "life_span": "10 - 13 years"})
    assert breed == {"temperament": ["Kind", "Gentle"], "weightKg": 30.5, "lifeSpan": "10 - 13 years"}
    assert from_api({"weight": {"metric": "NaN"}, "temperament": None}) is None
