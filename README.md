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

For local development, create `api/.env` and `desktop/.env` with the values below, or set them in your shell or IDE:

- `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` — the JDBC connection used by the API and desktop app.
- `DB_ROOT_PASSWORD` — the MySQL root password used by Docker Compose.
- `JWT_SECRET` — a long, random secret used by the API to sign JWTs.

`bootRun` loads `api/.env`, and the desktop app loads `desktop/.env` (or `.env` in its working directory). Docker Compose reads the same files automatically. Nonblank environment variables take precedence over `.env` values. The files are ignored by Git; never commit real credentials.

1. **Start the database** (MySQL 8.4 on `localhost:4000`, database `db`):

   ```bash
   cd api
   docker compose up -d
   ```

   Compose reads `DB_USERNAME`, `DB_PASSWORD`, and `DB_ROOT_PASSWORD` from the environment or `api/.env`. If MySQL was already initialized with different credentials, update its existing users to match; changing `.env` alone does not alter an existing volume.

2. **Run the REST API** (default port `8080`):

   ```bash
   cd api
   ./gradlew bootRun
   ```

   The API requires `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET`.

3. **Run the desktop app**:

   ```bash
   cd desktop
   ./mvnw clean javafx:run
   ```

   The desktop app requires `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. The optional `DB_UNIT` variable selects `docker` (the default) or `xampp`; use `localhost:4000` for Docker or `localhost:3306` for XAMPP in `DB_URL`.

   The schema is managed by the desktop app (`hibernate.hbm2ddl.auto=update`); the API expects it to already exist (`ddl-auto=none`), so start the desktop app at least once before using the API.

4. **Run the Android app**: open `android/` in Android Studio and run it on an emulator or device (minSdk 30). It communicates with the REST API via Retrofit — make sure the API is running and reachable from the device.

   **If the Android API address works only sometimes:** emulator networking, virtual Wi-Fi, VPNs, firewalls, and network/IP changes can cause intermittent connections. `ApiClient.java` currently tries `10.0.2.2:8080` first and, after a detected connection failure, tries `127.0.0.1:8080`. Try these options:

   1. **Check the API on the PC:** confirm it is running on port `8080` and open `http://localhost:8080` in the PC browser. Any response, including a 404, confirms that the port is reachable.
   2. **Android emulator:** use `10.0.2.2:8080` and restart both the API and emulator. If it still fails, run `adb reverse tcp:8080 tcp:8080` and restart the app so the `127.0.0.1` fallback can use the tunnel. `adb reverse --list` shows whether the tunnel is registered.
   3. **Physical device over USB:** run `adb reverse tcp:8080 tcp:8080`, then use `127.0.0.1:8080`—set it as `PRIMARY_HOST` for a direct attempt or let the existing fallback try it. Repeat the command after reconnecting the device or restarting adb.
   4. **Physical device over Wi-Fi:** in `android/app/src/main/java/com/example/kursinis_app/api/ApiClient.java`, set `PRIMARY_HOST` to the PC's current LAN IPv4 address (find it with `ipconfig` on Windows). The phone and PC must be on the same network; allow inbound TCP `8080` through the PC firewall and try disabling any VPN. Rebuild the app after changing the host. Do not use `127.0.0.1` here unless adb reverse is configured.
   5. **If it stopped working:** recheck the PC's IP address—DHCP, VPN, WSL, and virtual-machine adapters can change which address is reachable. Restart adb with `adb kill-server` and `adb start-server`, then recreate the reverse tunnel if needed.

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
