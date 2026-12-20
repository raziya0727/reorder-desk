# Reorder Desk

A small inventory tool for a shop storeroom. Add an item with a reorder threshold, update its physical stock count, and see when the quantity reaches or drops below that threshold.

Built with Java 21, Spring Boot, Spring Data JPA, PostgreSQL and plain HTML, CSS and JavaScript. This is an AI-assisted portfolio practice project.

## Run locally

1. Install Java 21, Maven and PostgreSQL.
2. Create an empty PostgreSQL database and a user that can create tables in it.
3. Export the variables in `.env.example` into your shell, with your actual database credentials. Keep your local secrets outside Git.
4. Run `mvn spring-boot:run` and open http://localhost:8080.
5. Create items using the page or submit each example in `sample-data.json` to `POST /api/items`.

The API exposes `GET /api/items`, `POST /api/items` and `PATCH /api/items/{id}` with a JSON body containing `quantity`. The API uses input validation and optimistic locking for overlapping count changes. Run `mvn verify` for packaging and integration tests. Tests use H2 to run independently of a database server. Use this unauthenticated interface locally or behind access control.
