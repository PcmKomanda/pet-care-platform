# Kursinis — Pet Care Services System

A course project for **Programavimo technologijos** (Programming Technologies) at **Vilnius Gediminas Technical University (VGTU)**.

The system connects pet owners with pet care providers — veterinary clinics, grooming salons, pet sitters ("auklės") and similar services. Owners can register their pets, search for and reserve care services, message providers and leave reviews, while providers manage their services, schedules and reservations.

## Components

| Component   | Path                                       | Tech stack                                                                             | Audience                                                                  |
| ----------- | ------------------------------------------ | -------------------------------------------------------------------------------------- | ------------------------------------------------------------------------- |
| Android app | `android/`                                 | Kotlin, Retrofit, Material (minSdk 30)                                                 | Pet owners & caretakers — talks to the REST API                           |
| REST API    | `api/`                                     | Java 17, Spring Boot, Gradle, Spring Data JPA, JWT (java-jwt), BCrypt (jBCrypt), MySQL | Backend for the Android app                                               |
| Desktop app | `desktop/`                                 | Java 21, JavaFX, Maven, Hibernate/JPA, MySQL                                           | Administrators & company managers — connects **directly to the database** |
| Database    | `api/compose.yaml`, `desktop/compose.yaml` | MySQL 8.4 (Docker Compose)                                                             | Shared relational database                                                |

## Main features

- **Four user roles**: pet owner, caretaker, company manager, administrator — each sees only the data relevant to their role; blocked users cannot log in or create reservations.
- **Authentication** with username/password; passwords stored only as BCrypt hashes; the API issues JWT tokens (24 h expiration).
- **Service search & filtering** by type, price range, city/distance, date & time, pet species, pet size, duration, provider rating and availability; results sortable by price, distance, rating and popularity.
- **Calendar of free time slots**: work days, work hours, breaks, vacation periods, unavailable times and max. number of animals cared for at once.
- **Reservations with statuses** (created → confirmed → started → completed / cancelled / rejected).
- **Messaging per reservation** between owner, assigned caretaker and company manager — with sent/read timestamps, edited flag and unread messages highlighted.
- **Service reports**: caretakers mark start/end time, add a description, pet photos, distance walked, feeding info and incidents.
- **Reviews** (1–5 + comment) after completed reservations — one review per participant per reservation; aggregate ratings computed from all active reviews.
- **Recursive public comments** on provider profiles with unlimited reply depth (parent-reference), editable by the owner, moderated by admins.
- **Full CRUD for administrators** over all system data.

## Getting started

Prerequisites: Docker, JDK 17+ (API), JDK 21 (desktop), Android Studio (Android app).

1. **Start the database** (MySQL 8.4 on `localhost:4000`, database `db`, user `${DB_USERNAME}` / password `${DB_PASSWORD}`):

   ```bash
   cd api
   docker compose up -d
   ```

2. **Run the REST API** (default port `8080`):

   ```bash
   cd api
   ./gradlew bootRun
   ```

3. **Run the desktop app**:

   ```bash
   cd desktop
   ./mvnw clean javafx:run
   ```

   The desktop app connects via JPA using a persistence unit defined in `desktop/src/main/resources/META-INF/persistence.xml`:
   - `docker` — `jdbc:mysql://localhost:4000/db` (${DB_USERNAME}/${DB_PASSWORD}), matches the Compose database;
   - `xampp` — `jdbc:mysql://localhost:3306/db` (credentials supplied through environment variables).

   The schema is managed by the desktop app (`hibernate.hbm2ddl.auto=update`); the API expects it to already exist (`ddl-auto=none`), so start the desktop app at least once before using the API.

4. **Run the Android app**: open `android/` in Android Studio and run it on an emulator or device (minSdk 30). It communicates with the REST API via Retrofit — make sure the API is running and reachable from the device.

## Documentation

See [`docs/`](docs) for design documentation (PlantUML sources):

- `system_context.puml`, `use_case_diagram.puml` — context and use cases
- `class_diagram.puml`, `er_diagram.puml`, `package_diagram.puml` — structure and data model
- `seq_booking.puml`, `seq_caretaker_assignment.puml`, `seq_service_report.puml` — sequence diagrams
- `task.md` — the original course assignment (in Lithuanian)

## Repository layout

```
kursinis/
├── android/    # Android app (Kotlin, Retrofit)
├── api/        # Spring Boot REST API (Java 17, Gradle)
├── desktop/    # JavaFX desktop app (Java 21, Maven, Hibernate/JPA)
├── docs/       # PlantUML diagrams + course assignment
└── README.md
```
