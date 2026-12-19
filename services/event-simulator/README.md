# Event simulator

The event simulator keeps new data flowing into Adopet after the initial dataset is loaded. Every 10 minutes it sends about 40 events:

- animal intakes and outcomes, replayed from the real shelter records
- new adoption applications from generated adopters
- new favourites (adopters saving animals)

Events are sent through the [Adopet API](../../apps/api/), so MongoDB, Redis and Neo4j are updated the same way as for real users.

## Tech stack

- Python
- requests for calling the Adopet API
- Faker for generated adopters' applications and favourites
- A scheduler that runs a batch every 10 minutes
