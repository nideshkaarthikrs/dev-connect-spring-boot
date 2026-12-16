# DevConnect - Lab 01

Spring Boot REST API for developer profiles and their projects, stored in PostgreSQL through Spring Data JPA.

**Group:** Group A

**Name:** Nidesh Kaarthik R S

**Roll No:** 25bcs10157

## Setup

Requirements: Java 17 or newer and PostgreSQL. Maven is included through the wrapper (`./mvnw`).

1. Create the database user and the database (run in `psql` as a PostgreSQL admin):

   ```sql
   CREATE USER devconnect_user WITH PASSWORD 'your_password';
   CREATE DATABASE devconnect OWNER devconnect_user;
   ```

2. Provide the password through the `DB_PASSWORD` environment variable and start the application:

   ```bash
   DB_PASSWORD=your_password ./mvnw spring-boot:run
   ```

The API runs on `http://localhost:8080`. Hibernate creates the tables on first start (`spring.jpa.hibernate.ddl-auto=update`). The database URL and username are in `src/main/resources/application.properties`.

## Endpoints

### Developers

| Method | Path | Description | Success | Errors |
|---|---|---|---|---|
| POST | `/api/v1/developers` | Create a developer | 201 | 400, 409 |
| GET | `/api/v1/developers` | List all developers | 200 | |
| GET | `/api/v1/developers/{id}` | Get a developer by ID | 200 | 404 |
| PUT | `/api/v1/developers/{id}` | Full update | 200 | 400, 404, 409 |
| PATCH | `/api/v1/developers/{id}` | Partial update | 200 | 400, 404, 409 |
| GET | `/api/v1/developers/search?skill=Java` | Search by skill name | 200 | 400 |

### Projects

| Method | Path | Description | Success | Errors |
|---|---|---|---|---|
| POST | `/api/v1/projects` | Create a project | 201 | 400, 404 (unknown owner) |
| GET | `/api/v1/projects` | List all projects | 200 | |
| GET | `/api/v1/projects/{id}` | Get a project by ID | 200 | 404 |
| PUT | `/api/v1/projects/{id}` | Full update | 200 | 400, 404 |
| PATCH | `/api/v1/projects/{id}` | Partial update | 200 | 400, 404 |
| GET | `/api/v1/projects/search?skill=Java` | Search by tech stack skill | 200 | 400 |
| GET | `/api/v1/projects/developer/{id}` | Projects the developer owns or is a member of | 200 | 404 |

- Skill searches match the whole skill name, ignoring case. A search with no match returns an empty list; a missing `skill` parameter returns 400.
- 409 means the email or phone number already belongs to another developer.

## Request fields

### Developer

| Field | Type | POST / PUT | PATCH | Rules |
|---|---|---|---|---|
| `name` | string | required | optional | 2-100 characters |
| `email` | string | required | optional | valid email, unique |
| `phoneNumber` | string | required | optional | E.164 format, e.g. `+919876543210`, unique |
| `bio` | string | required | optional | up to 255 characters |
| `yearsOfExperience` | number | required | optional | 0-60 |
| `linkedInUrl` | string | optional | optional | valid URL |
| `githubUrl` | string | optional | optional | valid URL |
| `skills` | list of strings | optional | optional | skill names; new ones are created |

### Project

| Field | Type | POST | PUT | PATCH | Rules |
|---|---|---|---|---|---|
| `projectTitle` | string | required | required | optional | up to 255 characters |
| `description` | string | required | required | optional | up to 255 characters |
| `ownerId` | number | required | not accepted | not accepted | ID of an existing developer |
| `githubUrl` | string | optional | optional | optional | valid URL |
| `techStack` | list of strings | optional | optional | optional | skill names; new ones are created |

IDs and timestamps are set by the server and are not part of any request.

### PUT and PATCH

- **PUT** replaces every editable field. Optional fields that are omitted or null are cleared.
- **PATCH** changes only the fields that are sent. An omitted field and an explicit `null` both leave the value unchanged. Sending `[]` for `skills` or `techStack` empties the list. Use PUT to clear a URL.

## Response fields

**Developer:** `id`, `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, `linkedInUrl`, `githubUrl`, `skills` (names), `activeProjectCount` (projects owned or joined), `createdAt`, `updatedAt`

**Project:** `id`, `projectTitle`, `description`, `ownerId`, `githubUrl`, `techStack` (names), `createdAt`, `updatedAt`

**404 and 409 errors:** `status`, `error`, `message`, `path`, `timestamp`

## Checks performed

The requests and their assertions are in `postman/DevConnect.postman_collection.json`. Import it into Postman, run folders 1 and 2 in order, restart the application, then run folder 3. The `baseUrl` variable defaults to `http://localhost:8080`. Each run adds new rows, so use a separate database if you want to keep yours clean.

Postman testing was done for both modules against an empty PostgreSQL database. It covers:

- create, retrieve and list for both modules
- PUT replacing all fields and clearing omitted optional ones
- PATCH leaving untouched fields unchanged, including when they are sent as `null`
- skill searches with matching and nonmatching skills, without duplicate results
- projects for a developer with a project, with none, and with an unknown ID
- 404 for unknown IDs and 409 for a duplicate email or phone number
- responses containing only the DTO fields
- data still present after an application restart

## Not included

- There are no delete endpoints and no endpoints for managing project members. Only the owner is added as a member, when the project is created.
- A project's owner cannot be changed after creation.
- Validation errors return 400 with Spring's default error body, without the individual field messages.
