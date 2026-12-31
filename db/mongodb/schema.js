// Adopet - MongoDB schema (mongosh)
// Run(on where the database is ,exact script to run is different depending on environment is docker or local ,needs credentials or not): mongosh "mongodb://localhost:27017/?replicaSet=rs0" db/mongodb/schema.js
// Re-runnable: existing collections get their validator updated (collMod);
// createIndex does nothing when the same index already exists.

// MONGO_DATABASE chooses another database, such as adopet_test for the automated tests.
const adopet = db.getSiblingDB(process.env.MONGO_DATABASE || "adopet");

function ensureCollection(name, schema) {
  const options = { validator: { $jsonSchema: schema }, validationLevel: "strict", validationAction: "error" };
  if (adopet.getCollectionNames().includes(name)) {
    adopet.runCommand(Object.assign({ collMod: name }, options));
  } else {
    adopet.createCollection(name, options);
  }
}

const geoPoint = {
  bsonType: "object",
  required: ["type", "coordinates"],
  properties: {
    type: { enum: ["Point"] },
    coordinates: { bsonType: "array", minItems: 2, maxItems: 2, items: { bsonType: "number" } }
  }
};
const experience = ["BEGINNER", "INTERMEDIATE", "EXPERT"];
const trait = ["CALM", "PLAYFUL", "ENERGETIC", "AFFECTIONATE", "INDEPENDENT", "SHY",
               "HOUSE_TRAINED", "APARTMENT_FRIENDLY", "GOOD_WITH_CHILDREN", "GOOD_WITH_PETS"];
const applicationStatus = ["PENDING", "APPROVED", "REJECTED", "WITHDRAWN"];

// ---------------------------------------------------------------- animals
ensureCollection("animals", {
  bsonType: "object",
  required: ["_id", "species", "breed", "sex", "status", "shelter"],
  properties: {
    _id: { bsonType: "string" },
    name: { bsonType: ["string", "null"] },
    species: { enum: ["DOG", "CAT", "RABBIT", "BIRD", "OTHER"] },
    breed: { bsonType: "string" },
    color: { bsonType: ["string", "null"] },
    sex: { enum: ["MALE", "FEMALE", "UNKNOWN"] },
    birthDate: { bsonType: ["date", "null"] },
    size: { enum: ["SMALL", "MEDIUM", "LARGE", null] },
    status: { enum: ["AVAILABLE", "RESERVED", "ADOPTED", "CLOSED"] },
    shelter: {
      bsonType: "object",
      required: ["_id", "name", "location"],
      properties: {
        _id: { bsonType: "string" },
        name: { bsonType: "string" },
        city: { bsonType: ["string", "null"] },
        location: geoPoint
      }
    },
    traits: { bsonType: "array", uniqueItems: true, items: { enum: trait } },
    requirements: {
      bsonType: "object",
      properties: {
        minExperience: { enum: experience.concat([null]) },
        maxHoursAlone: { bsonType: ["number", "null"], minimum: 0, maximum: 24 },
        okWithChildren: { bsonType: "bool" },
        okWithOtherPets: { bsonType: "bool" },
        needsGarden: { bsonType: "bool" }
      }
    },
    attributes: { bsonType: "object" },
    medical: {
      bsonType: "object",
      properties: {
        vaccinated: { bsonType: "bool" },
        neutered: { bsonType: "bool" },
        records: {
          bsonType: "array",
          items: {
            bsonType: "object",
            required: ["type", "date"],
            properties: { type: { bsonType: "string" }, date: { bsonType: "date" }, note: { bsonType: ["string", "null"] } }
          }
        }
      }
    },
    stays: {
      bsonType: "array",
      items: {
        bsonType: "object",
        required: ["intakeDate"],
        properties: {
          intakeDate: { bsonType: "date" },
          intakeType: { bsonType: ["string", "null"] },
          intakeCondition: { bsonType: ["string", "null"] },
          foundLocation: { bsonType: ["string", "null"] },
          outcomeDate: { bsonType: ["date", "null"] },
          outcomeType: { bsonType: ["string", "null"] },
          outcomeSubtype: { bsonType: ["string", "null"] }
        }
      }
    },
    photos: { bsonType: "array", items: { bsonType: "string" } },
    description: { bsonType: ["string", "null"] },
    updatedAt: { bsonType: "date" },
    version: { bsonType: ["long", "int", "null"] }
  }
});

// ---------------------------------------------------------------- shelters
ensureCollection("shelters", {
  bsonType: "object",
  required: ["_id", "name", "address", "location"],
  properties: {
    _id: { bsonType: "string" },
    name: { bsonType: "string" },
    address: {
      bsonType: "object",
      required: ["city", "country"],
      properties: {
        street: { bsonType: ["string", "null"] },
        city: { bsonType: "string" },
        province: { bsonType: ["string", "null"] },
        zipCode: { bsonType: ["string", "null"] },
        country: { bsonType: "string" }
      }
    },
    location: geoPoint,
    contact: {
      bsonType: "object",
      properties: {
        email: { bsonType: ["string", "null"] },
        phone: { bsonType: ["string", "null"] },
        website: { bsonType: ["string", "null"] }
      }
    },
    speciesAccepted: { bsonType: "array", items: { bsonType: "string" } },
    capacity: { bsonType: "number", minimum: 0 }
  }
});

// ---------------------------------------------------------------- users
const shelterSummary = {
  bsonType: ["object", "null"],
  required: ["_id", "name"],
  properties: { _id: { bsonType: "string" }, name: { bsonType: "string" }, city: { bsonType: ["string", "null"] } }
};

ensureCollection("users", {
  bsonType: "object",
  required: ["_id", "email", "passwordHash", "name", "role", "createdAt"],
  properties: {
    _id: { bsonType: "objectId" },
    email: { bsonType: "string", pattern: "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$" },
    passwordHash: { bsonType: "string" },
    name: { bsonType: "string" },
    role: { enum: ["ADOPTER", "STAFF", "ADMIN"] },
    shelter: shelterSummary,
    createdAt: { bsonType: "date" },
    favorites: { bsonType: "array", maxItems: 100, uniqueItems: true, items: { bsonType: "string" } },
    adopterProfile: {
      bsonType: ["object", "null"],
      properties: {
        city: { bsonType: ["string", "null"] },
        housing: {
          bsonType: "object",
          properties: {
            type: { enum: ["APARTMENT", "HOUSE"] },
            areaSqm: { bsonType: "number", minimum: 0 },
            hasGarden: { bsonType: "bool" },
            isRented: { bsonType: "bool" }
          }
        },
        household: {
          bsonType: "object",
          properties: {
            hasChildren: { bsonType: "bool" },
            otherPets: { bsonType: "array", items: { bsonType: "string" } }
          }
        },
        experience: { enum: experience },
        hoursAwayDaily: { bsonType: "number", minimum: 0, maximum: 24 },
        preferences: {
          bsonType: "object",
          properties: {
            species: { bsonType: "array", items: { bsonType: "string" } },
            sizes: { bsonType: "array", items: { bsonType: "string" } },
            minAgeMonths: { bsonType: ["number", "null"], minimum: 0 },
            maxAgeMonths: { bsonType: ["number", "null"], minimum: 0 },
            traits: { bsonType: "array", items: { enum: trait } }
          }
        }
      }
    }
  }
});

// ---------------------------------------------------------------- applications
ensureCollection("applications", {
  bsonType: "object",
  required: ["status", "createdAt", "shelter", "adopter", "animal"],
  properties: {
    _id: { bsonType: "objectId" },
    status: { enum: applicationStatus },
    createdAt: { bsonType: "date" },
    decidedAt: { bsonType: ["date", "null"] },
    message: { bsonType: ["string", "null"] },
    staffNote: { bsonType: ["string", "null"] },
    shelter: shelterSummary,
    adopter: {
      bsonType: "object",
      required: ["_id", "name"],
      properties: {
        _id: { bsonType: "objectId" },
        name: { bsonType: "string" },
        profile: { bsonType: ["object", "null"] }
      }
    },
    animal: {
      bsonType: "object",
      required: ["_id", "species"],
      properties: {
        _id: { bsonType: "string" },
        name: { bsonType: ["string", "null"] },
        species: { bsonType: "string" },
        breed: { bsonType: "string" },
        photo: { bsonType: ["string", "null"] }
      }
    },
    history: {
      bsonType: "array",
      items: {
        bsonType: "object",
        required: ["status", "at"],
        properties: { status: { enum: applicationStatus }, at: { bsonType: "date" }, by: { bsonType: ["objectId", "null"] } }
      }
    }
  }
});

// ---------------------------------------------------------------- graph_outbox
ensureCollection("graph_outbox", {
  bsonType: "object",
  required: ["type", "payload", "status", "attempts", "createdAt"],
  properties: {
    _id: { bsonType: "objectId" },
    type: { enum: ["ADOPTER_UPSERTED", "ADOPTER_DELETED", "PREFERENCES_REPLACED", "FAVORITE_ADDED",
                   "FAVORITE_REMOVED", "ANIMAL_UPSERTED", "ANIMAL_STATUS_CHANGED", "ADOPTION"] },
    payload: { bsonType: "object" },
    status: { enum: ["PENDING", "DONE", "FAILED"] },
    attempts: { bsonType: "number", minimum: 0 },
    lastError: { bsonType: ["string", "null"] },
    createdAt: { bsonType: "date" },
    processedAt: { bsonType: ["date", "null"] }
  }
});

// ---------------------------------------------------------------- indexes
adopet.animals.createIndex({ status: 1, species: 1, size: 1, birthDate: 1 }, { name: "idx_search" });
adopet.animals.createIndex({ status: 1, species: 1, traits: 1 }, { name: "idx_traits" });
adopet.animals.createIndex({ status: 1, species: 1, breed: 1 }, { name: "idx_breed" });
adopet.animals.createIndex({ "shelter._id": 1, status: 1 }, { name: "idx_shelter_status" });
adopet.animals.createIndex({ "shelter._id": 1, "stays.outcomeDate": 1 }, { name: "idx_shelter_outcome" });
adopet.animals.createIndex({ "shelter.location": "2dsphere" }, { name: "idx_animal_geo" });

adopet.shelters.createIndex({ location: "2dsphere" }, { name: "idx_geo" });

adopet.users.createIndex({ email: 1 }, { name: "uq_email", unique: true });
adopet.users.createIndex({ role: 1 }, { name: "idx_role" });

adopet.applications.createIndex({ "adopter._id": 1, createdAt: -1 }, { name: "idx_adopter_created" });
adopet.applications.createIndex({ "shelter._id": 1, status: 1, createdAt: -1 }, { name: "idx_shelter_queue" });
adopet.applications.createIndex({ "animal._id": 1, status: 1 }, { name: "idx_animal_status" });
adopet.applications.createIndex(
  { "adopter._id": 1, "animal._id": 1 },
  { name: "uq_open_application", unique: true, partialFilterExpression: { status: "PENDING" } }
);

adopet.graph_outbox.createIndex({ status: 1, createdAt: 1 }, { name: "idx_outbox_pending" });
adopet.graph_outbox.createIndex({ processedAt: 1 }, { name: "ttl_outbox_done", expireAfterSeconds: 7 * 24 * 3600 });


print("Adopet schema ready: " + adopet.getCollectionNames().join(", "));
