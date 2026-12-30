# Adopet: admin console

The web console for the people who run Adopet.

- **Shelter staff** see their shelter's dashboard (animals by status, pending and overdue applications, occupancy, overlooked animals), manage their animals' records, medical history, stays and photos, and review applications with fit checks before approving or rejecting them.
- **The super admin** manages shelters and their capacity, users and roles, and sees analytics across all shelters.

## Tech stack

Built on [Vue Vben Admin](https://github.com/vbenjs/vue-vben-admin) v5 (MIT), using its Element Plus app.

- Vue 3, TypeScript
- Element Plus components
- Pinia for state management
- Vite for development and builds, pnpm workspace

## Folder structure

```
apps/web/admin/
├── apps/
│   └── web-ele/                the Adopet console (the only app we work in)
│       ├── .env.example        settings to copy into .env: title, port 5777, API at /api
│       ├── vite.config.ts      /api proxy to the Spring Boot API (localhost:8080)
│       └── src/
│           ├── api/            calls to the Adopet API
│           ├── components/     parts used on several pages
│           ├── constants/
│           │   ├── roles.ts    STAFF, ADMIN: name and first page
│           │   └── labels.ts   how the console writes the API's codes
│           ├── locales/langs/  menu and page labels (en-US, zh-CN)
│           ├── router/
│           │   └── routes/
│           │       ├── core.ts         login, 404 (no permission check)
│           │       └── modules/        one file per page, with the roles allowed to open it
│           │           ├── dashboard.ts     shelter admin
│           │           ├── animals.ts       shelter admin (list + /animals/:id)
│           │           ├── applications.ts  shelter admin (list + /applications/:id review)
│           │           ├── my-shelter.ts    shelter admin
│           │           ├── analytics.ts     shelter admin and super admin
│           │           ├── shelters.ts      super admin
│           │           ├── users.ts         super admin ("Users & roles")
│           │           └── profile.ts       everyone, from the avatar menu
│           ├── store/          Pinia stores
│           ├── utils/          small helpers
│           ├── views/          pages, one folder per menu entry
│           │   ├── _core/              login, profile, error pages (from Vben)
│           │   ├── dashboard/index.vue
│           │   ├── animals/            index.vue, detail.vue
│           │   ├── applications/       index.vue, detail.vue
│           │   ├── my-shelter/index.vue
│           │   ├── analytics/index.vue
│           │   ├── shelters/index.vue
│           │   └── users/index.vue
│           └── preferences.ts  app name, language (English), copyright
├── packages/                   Vben's shared libraries (layouts, UI kit, request client, ...)
├── internal/                   Vben's build, lint and TypeScript configuration
├── scripts/                    Vben's helper scripts
└── package.json                workspace root: dev:ele, build:ele
```

Only `apps/web-ele` holds Adopet code; `packages/`, `internal/` and `scripts/` come from Vben and are not edited.

## Running locally

Vben pins pnpm 11, so run it through npx:

```
copy apps\web-ele\.env.example apps\web-ele\.env
npx pnpm@11.16.0 install
npx pnpm@11.16.0 dev:ele
```

The console opens at http://127.0.0.1:5777. Vben officially supports Node 22 or 24; Node 26 works but prints an "Unsupported engine" warning.
