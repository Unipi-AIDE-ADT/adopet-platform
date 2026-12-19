# Apps

The applications that make up Adopet: one backend API and two web frontends.

| App | Description | Tech |
|---|---|---|
| [`api/`](api/) | REST API with the business logic and access to MongoDB, Redis, Neo4j and MinIO | Spring Boot |
| [`web/adopter/`](web/adopter/) | Public site for guests and adopters | Vue 3, Vuex, Vite |
| [`web/admin/`](web/admin/) | Console for shelter staff and the super admin | Vue Vben Admin (Vue 3, Element Plus, Pinia) |
