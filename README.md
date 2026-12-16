Clinic Management System
A clinic management system built with Spring Boot, MySQL and Thymeleaf. Admins manage users, medical specializations, doctors and patients, and book appointments between doctors and patients; the same data is also served through a JSON API secured with JWT. It is a personal project I am building to practise Spring Boot, and it is still in progress.

Features
Accounts and roles

Sign up and sign in with email and password; passwords are hashed with BCrypt.
Three roles: ADMIN, DOCTOR, PATIENT.
The web pages use form login with a session. The /api endpoints are stateless and expect a JWT bearer token.
Server-side validation on the forms: email format, password length, Egyptian mobile number, birth date in the past. Messages are in Arabic.
Admin area (Thymeleaf pages, ADMIN role)

Users: list, add, edit, delete. Role assignment, duplicate email rejected.
Specializations: list, add, edit, delete. A specialization assigned to a doctor cannot be deleted.
Doctors: list, add, edit, delete. Each doctor is linked to one user account with the DOCTOR role and to one specialization, and a user cannot be linked to two doctors.
Patients: list, add, edit, delete. Each patient is linked to one user account with the PATIENT role.
Appointments: list, book, edit the time, confirm, cancel, delete.
Appointment rules

A new booking starts as PENDING. Only pending appointments can have their time changed or be confirmed.
The appointment time must be in the future.
The same doctor cannot be booked twice at the same date and time; cancelled appointments do not block the slot.
Visibility follows the role: an admin sees every appointment, a doctor sees their own, a patient sees their own. Opening someone else's appointment is rejected with 403.
REST API

POST /api/auth/register and POST /api/auth/login, which returns a JWT.
GET, POST, PUT and DELETE on /api/users, /api/patients, /api/doctors, /api/specializations and /api/appointments.
PATCH /api/appointments/{id}/confirm and PATCH /api/appointments/{id}/cancel.
JSON errors with matching status codes: 404 not found, 409 duplicate, 400 invalid request, 403 forbidden, 401 bad credentials. Validation failures return a field-to-message map.
Tech stack
Java 17, Spring Boot 4.2.0
Spring MVC with Thymeleaf templates (Arabic, RTL) and Bean Validation
Spring Data JPA and Hibernate
Spring Security: form login with sessions for the pages, JWT (jjwt 0.12.6) for the API
MySQL 8 as the main database, H2 in memory as an option
Maven wrapper included; JUnit 5 and Mockito for tests
How to run it locally
The Spring Boot application lives in the clinic/ folder. The repository root only holds this README, so run the commands below from inside clinic/.

1.
Requirements: JDK 17 or newer. MySQL 8 if you want a database that survives a restart; H2 also works and needs nothing installed. Maven is not required, the wrapper is in the repo.
2.
Create the database (MySQL):
   CREATE DATABASE clinic_db;
   

3.
Create the file clinic/src/main/resources/application.properties. It is listed in .gitignore and is not in the repository, and the app will not start without it because the JWT settings are required:
```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/clinic_db
   spring.datasource.username=root
   spring.datasource.password=your_password
   spring.jpa.hibernate.ddl-auto=update

jwt.secret=replace-with-a-random-string-of-at-least-32-characters
   jwt.expiration-ms=86400000
   ```

To run on H2 instead, replace the four datasource and JPA lines with:

   spring.datasource.url=jdbc:h2:mem:clinic
   

Hibernate creates the tables on startup, and the data is gone when the app stops.

4.
Start the application:
   cd clinic
   ./mvnw spring-boot:run
   

On Windows use mvnw.cmd spring-boot:run. The app is served at http://localhost:8080.

5.
Create the first admin. The register page only creates a PATIENT account, so register at http://localhost:8080/register and then change the role in the database:
   UPDATE users SET role = 'ADMIN' WHERE email = 'you@example.com';
   

Sign in at http://localhost:8080/login. The admin pages are /users, /specializations, /doctors, /patients and /appointments.

6.
Run the tests:
   ./mvnw test
   

The repository tests use the configured datasource, so the properties file has to exist first.

A quick check of the API:

curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"you@example.com","password":"your_password"}'

curl http://localhost:8080/api/appointments \
  -H "Authorization: Bearer <token>"
Project structure
.
├── README.md
└── clinic/                            Spring Boot application
    ├── mvnw, mvnw.cmd                 Maven wrapper
    ├── pom.xml
    └── src
        ├── main
        │   ├── java/com/clinic/clinic
        │   │   ├── ClinicApplication.java
        │   │   ├── model/             User, Doctor, Patient, Specialization, Appointment, AppointmentStatus
        │   │   ├── Repository/        Spring Data JPA repositories
        │   │   ├── Service/           business logic for users, doctors, patients, specializations, appointments
        │   │   ├── controller/        MVC controllers for the Thymeleaf pages
        │   │   ├── ApiController/     REST controllers under /api
        │   │   ├── dto/               request and response objects
        │   │   ├── security/          security config, JWT filter and service, user details service
        │   │   ├── exception/         custom exceptions and the API and MVC handlers
        │   │   └── validation/        validation groups
        │   └── resources
        │       └── templates/         Thymeleaf pages for users, patients, doctors, specializations,
        │                              appointments, login and register
        └── test/java/com/clinic/clinic
            ├── Service/               unit tests with Mockito
            ├── ApiController/         slice tests for the REST controllers
            └── Repository/            JPA tests for the repositories
Status
Working today: user accounts with roles and BCrypt passwords, the admin area for users, specializations, doctors and patients, the appointment flow (book, change the time, confirm, cancel, delete) with the rules listed above, the REST API with JWT login, and the JSON error handling.

In progress and next:

The appointment service now takes the logged-in user for its role checks. The appointment controllers and their tests still call the older methods, so a build from main fails in that layer until those calls are updated. That is the next commit.
Registration creates the login account only. The linked patient record still has to be added by an admin, so a patient who registers cannot book yet.
There is no doctor schedule or slot model. A doctor can be booked at any future date and time, and only the exact same timestamp counts as a clash.
The repository tests use a placeholder @DataJpaTest annotation that sits in the same package. It needs to be replaced with Spring's annotation so those tests start a context.
No pagination or search on the list pages.
