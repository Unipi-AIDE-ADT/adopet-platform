from pipeline.photos import candidates, cat_colour
from pipeline.photos_fetch import breed_in_path


def test_breed_from_the_archive_path():
    assert breed_in_path("images/Maine_Coon_12.jpg") == ("CAT", "Maine Coon")
    assert breed_in_path("images/american_pit_bull_terrier_3.jpg") == ("DOG", "Pit Bull")
    assert breed_in_path("Images/n02106662-German_shepherd/n02106662_10074.jpg") == ("DOG", "German Shepherd")
    assert breed_in_path("images/../../evil_1.jpg") is None


def test_colours():
    assert [cat_colour(text) for text in ("Black/White", "Orange Tabby", "Calico", "Blue", "Brown Tabby/White", None)] \
        == ["BLACK_WHITE", "ORANGE", "TORTIE", "BLUE", "TABBY", "TABBY"]


def test_same_size_when_the_breed_has_no_photo():
    pool = {("DOG", "Pug"): ["pug"], ("DOG", "Great Pyrenees"): ["pyrenees"]}
    sizes = {("DOG", "Pug"): "SMALL", ("DOG", "Great Pyrenees"): "LARGE"}
    animal = {"species": "DOG", "size": "LARGE", "color": "White"}
    assert candidates(animal, "Akbash", pool, sizes) == ("size", ["pyrenees"])
    assert candidates(animal, "Pug", pool, sizes) == ("breed", ["pug"])
