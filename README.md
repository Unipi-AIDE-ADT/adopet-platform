# Adopet

Adopet connects people who want to adopt a pet with the animal shelters that look after them. Adopters describe their home and routine, see a personal match % for every animal, get recommendations, save and compare animals, and apply online. Shelter staff manage their animals' records and medical history, review applications and follow their shelter's activity on a dashboard. A super admin manages shelters, users and roles.

The project is developed for the Large-Scale and Multi-Structured Databases course (University of Pisa). It combines three NoSQL databases, each used for what it does best:

| Database | Role |
|---|---|
| **MongoDB** | Main data store: users, shelters, animals and applications, geospatial search and analytics |
| **Redis** | Short-lived data: sign-in sessions, ready-made match lists, cached dashboard and analytics numbers, review locks |
| **Neo4j** | Recommendations: "Also liked", "For you" and overlooked animals |

## Repository layout

| Folder | Contents |
|---|---|
| [`apps/`](apps/) | The applications users interact with: the API and the two web apps |
| [`services/`](services/) | Supporting services, such as the event simulator |
| [`data-pipeline/`](data-pipeline/) | Collection, cleaning and enrichment of the dataset, and its import |
| [`db/`](db/) | Database schemas, indexes, constraints, queries and seed data |
| [`infra/`](infra/) | Local and production infrastructure: containers, replica set, deployment |
| [`docs/`](docs/) | Design document, diagrams, manuals and presentation |

## Tech stack

- **Backend:** Java, Spring Boot
- **Frontend:** Vue 3 and Vite; adopter app with Vuex, admin console built on Vue Vben Admin (Element Plus, Pinia)
- **Data pipeline and event simulator:** Python
- **Databases:** MongoDB, Redis, Neo4j
- **Object storage:** MinIO (animal photos)

See [CONTRIBUTING.md](CONTRIBUTING.md) for the branching and commit conventions.
