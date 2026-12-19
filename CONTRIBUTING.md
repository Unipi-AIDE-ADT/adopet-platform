# Contributing to Adopet
Please follow these guidelines to keep our development workflow organized and consistent.

## 1. Branching Strategy

Do not commit directly to the `main` branch. Create a separate branch for each task or feature.

**Branch naming convention:**

```text
<type>/<short-description>
```

Examples:

```text
feat/adopter-registration
fix/application-approval
docs/system-architecture
test/adoption-workflow
chore/docker-setup
```

## 2. Commit Message Convention

Use the following format for commit messages:

```text
<type>(<scope>): <short description>
```

**Commit types:**

| Type | Purpose |
|---|---|
| `feat` | Introduce a new feature |
| `fix` | Fix a bug |
| `docs` | Add or update documentation |
| `refactor` | Improve code without changing functionality |
| `test` | Add or update tests |
| `chore` | Maintenance and configuration |
| `perf` | Improve performance |

**Scopes:**

Use the relevant project component as the scope:

`api`, `web`, `simulator`, `data`, `db`, `infra`, `e2e`, `load`, `docs`, `ci`.

**Examples:**

```text
feat(api): implement adopter registration
feat(web): add animal listing page
feat(simulator): generate adoption events
fix(api): prevent duplicate applications
docs(docs): update system architecture
test(e2e): add adopter registration flow
chore(infra): configure MongoDB replica set
refactor(api): simplify authentication service
perf(db): optimize animal search indexes
chore(ci): configure GitHub Actions workflow
```

## 3. Development Workflow

1. Pull the latest changes from `main`.
2. Create a branch for your assigned task.
3. Implement the changes.
4. Test your changes before committing.
5. Commit using the agreed commit message convention.
6. Push your branch to GitHub.
7. Open a Pull Request (PR) targeting `main`.
8. Request a review from at least one team member.
9. Address review comments and resolve any merge conflicts.
10. Merge the PR after approval.

## 4. General Guidelines

- Keep commits small and focused on one logical change.
- Write clear and meaningful commit messages.
- Avoid committing generated files, build outputs, credentials, or environment files.
- Never commit the actual `.env` file. Use `.env.example` for environment variable templates.
- Ensure your changes do not break existing functionality.
- Keep documentation updated when introducing significant changes.
- Do not merge your own PR without the required review and approval.

**Let's keep Adopet clean and consistent**