# Adopet: adopter app

The public web app of Adopet, for guests and adopters.

- **Guests** can browse adoptable dogs, cats, rabbits and birds, open animal profiles, and register or sign in.
- **Adopters** describe their home and routine in a short profile, then see a personal match % on every animal, "For you" and "Also liked" recommendations, and nearby animals. They can save and compare animals, apply for adoption, and follow each application until the shelter decides.

## Folder structure

```
apps/web/adopter/
├── index.html
├── package.json                    vue, vue-router, vuex, axios; vite, @vitejs/plugin-vue
├── vite.config.js                  dev server, /api proxy to localhost:8080, "@" alias for src/
├── .env.example                    VITE_API_BASE_URL
├── public/
└── src/
    ├── main.js                     creates the app, plugs in router and store
    ├── App.vue                     layout shell: header, page, footer
    │
    ├── router/
    │   ├── index.js                creates the router, attaches the guards
    │   ├── routes.js               the route table
    │   └── guards.js               guests → /auth; signed in without profile → /profile/setup
    │
    ├── store/                      Vuex
    │   ├── index.js
    │   └── modules/
    │       ├── auth.js             signed-in user
    │       ├── profile.js          home profile and preferences
    │       ├── animals.js          search results and filters
    │       ├── favorites.js        saved animals, compare selection
    │       ├── recommendations.js  For you, Also liked
    │       └── applications.js     my applications
    │
    ├── api/                        business API: one file per backend area, using shared/utils/http.js
    │   ├── index.js                exports every file below as one Api object
    │   ├── auth.js
    │   ├── profile.js
    │   ├── animals.js
    │   ├── favorites.js
    │   ├── matches.js
    │   ├── recommendations.js
    │   ├── applications.js
    │   ├── shelters.js
    │   └── breeds.js
    │
    ├── views/                      one folder per page, the page itself is index.vue
    │   ├── discover/               browse with filters, For you row
    │   │   ├── index.vue
    │   │   ├── filters.js              filters ↔ address ↔ API parameters
    │   │   └── components/
    │   │       ├── AnimalFilters.vue
    │   │       ├── FilterChips.vue
    │   │       └── ForYouRow.vue
    │   ├── animal-detail/          animal profile
    │   │   ├── index.vue
    │   │   └── components/
    │   │       ├── PhotoGallery.vue
    │   │       ├── MatchBreakdown.vue
    │   │       ├── AnimalInfoTabs.vue      health, requirements, shelter
    │   │       ├── ShelterInfo.vue
    │   │       └── AlsoLikedRow.vue
    │   ├── auth/                   sign in and register on one page
    │   │   ├── index.vue
    │   │   └── components/
    │   │       ├── SignInForm.vue
    │   │       └── RegisterForm.vue
    │   ├── profile-setup/          6-step home profile wizard
    │   │   ├── index.vue
    │   │   └── components/
    │   │       ├── ProfileHomeStep.vue
    │   │       ├── ProfileOutdoorStep.vue
    │   │       ├── ProfileHouseholdStep.vue
    │   │       ├── ProfilePetsStep.vue
    │   │       ├── ProfileExperienceStep.vue
    │   │       └── ProfilePreferencesStep.vue
    │   ├── profile/                edit home, household and preferences
    │   │   └── index.vue
    │   ├── favorites/              saved animals (shown to users as "Saved", URL /saved)
    │   │   ├── index.vue
    │   │   └── components/
    │   │       ├── SavedAnimal.vue
    │   │       └── CompareBar.vue
    │   ├── compare/                up to three saved animals side by side
    │   │   ├── index.vue
    │   │   └── components/
    │   │       └── CompareTable.vue
    │   ├── apply/                  4-step application wizard
    │   │   ├── index.vue
    │   │   └── components/
    │   │       ├── ApplicationHomeCheckStep.vue
    │   │       ├── ApplicationExperienceStep.vue
    │   │       ├── ApplicationMeetGreetStep.vue
    │   │       ├── ApplicationReviewStep.vue
    │   │       └── ApplicationAnimal.vue
    │   ├── applications/           application tracker, withdraw
    │   │   ├── index.vue
    │   │   └── components/
    │   │       ├── ApplicationCard.vue
    │   │       └── StatusTimeline.vue
    │   └── adoption-history/       past adoptions
    │       └── index.vue
    │
    ├── shared/                     used by several views
    │   ├── components/
    │   │   ├── animal/             Adopet components
    │   │   │   ├── AnimalCard.vue      discover, favorites, recommendation rows
    │   │   │   ├── AnimalGrid.vue
    │   │   │   ├── AnimalPhoto.vue
    │   │   │   ├── AnimalRow.vue       animal detail, recommendation rows
    │   │   │   ├── MatchBadge.vue      cards, animal detail, compare
    │   │   │   └── SaveButton.vue      cards, animal detail
    │   │   ├── form/               fields shared by the wizards and the profile page
    │   │   │   ├── SwitchField.vue
    │   │   │   ├── ChoicePills.vue
    │   │   │   ├── ChoiceCards.vue
    │   │   │   ├── HoursField.vue
    │   │   │   ├── HomeFields.vue
    │   │   │   ├── ExperienceField.vue
    │   │   │   └── PreferenceFields.vue
    │   │   ├── BaseButton.vue
    │   │   ├── StepWizard.vue      used by both wizards
    │   │   ├── Pagination.vue
    │   │   ├── LoadingSpinner.vue
    │   │   └── EmptyState.vue
    │   ├── composables/
    │   │   └── useSteps.js         current step of a wizard
    │   ├── layout/
    │   │   ├── AppHeader.vue
    │   │   ├── BreedSearch.vue
    │   │   ├── AppFooter.vue
    │   │   └── SplitPage.vue       sign-in page and profile wizard
    │   ├── views/
    │   │   └── NotFoundView.vue
    │   └── utils/
    │       ├── http.js             configured axios instance: base URL, cookies, timeout
    │       ├── interceptors.js     request/response handling: errors, 401 → /auth
    │       ├── constants.js        species, sizes, traits (same values as the API enums)
    │       ├── formatters.js       age, distance, dates
    │       ├── profile.js          home profile ↔ form
    │       └── location.js         the browser's position
    │
    └── assets/
        ├── styles/
        │   ├── tokens.css          colours, radius, shadow, fonts
        │   ├── base.css            reset and typography
        │   ├── layout.css          page width, grid, sections
        │   └── main.css            imports the three above
        └── images/
```

## API layer

Views and store actions call the API through one module per backend area:

```
view / store action  →  api/animals.js  →  shared/utils/http.js (+ interceptors.js)  →  Adopet API
```

- **`shared/utils/http.js`** creates one axios instance (base URL from `VITE_API_BASE_URL`, sign-in cookies, timeout).
- **`shared/utils/interceptors.js`** handles every request and response in one place: turns API errors into readable messages and sends signed-out users to `/auth`.
- **Each file in `api/`** (`animals.js`, `applications.js` …) lists the endpoints of one area as functions, e.g. `search: params => http.get('/animals', { params })`.
- **`index.js`** exports them together, so a view can write `Api.animals.search(params).then(...)`.

## Conventions

- Each page is `views/<name>/index.vue` and declares its own name, e.g. `defineOptions({ name: 'DiscoverView' })`.
- A component used by one page lives in that page's `components/` folder; once a second page needs it, it moves to `shared/components/`.
- Wizard steps are prefixed with their wizard (`Profile…Step`, `Application…Step`).
- "Favorites" is the name in code (view, store, API, backend); users see it as "Saved".
- `shared/utils/constants.js` mirrors the API's enums; update both together.
- Reusable logic shared by several components goes in a `composables/` folder, created when the first case appears.

## Tech stack

- Vue 3
- Vuex for state management (signed-in user, profile, saved animals)
- Vite for development and builds
- axios for API calls
