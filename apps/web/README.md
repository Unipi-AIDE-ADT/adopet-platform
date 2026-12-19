# Web apps

The two Adopet frontends. They are separate apps because they serve different users and are deployed independently. Both are Vue 3 apps built with Vite and call the [Adopet API](../api/).

| App | Users | Stack |
|---|---|---|
| [`adopter/`](adopter/) | Guests and adopters | Vue 3, Vuex, axios, styles from the mock-up; npm |
| [`admin/`](admin/) | Shelter staff and the super admin | Vue Vben Admin (Element Plus), TypeScript, Pinia; pnpm |
