import pandas as pd

from pipeline import clean


def column(*values):
    return pd.Series(list(values), dtype="str")


def test_local_time_becomes_utc_in_winter_and_summer():
    times = clean.to_utc(column("2024-01-10T12:00:00.000", "2024-07-10T12:00:00", "2013-12-02T00:00:00-05:00"))
    assert [str(time) for time in times] == ["2024-01-10 18:00:00+00:00", "2024-07-10 17:00:00+00:00", "2013-12-02 06:00:00+00:00"]


def test_only_the_city_of_an_address_is_kept():
    places = clean.clean_place(column("11243 Pinehurst Drive in Austin (TX)", "Austin (TX)", "Blvd And Ln In Austin in Austin (TX)",
                                      "909 Some Trail Apt R2079, AUSTIN, TX, 78758, United States", "Outside Jurisdiction"))
    assert places[:4].tolist() == ["Austin (TX)"] * 4
    assert pd.isna(places[4])


def test_names():
    names = clean.clean_name(column("*Sterling", "MAX", "A812345", "x", "O'malley"))
    assert names[[0, 1, 4]].tolist() == ["Sterling", "Max", "O'Malley"]
    assert names[[2, 3]].isna().all()


def test_rabbits_are_found_and_wild_animals_are_left_out():
    kinds = column("Dog", "Kitten", "Other", "Other", "Bird", "Bird", "Bird (wildlife)")
    breeds = column("Beagle", "Siamese", "Rabbit Sh Mix", "Bat", "Chicken Mix", "Hawk", "Dove")
    species = clean.species_of(kinds, breeds)
    assert species.fillna("-").tolist() == ["DOG", "CAT", "RABBIT", "-", "BIRD", "-", "-"]
