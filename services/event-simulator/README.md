# Event simulator

After the historical dataset is loaded once, the event simulator keeps Adopet receiving new data, as a real platform would. Every 10 minutes it sends about 40 events:

- animal intakes and outcomes, replayed from the real shelter records
- new adoption applications from generated adopters
- new favourites (adopters saving animals)

Events go through the [Adopet API](../../apps/api/), not straight into the databases, so MongoDB, Redis and Neo4j are all updated exactly as they would be by real users. This is what the dataset description calls the velocity of the data.

## Tech stack

- Python
- requests for calling the Adopet API
- Faker for generated adopters' applications and favourites
- A scheduler that runs a batch every 10 minutes
