## HOW TO CONTRIBUTE

We all work directly in the shared repository and use feature branches and pull requests,
not forks. No changes go directly into `develop` or `main`. This is maintained by rules on GitHub.

See README.md for how to run the system locally.


## BRANCHES

- `main` - Stable code. Every change here is deployed automatically to Azure.
- `develop` - Ongoing development and the repository's default branch.
- `feature/*` - One issue per branch, deleted after merge.

## Workflow

1. Pick an issue from the project board in GitHub and move it to **In Progress**.
2. Get the latest code and create a feature branch from develop:
   `git checkout develop`
   `git pull`
   `git checkout -b feature/shot-name-#us-nr`
3. Make your changes and commit often with short descriptive messages.
4. Write tests and run `./mvnw -B clean verify` or `./mvnw clean test`.
5. Push the branch and open a pull request into `develop`.
6. Fill in the pull request description, linking the issue ("Closes #12"),
   and ask someone else in the group for a review.
7. Wait for green CI (build, tests, Qodana) and an approval, then merge.
8. Delete the feature branch after merging.


## Pull requests

The template in `.github/pull_request_template.md` is filled in automatically.
All four sections must have some content, otherwise the PR description check fails:

- Problem: what is missing or wrong?
- Solution: what did you change? Link the issue, e.g. "Closes #12"
- How to test: steps so the reviewer can try the change
- Scope: what is included and what is not

The rules on develop and main require:

- A pull request, no direct pushes and no force pushes
- At least one approval from someone other than the person who pushed
- That the checks `build-and-test` and `qodana` are green

`build-and-test` builds the project and runs tests.
`Qodana` is static code analysis from JetBrains.
The report is available in Qodana Cloud for those who have been invited.


## Review

As a reviewer you check that the change solves the described problem,
follows the code standards below, has tests, and that you understand the code.
Approve only when you are satisfied.

## Release to production

When `develop` is ready for production, open a pull request from `develop` into `main`.
Once it is merged, GitHub Actions builds and deploys to Azure automatically.
If `main` gets a merge commit that `develop` does not have, open a pull request from
`main` to `develop` afterwards so the two branches are identical.


## Code standards

- Follow the layering: controllers call service, and services call repositories. SQL lives ONLY in repositories.
- Use JbdcTemplates with parameters (`?`), never strings concatenated with user input.
- When a repository method runs a whole object, use `BeanPropertryRowMapper`.
  When it returns a single value, e.g. an email, use `ResultSet`.
- Use meaningful names, follow Java conventions, and write Javadoc on classes and methods.
- All text in the HTML templates is written in English.
- No passwords, keys or other secrets in the code. They live in environment variables or GitHub secrets.


## Tests

- Repository tests run against H2 with the `test` profile (`@ActiveProfiles("test")`).
  The tables are created by `src/test/resources/h2init.sql`.
- Controller tests use `@WebMvcTest` and Mockito.
- Service tests use Mockito.
- If you change the database, update both `database/schema.sql` and `src/test/rescources/h2init.sql`,
  and update the Azure database manually.
- All tests must pass before you open a pull request.

## Definition of done

- Code compiles without errors or warnings.
- Manually tested against all acceptance criteria by someone who didn't write it.
- Peer reviewed - at least one other member has read the code.
- JavaDoc written on all classes and public methods.
- Java naming conventions followed.
- Committed to master with a meaningful commit message.
- Class diagram updated if new classes were added.
- No dead code or commented-out blocks remaining.