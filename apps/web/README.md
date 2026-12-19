# Web apps

The two Adopet frontends. They are separate apps because they serve different users and are deployed independently, but they share the same stack and both call the [Adopet API](../api/).

| App | Users |
|---|---|
| [`adopter/`](adopter/) | Guests and adopters |
| [`admin/`](admin/) | Shelter staff and the super admin |

## Tech stack

- Vue 3
- Vuex for state management
- Vite for development and builds
