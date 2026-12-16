# Recipe Manager API

A small Java 21 REST application for creating, updating, deleting, fetching, and filtering recipes.

## Design

- Spring Boot REST API with controller, service, and repository layers.
- PostgreSQL stores recipes; Liquibase manages database changes.
- Unit tests cover service logic; integration tests use PostgreSQL with Testcontainers.
- Search filters can be combined and support vegetarian status, servings, ingredients, and instruction text.


## Run with Docker Compose

Requirements: Docker with Compose.

In PowerShell, copy the example environment file the first time you run the app:

```powershell
Copy-Item .env.example .env
docker compose up --build
```

The API listens on http://localhost:8080. PostgreSQL stores data in a named Docker volume, so recipes remain after the app is stopped. Liquibase creates and updates the database schema automatically.

The example credentials are for local development. Set a suitable DB_PASSWORD for any shared or production deployment.

Stop the services with:

```powershell
docker compose down
```

##  Run locally with Maven

Requirements: Java 21, Maven 3.9+, and PostgreSQL 16.

Start PostgreSQL with a database named recipes and a user/password matching the values below. Then run:

```powershell
$env:SPRING_PROFILES_ACTIVE = "local"
$env:DB_URL = "jdbc:postgresql://localhost:5432/recipes"
$env:DB_USERNAME = "recipes"
$env:DB_PASSWORD = "recipes-local"
mvn spring-boot:run
```

## Run tests

The unit tests use Mockito. The integration tests use Testcontainers to start PostgreSQL, so Docker must be running.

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

Use comma-separated values for multiple ingredients. Results are paginated with zero-based page (default 0) and size (default 20, maximum 100).

Invalid requests return 400; unknown recipe IDs return 404; duplicate recipe names return 409; successful creation returns 201; successful deletion returns 204.

Recipe names are unique regardless of case and surrounding spaces.
