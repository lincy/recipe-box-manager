# Recipe Manager API

A small Java 21 REST application for creating, updating, deleting, fetching, and filtering recipes.

## Design

- Spring Boot REST API with controller, service, and repository layers.
- PostgreSQL stores recipes; Liquibase manages database changes.
- Unit tests cover service logic; integration tests use PostgreSQL with Testcontainers.
- Search filters can be combined and support vegetarian status, servings, ingredients, and instruction text.


## Run the application

Requirements: Docker with Compose. From this directory:

```bash
docker compose up --build
```

The API listens on `http://localhost:8080`. PostgreSQL stores data in a named Docker volume, so recipes remain after the app is restarted. Liquibase creates and versions the database schema automatically. Compose uses development defaults for local use; set `DB_PASSWORD` to a managed secret for any shared or production deployment.

Stop the services with `docker compose down`. The named database volume is retained.

For running from an IDE or Maven, use Java 21 and Maven 3.9+, start PostgreSQL 16, and set the local profile and database credentials. With PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE = "local"
$env:DB_USERNAME = "recipes"
$env:DB_PASSWORD = "recipes-local"
mvn spring-boot:run
```

## Run tests

The unit test uses Mockito. Integration tests start PostgreSQL 16 with Testcontainers, so Docker must be running:

```bash
mvn clean verify
```

## REST API and documentation

OpenAPI/Swagger UI: <http://localhost:8080/swagger-ui.html>  
OpenAPI JSON: <http://localhost:8080/v3/api-docs>  
Health: <http://localhost:8080/actuator/health>

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/api/v1/recipes` | Create a recipe |
| `GET` | `/api/v1/recipes/{id}` | Fetch one recipe |
| `PUT` | `/api/v1/recipes/{id}` | Replace a recipe |
| `DELETE` | `/api/v1/recipes/{id}` | Delete a recipe |
| `GET` | `/api/v1/recipes` | Search recipes |

Example create request:

```json
{
  "name": "Potato gratin",
  "vegetarian": true,
  "servings": 4,
  "ingredients": ["potatoes", "cream", "cheese"],
  "instructions": "Slice the potatoes and bake in the oven until golden."
}
```

Search filters combine with AND. Ingredient names and instruction search ignore case. Include matching accepts any listed ingredient; exclusion removes a recipe containing any listed ingredient. Servings is an exact match.

```text
GET /api/v1/recipes?vegetarian=true
GET /api/v1/recipes?servings=4&includeIngredients=potatoes
GET /api/v1/recipes?excludeIngredients=salmon&instructionSearch=oven
```

Use comma-separated values for multiple ingredients. Results are paginated with zero-based `page` (default `0`) and `size` (default `20`, maximum `100`). Invalid requests return `400`; unknown IDs return `404`; creation returns `201`; deletion returns `204`.

Recipe names are unique, ignoring case and surrounding spaces. A duplicate create or update returns `409 Conflict`.

## Design and operational notes

See [ARCHITECTURE.md](ARCHITECTURE.md) for the architecture and database decisions. [INTERVIEW_NOTES.md](INTERVIEW_NOTES.md) has concise discussion points on the assignment and related security/EUDIW topics. Authentication and caching are intentionally outside this small recipe API's scope.

## Repository

The folder is ready to commit to the private repository you provide. No public repository is created by this project.
