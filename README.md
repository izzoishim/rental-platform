# Rental Platform

A full-stack web application for managing rental properties. It connects **landlords** (who list and rent out properties), **tenants** (who browse, apply for, and pay rent on properties), and **admins** (who moderate users and properties).

The project is built with **Spring Boot 4** (Java 21), uses **Spring Security** for authentication and role-based access control, **Spring Data JPA / Hibernate** for persistence against a **MySQL** database, and **Thymeleaf** for server-rendered HTML views.

## Companion Documents

- **[`TESTING_GUIDE.md`](./TESTING_GUIDE.md)** — Step-by-step guide to running the app and testing every feature end-to-end, from account creation through approving applications and marking rent payments as paid.
- **[`CODE_REFERENCE.md`](./CODE_REFERENCE.md)** — A file-by-file, method-by-method reference of the entire codebase, including a suggested order for recreating the project.

---

## Table of Contents

- [Companion Documents](#companion-documents)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [How It Works (Domain Overview)](#how-it-works-domain-overview)
- [Role-Based Access](#role-based-access)
- [Project Structure](#project-structure)
- [Folder Summaries](#folder-summaries)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [Building & Running](#building--running)
- [Database Setup](#database-setup)
- [Configuration Reference](#configuration-reference)
- [Troubleshooting](#troubleshooting)

---

## Features

### Authentication & Registration
- Users register with a **username**, **password**, **email**, and a chosen **role** (`TENANT`, `LANDLORD`, or `ADMIN`).
- Passwords are stored securely using **BCrypt** hashing.
- Login handled by Spring Security form login with a custom `UserDetailsService`.
- Admin can **disable/enable** accounts; disabled users cannot log in.

### Role-Based Dashboards
- After login, users are automatically routed to their role-specific dashboard (`/` redirects appropriately).
- **Tenant dashboard** – links to browse, applications, tenancies, and payments.
- **Landlord dashboard** – links to properties, applications, tenancies, and payments.
- **Admin dashboard** – entry point to user and property moderation.

### Property Management (Landlord)
- Landlords can **create** property listings (title, description, location, type, price).
- Landlords can **upload multiple images** per property (stored on disk, UUID-named).
- Landlords see their own properties with their images.
- Landlords can **approve or reject** rental applications; approving auto-creates a tenancy and the first rent payment.

### Browsing & Search (Tenant)
- Tenants can browse **available** properties.
- **Filter/search** by location, property type, and price range (min/max).
- Tenants can **apply** to rent a property (guarded against duplicate pending applications).

### Tenancies
- Once an application is approved, a **tenancy** is created (defaults to a 1-year lease starting today, rent equal to the property price).
- Tenants see their tenancies; landlords see the tenants renting their properties.

### Payment Tracking
- Approving an application generates the tenant's **first rent payment**.
- Payments track **amount, due date, paid date, and status** (`PENDING`, `PAID`, `OVERDUE`).
- Overdue payments are automatically flagged when viewed.
- Landlords can **mark a payment as paid**.
- Tenants see their own payment history.

### Admin Moderation
- Admins can view all **users** and change their **role**.
- Admins can enable/disable users.
- Admins can view all **properties** and toggle their **availability**.

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Java 21 |
| Framework | Spring Boot 4 (4.1.1-SNAPSHOT) |
| Web | Spring MVC (`spring-boot-starter-webmvc`) |
| Security | Spring Security (`spring-boot-starter-security`) |
| Persistence | Spring Data JPA + Hibernate |
| Database | MySQL 8 |
| Templates | Thymeleaf + `thymeleaf-extras-springsecurity6` |
| Validation | Bean Validation (`spring-boot-starter-validation`) |
| Build Tool | Maven |
| Object Mapping | Jackson (default) |
| Dev Tooling | Spring Boot DevTools (hot reload) |
| File Uploads | Servlet multipart (5MB per file / 15MB per request) |

---

## How It Works (Domain Overview)

The core flow of the platform:

```mermaid
flowchart LR
    A[Tenant registers] --> B[Browses / searches properties]
    B --> C[Submits rental application]
    C --> D[Landlord reviews application]
    D -->|Approve| E[Tenancy created + first payment]
    D -->|Reject| F[Application marked rejected]
    E --> G[Landlord tracks & marks payments paid]
    E --> H[Tenant views payment history]
    B --> I[Admin moderates users & properties]
```

- A **`User`** can be a `TENANT`, `LANDLORD`, or `ADMIN`.
- A **`Property`** belongs to a landlord (`ManyToOne` → `User`), may have many **`Image`** records, and has an availability flag.
- A **`RentalApplication`** links a **`Property`** and a tenant `User`, with a lifecycle of `PENDING → APPROVED/REJECTED`.
- An approved `RentalApplication` becomes a **`Tenancy`** (with lease dates and monthly rent).
- A **`Payment`** belongs to a `Tenancy`, with due/paid dates and a `PENDING/PAID/OVERDUE` status.

---

## Role-Based Access

Configured in `SecurityConfig.java`:

| URL pattern | Required role |
|-------------|---------------|
| `/register`, `/login` | Public (permit all) |
| `/uploads/**` | Public (served images) |
| `/landlord/**` | `ROLE_LANDLORD` |
| `/admin/**` | `ROLE_ADMIN` |
| `/tenant/**` | `ROLE_TENANT` |
| anything else | Authenticated |

The login page is customized to `/login` with a redirect to `/` on success (which then forwards to the correct dashboard by role).

---

## Project Structure

```
rental-platform/
├── pom.xml                                    # Maven build config & dependencies
├── mvnw / mvnw.cmd                            # Maven wrapper scripts
├── src/
│   ├── main/
│   │   ├── java/com/justice/rental_platform/
│   │   │   ├── RentalPlatformApplication.java  # Spring Boot entry point
│   │   │   ├── config/                         # Security & web configuration
│   │   │   ├── controller/                     # HTTP controllers (MVC)
│   │   │   ├── model/                          # JPA entities + enums
│   │   │   ├── repository/                     # Spring Data repositories
│   │   │   └── service/                        # Business logic
│   │   └── resources/
│   │       ├── application.properties          # App configuration
│   │       └── templates/                      # Thymeleaf HTML views + fragments
│   └── test/
│       └── java/com/justice/rental_platform/   # Tests
│           └── RentalPlatformApplicationTests.java
├── uploads/
│   └── properties/                             # Uploaded property images (git-ignored)
└── target/                                     # Maven build output (generated)
```

---

## Folder Summaries

### `pom.xml`
The Maven **Project Object Model**. Declares the Spring Boot parent, the Java 21 target, and all dependencies (web MVC, security, data JPA, Thymeleaf, validation, MySQL driver, devtools). It also points to the **Spring Snapshots** repository, which is required because the project uses a `4.1.1-SNAPSHOT` Spring Boot version.

### `src/main/java/com/justice/rental_platform/RentalPlatformApplication.java`
The main class. Annotated with `@SpringBootApplication` and contains the `main` method that bootstraps the application with `SpringApplication.run`.

### `config/`
Spring configuration classes.
- **`SecurityConfig.java`** – defines the `PasswordEncoder` bean (BCrypt) and the `SecurityFilterChain` governing which URLs require which roles, plus the custom login page.
- **`WebConfig.java`** – implements `WebMvcConfigurer` to map the `/uploads/**` URL to the filesystem upload directory so property images can be served.

### `controller/`
Spring MVC controllers. Each handles HTTP requests, calls a service, and returns a Thymeleaf view name (or a redirect).
- `AuthController` – register/login pages.
- `HomeController` – `/` → redirects to the right dashboard by role.
- `DashboardController` – renders the three role dashboards.
- `BrowseController` – tenant property browsing + search.
- `PropertyController` – landlord property CRUD + image upload.
- `TenantApplicationController` – tenant apply/my applications.
- `LandlordApplicationController` – landlord approve/reject applications.
- `TenantTenancyController` – tenant my tenancies.
- `LandlordTenancyController` – landlord my tenants.
- `TenantPaymentController` – tenant payment history.
- `LandlordPaymentController` – landlord payment history + mark-as-paid.

### `model/`
JPA entities and enums that map to database tables.
- **Entities:** `User`, `Property`, `Image`, `RentalApplication`, `Tenancy`, `Payment`.
- **Enums:** `Role`, `PropertyType`, `ApplicationStatus`, `TenancyStatus`, `PaymentStatus`.

### `repository/`
Spring Data JPA repositories providing database access. They extend `JpaRepository` and declare derived query methods (e.g. `findByLandlordId`, `findByTenantId`) plus one custom `@Query` for searching available properties.

### `service/`
Business-logic layer sitting between controllers and repositories.
- `UserService` – registration, role updates, enable/disable.
- `CustomUserDetailsService` – loads users for Spring Security login.
- `PropertyService` – property creation, lookup, search, availability.
- `RentalApplicationService` – submit/approve/reject applications; approval wires up a tenancy + first payment.
- `TenancyService` – creates tenancies and looks them up by tenant/landlord.
- `PaymentService` – creates payments, tracks paid/overdue status.
- `FileStorageService` – persists uploaded image files to disk.

### `resources/application.properties`
Application configuration: datasource (MySQL), JPA/Hibernate settings, server port, upload directory, and multipart limits.

### `resources/templates/`
Thymeleaf HTML views.
- **Shared:** `fragments/nav.html` (logout button fragment), `login.html`, `register.html`, `property-form.html`.
- **Tenant:** `tenant-dashboard.html`, `browse-properties.html`, `tenant-applications.html`, `tenant-tenancies.html`, `tenant-payments.html`.
- **Landlord:** `landlord-dashboard.html`, `landlord-properties.html`, `landlord-applications.html`, `landlord-tenancies.html`, `landlord-payments.html`.
- **Admin:** `admin-dashboard.html`, `admin-users.html`, `admin-properties.html`.

### `src/test/`
Contains `RentalPlatformApplicationTests.java`, a basic `@SpringBootTest` that verifies the application context loads.

### `uploads/properties/`
Runtime directory where uploaded property images are stored (referenced by `app.upload.dir`). Should be git-ignored.

### `target/`
Maven build output (compiled classes, processed resources, test reports). Generated; do not edit.

---

## Prerequisites

Before you can build and run the project you need:

1. **Java 21 (JDK)** — the project targets Java 21.
2. **Maven 3.8+** — build tooling (or use the included Maven wrapper `mvnw`/`mvnw.cmd`).
3. **MySQL 8** — a running MySQL server for the database.

### Install Java 21
- **Windows:** Download and install the **Microsoft OpenJDK 21** or **Eclipse Temurin 21** JDK, or use `winget install Microsoft.OpenJDK.21`. Or check with Maven/Java in the terminal once installed.
- **macOS:** `brew install openjdk@21`
- **Linux (Ubuntu/Debian):** `sudo apt install openjdk-21-jdk`

Verify:
```bash
java -version
```
You should see a version starting with `21`.

### Install Maven
- **Windows:** `winget install Apache.Maven` (if winget cannot find it, download the binary zip from https://maven.apache.org/download.cgi and add its `bin` folder to your `Path`).
- **macOS:** `brew install maven`
- **Linux:** `sudo apt install maven`

Verify:
```bash
mvn -version
```
If `mvn` is not recognized, add the Maven `bin` directory to your system `Path` and open a new terminal.

### Install MySQL
- **Windows:** Download the full `mysql-installer-community-8.0.x.msi` from https://dev.mysql.com/downloads/installer/ (the large offline installer, ~400+ MB — not the small web installer). Choose **Developer Default**, set a **root password**, and make sure **"Configure MySQL Server as a Windows Service"** and **"Start at System Startup"** are both checked (service name `MySQL80`).
- **macOS:** `brew install mysql` then `brew services start mysql`
- **Linux:** `sudo apt install mysql-server` then `sudo systemctl enable --now mysql`

Verify the service is running:
```powershell
Get-Service -Name "*mysql*"     # Windows: expect MySQL80 with status Running
```
```bash
mysql --version
```

If you get `ERROR 2003: Can't connect to MySQL server` confirm the MySQL service is actually started (e.g. `Start-Service MySQL80` on Windows).

---

## Installation & Setup

1. **Clone / place the repository** on your machine.
2. **Install the prerequisites** above (JDK 21, Maven, MySQL).
3. **Create the database** in MySQL:

   ```sql
   CREATE DATABASE IF NOT EXISTS rental_platform;
   ```

   You can run this via the MySQL client:
   ```bash
   mysql -u root -p
   ```
   then paste the `CREATE DATABASE` statement and type `exit;`.

4. **Configure the datasource** in `src/main/resources/application.properties` so it matches your MySQL credentials:

   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/rental_platform
   spring.datasource.username=root
   spring.datasource.password=YOUR_MYSQL_PASSWORD

   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.show-sql=true

   server.port=8080

   app.upload.dir=uploads/properties
   spring.servlet.multipart.max-file-size=5MB
   spring.servlet.multipart.max-request-size=15MB
   ```

   > Because the Spring Boot version is a `SNAPSHOT` build, the correct snapshot repository is already configured in `pom.xml`.

---

## Building & Running

### Build (compile)
```bash
mvn clean compile
```

### Run the application
Using Maven:
```bash
mvn spring-boot:run
```
or using the Maven wrapper (Windows):
```cmd
mvnw.cmd spring-boot:run
```

### Run tests
```bash
mvn test
```

### Access the app
Once started, open your browser at:
```
http://localhost:8080
```

You will land on `/login`. Register a new account (choose your desired role), then log in to be routed to the correct dashboard.

> **Note:** The application is configured to listen on port `8080` (`server.port=8080`).

---

## Database Setup

- **DDL strategy:** `spring.jpa.hibernate.ddl-auto=update` — Hibernate will create/update the schema automatically from the entity classes, so you usually only need to create the empty database.
- **Tables created:** `users`, `properties`, `images`, `rental_applications`, `tenancies`, `payments`.
- **SQL logging:** `spring.jpa.show-sql=true` prints the generated SQL to the console for debugging.

---

## Configuration Reference

| Property | Purpose |
|----------|---------|
| `spring.application.name` | Application name shown in logs. |
| `spring.datasource.url` | JDBC URL for MySQL. |
| `spring.datasource.username` | DB username. |
| `spring.datasource.password` | DB password. |
| `spring.jpa.hibernate.ddl-auto` | Schema generation strategy (`update`). |
| `spring.jpa.show-sql` | Log generated SQL (`true`). |
| `server.port` | HTTP port (`8080`). |
| `app.upload.dir` | Filesystem folder for uploaded property images. |
| `spring.servlet.multipart.max-file-size` | Max single uploaded file (5MB). |
| `spring.servlet.multipart.max-request-size` | Max total multipart request size (15MB). |

---

## Troubleshooting

### `mvn` / `java` not recognized
The executable isn't on your system `Path`. Add the relevant `bin` directory (e.g. `C:\Program Files\Java\...\bin`, Maven's `bin`) to `Path`, then open a **new** terminal.

### `ERROR 2003 (HY000): Can't connect to MySQL server on 'localhost:3306'`
The MySQL **server** isn't running (the client is fine). Start the MySQL service:
```powershell
Start-Service MySQL80
# or set it to auto-start:
Set-Service -Name MySQL80 -StartupType Automatic
```
On Windows, if no MySQL service exists, reinstall using the full `mysql-installer-community` and ensure "Configure MySQL Server as a Windows Service" is checked.

### `Access denied for user 'root'`
The password in `application.properties` doesn't match your MySQL root password. Update `spring.datasource.password`.

### "No static resource ..." / 404 on a page
This usually means no controller mapping matched, or a controller wasn't registered as a bean. Make sure:
- The controller class has `@Controller` and a correct `@RequestMapping`/`@GetMapping`.
- Every `.java` file under `src/main/java` has a **public class whose name matches its filename** (a mismatch, e.g. `LandlordPaymentContorller.java`, causes "The public type X must be defined in its own file").
- Do **not** place `.java` files under `src/main/resources/templates/` — they won't be compiled and Spring won't pick them up.
