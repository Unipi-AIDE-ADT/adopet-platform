# Adopet: admin console

The web console for the people who run Adopet.

- **Shelter staff** see their shelter's dashboard (animals by status, pending and overdue applications, occupancy, overlooked animals), manage their animals' records, medical history, stays and photos, and review applications with fit checks before approving or rejecting them.
- **The super admin** manages shelters and their capacity, users and roles, and sees analytics across all shelters.

## Tech stack

- Vue 3
- Vuex for state management (signed-in staff member, shelter, review queue)
- Vite for development and builds
- Data comes from the [Adopet API](../../api/)
