// Adopet - Neo4j schema. Re-runnable (IF NOT EXISTS).
// Run: cypher-shell -u neo4j -p <password> -f db/neo4j/schema.cypher
CREATE CONSTRAINT animal_id_unique  IF NOT EXISTS FOR (a:Animal)  REQUIRE a.id   IS UNIQUE;
CREATE CONSTRAINT adopter_id_unique IF NOT EXISTS FOR (u:Adopter) REQUIRE u.id   IS UNIQUE;
CREATE CONSTRAINT trait_name_unique IF NOT EXISTS FOR (t:Trait)   REQUIRE t.name IS UNIQUE;
DROP CONSTRAINT breed_name_unique IF EXISTS;
CREATE CONSTRAINT breed_name_species_unique IF NOT EXISTS FOR (b:Breed) REQUIRE (b.name, b.species) IS UNIQUE;
CREATE INDEX animal_status_idx IF NOT EXISTS FOR (a:Animal) ON (a.status);
