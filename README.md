# Clinic Booking System

A clinic appointment booking application built with **Spring Boot**. Patients register and book appointments, doctors confirm or cancel the ones assigned to them, and admins manage users, doctors, patients and specializations.

The app exposes both a **server-rendered web UI** (Thymeleaf, session login) and a **secured REST API** (JWT), with role-based access control and ownership checks on appointments.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8-blue)
![CI](https://github.com/MohamedElantary/clinic-booking-system/actions/workflows/ci.yml/badge.svg)

## Features

- **Authentication**: BCrypt password hashing, JWT login for the REST API, form login with sessions for the web pages.
- **Three roles** with different permissions (see the table below). Public registration always creates a `PATIENT`; a client can never pick its own role.
- **Appointment booking** with business rules: the time must be in the future, a doctor cannot be double-booked, and appointments follow a clear lifecycle (`PENDING` → `CONFIRMED` / `CANCELLED`).
- **Ownership checks**: a patient only sees and manages their own appointments, a doctor only sees theirs. The patient is taken from the logged-in user, never from the request.
- **Validation** (Bean Validation) with field-level error messages in the forms and in the REST responses.
- **Consistent error responses** from the API (`400`, `401`, `403`, `404`, `409`) and safe deletes that return `409` instead of failing when a record is still in use.
- **Test suite**: repositories, services, REST controllers and security rules.

## Roles and permissions

| | Admin | Doctor | Patient |
|---|---|---|---|
| Users, patients | Full management | - | - |
| Doctors, specializations | Full management | Read (API) | Read (API) |
| View appointments | All | Own only | Own only |
| Book an appointment | For any patient | - | For themselves |
| Edit appointment time (pending only) | Any | - | Own only |
| Confirm an appointment | Any | Own only | - |
| Cancel an appointment | Any | Own only | Own only |
| Delete an appointment | Yes | - | - |

## Tech stack

- Java 17
- Spring Boot 4.2 (Spring MVC, Spring Data JPA, Spring Security, Bean Validation)
- Hibernate and MySQL
- Thymeleaf for the web UI
- JWT using [jjwt](https://github.com/jwtk/jjwt) 0.12.6
- JUnit 5, Mockito, MockMvc and Spring Security Test

## Architecture

```text
Controller (MVC pages / REST)  ->  Service (business rules)  ->  Repository (JPA)  ->  MySQL
```

- DTOs are used where entities should not be exposed (patients, doctors, appointments, specializations, auth).
- Two security filter chains:
  - `/api/**`: stateless, JWT in the `Authorization: Bearer <token>` header, CSRF disabled.
  - Everything else (web pages): session login form with CSRF protection.
- Custom exceptions (`ResourceNotFound`, `DuplicateResource`, `InvalidRequest`, `AccessForbidden`) are translated to HTTP status codes by a global handler.

## Run with Docker (quickest way)

Requires Docker with Compose. From the `clinic` folder:

```bash
bash scripts/generate-env.sh        # creates .env with random passwords and JWT secret
docker compose up --build
```

On Windows PowerShell:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\generate-env.ps1
docker compose up --build
```

`.env` is git-ignored. `.env.example` documents the variables but has **empty values on purpose**: Docker Compose refuses to start until every secret is set, so the app never runs with default credentials. The scripts accept `APP_TIMEZONE` (default `UTC`), which the "appointment must be in the future" rule uses.

Open <http://localhost:8080/login>. The database and tables are created automatically on the first start from `database/schema.sql`. Inside Compose the app talks to MySQL on `db:3306`; from your machine MySQL is exposed on `127.0.0.1:3308` (for tools like MySQL Workbench).

To promote your first admin after registering:

```bash
docker compose exec db mysql -u root -p clinic_db \
  -e "UPDATE users SET role='ADMIN' WHERE email='your-email@example.com';"
```

The root password is the `MYSQL_ROOT_PASSWORD` value in `.env`. Stop with `docker compose down` (add `-v` to also delete the database volume, which is also needed after regenerating `.env`).

## Getting started

### Prerequisites

- JDK 17 or newer
- MySQL 8 or newer
- Nothing else to install: the Maven wrapper is included

### 1. Clone

```bash
git clone https://github.com/MohamedElantary/clinic-booking-system.git
cd clinic-booking-system/clinic
```

All the commands below are run from the `clinic` folder (the one containing `pom.xml`).

### 2. Create the database and tables

From the `clinic` folder, run the schema as a MySQL admin user (it creates `clinic_db` and the tables):

```bash
mysql -u root -p < database/schema.sql
```

Then create a dedicated user for the application (choose your own strong password):

```sql
CREATE USER 'clinic_app'@'localhost' IDENTIFIED BY '<choose-a-strong-password>';
GRANT SELECT, INSERT, UPDATE, DELETE ON clinic_db.* TO 'clinic_app'@'localhost';
```

The application connects as `clinic_app` (see `spring.datasource.username` in `src/main/resources/application.properties`). Change it there if you use another user. Hibernate does **not** create or modify tables (`ddl-auto=none`); `database/schema.sql` is the source of truth.

### 3. Set the secrets as environment variables

Secrets are never stored in the repository.

| Variable | Description |
|---|---|
| `DB_PASSWORD` | Password of the MySQL user above |
| `JWT_SECRET` | Random secret used to sign JWTs, **at least 32 characters** |

Generate a secret:

```bash
# Linux / macOS
openssl rand -base64 48
```

```powershell
# Windows PowerShell
$b = New-Object byte[] 48; [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

Set them in the same terminal you will run the app from:

```bash
# Linux / macOS
export DB_PASSWORD='...'
export JWT_SECRET='...'
```

```powershell
# Windows PowerShell
$env:DB_PASSWORD="..."
$env:JWT_SECRET="..."
```

### 4. Run

```bash
./mvnw spring-boot:run          # Linux / macOS
.\mvnw.cmd spring-boot:run      # Windows
```

Open <http://localhost:8080/login>.

### 5. Create the first admin

Public registration creates patients only, so the first admin is promoted manually:

1. Register an account at <http://localhost:8080/register>.
2. Promote it in MySQL:

```sql
USE clinic_db;
UPDATE users SET role = 'ADMIN' WHERE email = 'your-email@example.com';
```

3. Log in again. From the admin pages you can add specializations, create doctor accounts (add a user with the `DOCTOR` role, then link it from the Doctors page), and manage everything else.

## Web pages

| Page | Access |
|---|---|
| `/login`, `/register` | Public |
| `/appointments` | Any logged-in user (filtered by role) |
| `/appointments/add` | Patient, Admin |
| `/users`, `/patients`, `/doctors`, `/specializations` | Admin |

## REST API

Base path: `/api`. Everything except `/api/auth/**` requires `Authorization: Bearer <token>`.

### Authentication

| Method | Path | Description |
|---|---|---|
| POST | `/api/auth/register` | Create a patient account (role is always `PATIENT`) |
| POST | `/api/auth/login` | Returns a JWT |

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"patient@example.com","password":"secret123","fullName":"Ahmed Ali","phone":"01012345678","birthDate":"1998-05-20"}'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"patient@example.com","password":"secret123"}'
# => {"token":"eyJ..."}
```

### Appointments

| Method | Path | Access |
|---|---|---|
| GET | `/api/appointments` | Authenticated (own appointments; admin sees all) |
| GET | `/api/appointments/{id}` | Owner or admin |
| POST | `/api/appointments` | Patient (for themselves), Admin (any patient) |
| PUT | `/api/appointments/{id}` | Owner patient, Admin (time only, pending only) |
| PATCH | `/api/appointments/{id}/confirm` | Own doctor, Admin |
| PATCH | `/api/appointments/{id}/cancel` | Patient or doctor of the appointment, Admin |
| DELETE | `/api/appointments/{id}` | Admin |

```bash
# A patient books an appointment (the patient comes from the token)
curl -X POST http://localhost:8080/api/appointments \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"doctorId":1,"appointmentTime":"2030-01-01T10:00:00"}'
```

### Doctors, specializations, users, patients

| Resource | Read | Create / update / delete |
|---|---|---|
| `/api/doctors` | Any authenticated user | Admin |
| `/api/specializations` | Any authenticated user | Admin |
| `/api/users` | Admin | Admin |
| `/api/patients` | Admin | Admin |

### Error format

```json
{ "status": 404, "message": "Doctor Not Found" }
```

Validation errors include the failing fields:

```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "email": "صيغة الإيميل غير صحيحة"
  }
}
```

## Business rules

- An appointment time must be in the future.
- A doctor cannot have two non-cancelled appointments at the same time. Cancelling frees the slot.
- Status flow: `PENDING` → `CONFIRMED` → `CANCELLED`, or `PENDING` → `CANCELLED`. Only `PENDING` appointments can be confirmed or have their time changed.
- A user, doctor, patient or specialization that is still referenced cannot be deleted (`409`).
- A doctor account is linked to exactly one `DOCTOR` user, and a patient to exactly one `PATIENT` user.

## Running the tests

No database or environment variables are needed: repository tests run on an in-memory H2 database (configured in `src/test/resources/application.properties`), so `./mvnw test` works on a fresh clone.

```bash
./mvnw test          # Linux / macOS
.\mvnw.cmd test      # Windows
```

With a coverage report (written to `target/site/jacoco/index.html`):

```bash
./mvnw -Pcoverage clean verify
```

- Service and security tests use Mockito.
- Controller tests (REST and Thymeleaf pages) run with MockMvc and Spring Security Test.
- CI also applies `database/schema.sql` to a real MySQL 8.4 server to make sure the schema stays valid.
## Project structure

```text
clinic-booking-system/
├── README.md
├── .github/
│   └── workflows/
│       └── ci.yml
└── clinic/
    ├── database/
    │   └── schema.sql
    ├── Dockerfile
    ├── docker-compose.yml
    ├── .env.example
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/com/clinic/clinic/
        │   │   ├── ApiController/   REST controllers
        │   │   ├── controller/      MVC controllers (Thymeleaf pages)
        │   │   ├── Service/         business logic
        │   │   ├── Repository/      Spring Data JPA repositories
        │   │   ├── model/           JPA entities
        │   │   ├── dto/             request / response objects
        │   │   ├── exception/       custom exceptions and global handler
        │   │   ├── security/        JWT, filter, security configuration
        │   │   └── validation/      validation groups
        │   └── resources/
        │       ├── templates/       Thymeleaf pages
        │       └── application.properties
        └── test/                    repository, service, controller and security tests
```

## Roadmap

- [ ] Swagger / OpenAPI documentation
- [x] Docker and Docker Compose (app + MySQL)
- [x] GitHub Actions CI to run the tests on every push
- [ ] Search, filtering and pagination for appointments
- [ ] Doctor working hours and fixed appointment slots
- [ ] Email notifications and refresh tokens
- [ ] Screenshots

## License

Released under the [MIT License](LICENSE).