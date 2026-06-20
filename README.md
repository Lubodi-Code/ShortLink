# ShortLink API

A Bitly-style URL shortener built with **Spring Boot 3.3.2** and **Java 21**, using an
in-memory **H2** database. No Docker, no external services — clone and run.

## Features

- Create short links from any `http(s)` URL.
- Short codes are generated with **Base62** (`0-9a-zA-Z`) from the DB auto-increment id,
  so they are short and collision-free.
- **Idempotent**: shortening the same URL twice returns the same code.
- Redirects (302) and counts hits per link.
- Bean-validation on input, structured JSON error responses.
- Swagger UI + H2 console out of the box.

## Requirements

- JDK 21+ (the project compiles to Java 21 bytecode).
- No need to install Maven — use the bundled wrapper (`./mvnw`).

## Run

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

The app starts on **http://localhost:8081**.

### Run the tests

```bash
./mvnw test
```

## Endpoints

### 1. Create a short link — `POST /api/links`

```bash
curl -i -X POST http://localhost:8081/api/links \
  -H "Content-Type: application/json" \
  -d '{"url":"https://www.example.com/some/very/long/path?with=query"}'
```

`201 Created`:

```json
{
  "code": "1",
  "shortUrl": "http://localhost:8081/1",
  "originalUrl": "https://www.example.com/some/very/long/path?with=query",
  "hits": 0,
  "createdAt": "2026-06-19T22:55:00.123Z"
}
```

An invalid URL returns `400 Bad Request`:

```json
{
  "timestamp": "2026-06-19T22:55:00.123Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/links",
  "fields": { "url": "url must start with http:// or https://" }
}
```

### 2. Redirect — `GET /{code}`

Issues a `302` redirect to the original URL and increments the hit counter.

```bash
curl -i http://localhost:8081/1
# HTTP/1.1 302
# Location: https://www.example.com/some/very/long/path?with=query
```

### 3. Link stats — `GET /api/links/{code}`

Returns the link's stats **without** counting a hit.

```bash
curl -s http://localhost:8081/api/links/1
```

```json
{
  "code": "1",
  "shortUrl": "http://localhost:8081/1",
  "originalUrl": "https://www.example.com/some/very/long/path?with=query",
  "hits": 1,
  "createdAt": "2026-06-19T22:55:00.123Z"
}
```

An unknown code returns `404 Not Found`:

```json
{
  "timestamp": "2026-06-19T22:55:00.123Z",
  "status": 404,
  "error": "Not Found",
  "message": "No link found for code: nope",
  "path": "/api/links/nope"
}
```

## Tooling links

- **Swagger UI**: http://localhost:8081/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8081/v3/api-docs
- **H2 console**: http://localhost:8081/h2-console
  - JDBC URL: `jdbc:h2:mem:shortlink`
  - User: `sa` &nbsp; Password: _(empty)_

## Project layout

```
com.lubodi.shortlink
├── ShortlinkApplication
├── config       OpenApiConfig
├── controller   LinkController, RedirectController
├── dto          CreateLinkRequest (record), LinkResponse (record)
├── exception    NotFoundException, GlobalExceptionHandler
├── model        Link (JPA entity)
├── repository   LinkRepository
├── service      LinkService
└── util         Base62
```
