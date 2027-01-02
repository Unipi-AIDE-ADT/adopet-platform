"""AL-32: the fixed values of the database. They must equal the Java enums and db/mongodb/schema.js."""
SPECIES = ("DOG", "CAT", "RABBIT", "BIRD", "OTHER")
SIZES = ("SMALL", "MEDIUM", "LARGE")
EXPERIENCE = ("BEGINNER", "INTERMEDIATE", "EXPERT")
STATUSES = ("AVAILABLE", "RESERVED", "ADOPTED", "CLOSED")
TRAITS = ("CALM", "PLAYFUL", "ENERGETIC", "AFFECTIONATE", "INDEPENDENT", "SHY",
          "HOUSE_TRAINED", "APARTMENT_FRIENDLY", "GOOD_WITH_CHILDREN", "GOOD_WITH_PETS")

# Words in the breeds' temperament -> trait. The last four traits come from the animal, not from the breed.
TRAIT_WORDS = {
    "CALM": {"calm", "gentle", "quiet", "docile", "easygoing", "easy going", "relaxed", "placid", "steady", "patient",
             "even tempered", "mellow", "sedate"},
    "PLAYFUL": {"playful", "fun-loving", "clownish", "curious", "cheerful", "merry", "mischievous", "happy", "joyful"},
    "ENERGETIC": {"energetic", "active", "lively", "agile", "spirited", "athletic", "hardworking", "hard-working",
                  "adventurous", "bold", "high energy"},
    "AFFECTIONATE": {"affectionate", "loving", "friendly", "loyal", "sweet", "devoted", "social", "sociable",
                     "companionable", "good-natured", "sweet-tempered"},
    "INDEPENDENT": {"independent", "aloof", "stubborn", "dignified", "reserved", "willful", "proud", "self-assured",
                    "strong willed", "self-confidence"},
    "SHY": {"shy", "timid", "cautious", "sensitive", "suspicious", "wary"},
}
