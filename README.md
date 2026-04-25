# Backend Assignment

This is a simple Spring Boot backend project I built as part of the backend engineering assignment.

The main idea was to create basic APIs for posts and comments, and then use Redis to handle some guardrail logic like limits and cooldowns.

## Tech Stack

* Java 17
* Spring Boot 3
* PostgreSQL
* Redis
* Maven

---

## What is implemented

* `POST /api/posts` → create a post
* `POST /api/posts/{postId}/comments` → add a comment
* `POST /api/posts/{postId}/like` → like a post

Along with this, Redis is used for:

* virality score updates
* limiting bot replies
* cooldown between bot and user
* notification batching
* scheduled processing of pending notifications

---

## Project structure

The project is organized in a simple way:

* `controller/` → API endpoints
* `service/` → business logic
* `repository/` → database access
* `entity/` → JPA entities
* `config/` → configuration (Redis, etc.)
* `dto/` → request/response objects
* `exception/` → basic error handling

---

## How I ran it

First I started PostgreSQL and Redis using Docker:

```bash
docker compose up -d
```

Then I ran the Spring Boot app:

```bash
mvn spring-boot:run
```

The application runs on:

```text
http://localhost:8080
```

---

## Database and Redis usage

PostgreSQL is used as the main database to store posts and comments.

Redis is used for faster operations like:

* tracking virality score
* counting bot replies
* storing cooldown keys with TTL
* temporarily storing notifications

This helps keep the application stateless and improves performance for these checks.

---

## Guardrail logic (important part)

For the guardrails, Redis is used before saving anything to the database.

* Bot reply count uses Redis `INCR`
* If the count goes above 100, the request is rejected
* Cooldown is handled using Redis keys with expiry (TTL)
* Notification batching uses Redis lists and sets

The idea is that Redis acts like a gatekeeper, and only valid requests reach the database.

---

## Sample request bodies

Create post:

```json
{
  "authorId": 1,
  "content": "This is my first post"
}
```

Add normal comment:

```json
{
  "authorId": 2,
  "content": "nice post",
  "depthLevel": 1,
  "isBot": false
}
```

Add bot comment:

```json
{
  "authorId": 1,
  "content": "bot reply here",
  "depthLevel": 1,
  "isBot": true,
  "botId": 1,
  "replyToUserId": 2
}
```

---

## Notes

I tried to keep the project simple and easy to understand.

I also included:

* `docker-compose.yml` for running Postgres and Redis
* a Postman collection for testing APIs

So everything can be tested locally without much setup.
