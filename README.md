## Smart Project Planner

Smart Project Planner is a web application for planning projects.
A project manager creates projects, breaks them into subprojects, tasks and subtasks,
assigns associates and gets an overview of whether the project will finish on time.
The system was built as the 2nd-semester exam project of the Datamatiker Education at
Erhvervsakademiet København.

Running application: https://smartprojectplanner-ek-b4h2dkgwedh9gxgy.denmarkeast-01.azurewebsites.net


## Features

- Sign up as a project manager and log in.
- Dashboard with an overview of you projects and their status
- Create, edit and delete projects
- Create, edit and delete subprojects, tasks and subtasks
- Assign associates to projects and tasks and set planned hours per day
- See whether a project is on track against its deadline


## Technologies

- `Java 21` - Programming language
- `Spring Boot 4.1.2` - Web framework and configuration
- `Thymeleaf` - Server-side HTML templates
- `JdbcTemplate` - Database access
- `MySQL 8.4` - Database (local and in Azure)
- `H2` - In-memory database for tests
- `Maven` - Build and running tests
- `GitHub Actions` - CI and CD
- `Qodana` - Static code analysis
- `Azure Web App and Azure Database for MySQL` - Hosting


## Getting started locally

Technical requirements:

- JDK 21
- MySQL 8.4 and MySQL Workbench
- Git
- IntelliJ IDEA (optional, but it is what we use as a group)

1. Get the code

    - git clone https://github.com/SmartProjectPlanner/smartprojectplanner.git
    - cd smartprojectplanner

   The default branch is `develop`.

2. Create the database

   Open `database/schema.sql` in MySQL Workbench and run the whole script.
   It creates the `smartprojectplanner` database with all tables.

3. Set the database credentials

   The application reads the MySQL username and password from environment variables,
   so no passwords are stored in the code:

   `DB_USERNAME` - Your MySQL user, e.g. `root`
   `DB_PASSWORD` - The user's password

   In IntelliJ, set them under Run > Edit Configurations > Environment variables, e.g.
   `DB_USERNAME=root`
   `DB_PASSWORD=your-password`

4. Start the application

   Run the app from IntelliJ - then open http://localhost:8080 and create a user.
   The `dev` profile is used by default and points to `localhost:3306`.


## Testing

**./mvnw -B clean verify**

This runs all tests with the `test` profile, which uses an in-memory H2 database.

## Environments

| Profile | Used for                    | Database                                                           |
|---------|-----------------------------|--------------------------------------------------------------------|
| `dev`   | Local development (default) | MySQL on localhost                                                 |
| `test`  | Automated tests             | In-memory H2                                                       |
| `prod`  | Azure                       | Azure Database for MySQL, configured through environment variables |


## Deployment

When a change is merges to `main`, GitHub Actions automatically builds a JAR file and deploys it
to the Azure Web App. See `.github/workflows` for the workflows. The database schema is not
updated automatically and must be changed manually in the Azure database whenever `database/schema.sql` changes.


## Contributing

See [CONTRIBUTING.md] for the workflow, branches and pull requests.