# Capy Eats Reviews

This Spring Boot REST service stores Capy Eats kitchen reviews in its own MySQL database. The [Capy Eats main app](https://github.com/denislav999/capy-eats) calls it through Spring Cloud OpenFeign and renders the customer and owner pages.

## Stack

- Java 17 and Maven
- Spring Boot, Spring Web, Spring Data JPA, and Jakarta Bean Validation
- MySQL and UUID primary keys

## Run locally

Create a database separate from the main app's database.

```sql
CREATE DATABASE IF NOT EXISTS `capy-eats-reviews` CHARACTER SET utf8mb4;
```

Set your MySQL credentials and start the service from its project folder.

```bash
export SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3306/capy-eats-reviews'
export SPRING_DATASOURCE_USERNAME='your_mysql_user'
export SPRING_DATASOURCE_PASSWORD='your_mysql_password'
mvn spring-boot:run
```

The service defaults to port `8081`. Set `REVIEWS_SERVICE_URL=http://localhost:8081` for the main app.

## API

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/kitchens/{kitchenId}/reviews` | List a kitchen's reviews |
| POST | `/kitchens/{kitchenId}/reviews` | Create a review with an author ID, rating, and optional comment |
| GET | `/users/{authorId}/reviews` | List an author's reviews |
| PUT | `/users/{authorId}/reviews/{reviewId}` | Change an author's rating and comment |
| DELETE | `/users/{authorId}/reviews/{reviewId}` | Delete a review as its author |
| DELETE | `/kitchens/{kitchenId}/reviews/{reviewId}` | Delete a review for the owner's kitchen |

The main app derives the author or kitchen ID from the authenticated account. The service scopes updates and deletes to that ID. It returns field errors for invalid reviews and a 404 for reviews outside the requested scope.

## Tests and coverage

Run `mvn test` from the reviews-service project. The unit tests use mocked repositories. The HTTP API and persistence tests use an in-memory H2 database and require no MySQL credentials. Maven also generates a JaCoCo coverage report.
