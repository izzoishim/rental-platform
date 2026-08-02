# Rental Platform — Code Reference: Files & Methods

This document is a detailed, file-by-file reference of the codebase. For each file it explains its **purpose** and, where applicable, the **purpose of each method**. Files are presented in dependency/creation order so you can understand how the project was (and is) assembled — from the build definition and application entry point, down through configuration, models, repositories, services, controllers, and finally the views.

> For **how to run and test** the application end-to-end, see [`TESTING_GUIDE.md`](./TESTING_GUIDE.md). For the high-level overview, see [`README.md`](./README.md).

---

## Table of Contents

1. [Build & Entry Point](#1-build--entry-point)
   - `pom.xml`
   - `RentalPlatformApplication.java`
2. [Configuration (`config`)](#2-configuration-config)
   - `SecurityConfig.java`
   - `WebConfig.java`
3. [Domain Model (`model`)](#3-domain-model-model)
   - Enums: `Role`, `PropertyType`, `ApplicationStatus`, `TenancyStatus`, `PaymentStatus`
   - Entities: `User`, `Property`, `Image`, `RentalApplication`, `Tenancy`, `Payment`
4. [Repositories (`repository`)](#4-repositories-repository)
5. [Services (`service`)](#5-services-service)
6. [Controllers (`controller`)](#6-controllers-controller)
7. [Application Config & Templates (`resources`)](#7-application-config--templates-resources)
8. [Tests & Other Files](#8-tests--other-files)

---

## 1. Build & Entry Point

### `pom.xml`
**Purpose:** The Maven Project Object Model — the blueprint that declares how the project is built and which libraries it depends on.

| Element | Purpose |
|---------|---------|
| `<parent>` `spring-boot-starter-parent` `4.1.1-SNAPSHOT` | Inherits Spring Boot dependency management and plugin defaults. |
| `<groupId>com.justice`, `<artifactId>rental-platform` | Unique Maven coordinates for the artifact. |
| `<java.version>21` | Compiles/targets Java 21. |
| `spring-boot-starter-data-jpa` | JPA + Hibernate persistence support. |
| `spring-boot-starter-security` | Authentication & authorization (Spring Security). |
| `spring-boot-starter-thymeleaf` | Server-side HTML templating (Thymeleaf). |
| `spring-boot-starter-validation` | Bean Validation. |
| `spring-boot-starter-webmvc` | Spring MVC web layer. |
| `thymeleaf-extras-springsecurity6` | Thymeleaf ↔ Spring Security integration. |
| `spring-boot-devtools` (runtime) | Live reload during development. |
| `com.mysql:mysql-connector-j` (runtime) | MySQL JDBC driver. |
| `spring-boot-starter-*-test` (test) | Test starters for JPA, security, thymeleaf, validation, webmvc. |
| `spring-boot-maven-plugin` | Enables `mvn spring-boot:run` and repackaging. |
| `<repositories>` spring-snapshots | Points Maven to the Spring snapshot repo (needed for the SNAPSHOT parent). |

### `src/main/java/com/justice/rental_platform/RentalPlatformApplication.java`
**Purpose:** The Spring Boot entry point.

| Method | Purpose |
|--------|---------|
| `main(String[] args)` | Calls `SpringApplication.run(...)` to bootstrap and start the entire application (embedded Tomcat, context, beans). |

---

## 2. Configuration (`config`)

### `SecurityConfig.java`
**Purpose:** Configures authentication (password hashing) and authorization (the security filter chain / URL access rules).

| Method | Purpose |
|--------|---------|
| `passwordEncoder()` | Returns a `BCryptPasswordEncoder` bean used to hash and verify passwords. |
| `securityFilterChain(HttpSecurity http)` | Defines the security rules: public paths (`/register`, `/login`, `/uploads/**`), role-restricted paths (`/landlord/**` → LANDLORD, `/admin/**` → ADMIN, `/tenant/**` → TENANT), all others authenticated; enables form login with a custom login page and default success URL `/`. |

### `WebConfig.java`
**Purpose:** Configures how static/uploaded files are served by Spring MVC.

| Method | Purpose |
|--------|---------|
| `addResourceHandlers(ResourceHandlerRegistry registry)` | Maps the `/uploads/**` URL to the filesystem directory in `app.upload.dir` so uploaded property images are accessible over HTTP. |

---

## 3. Domain Model (`model`)

### Enums

| Enum | Constants | Purpose |
|------|-----------|---------|
| `Role` | `TENANT`, `LANDLORD`, `ADMIN` | The three user roles. Stored as strings in the DB. |
| `PropertyType` | `APARTMENT`, `HOUSE`, `STUDIO`, `CONDO`, `TOWNHOUSE` | Allowed property categories. |
| `ApplicationStatus` | `PENDING`, `APPROVED`, `REJECTED` | Lifecycle of a rental application. |
| `TenancyStatus` | `ACTIVE`, `EXPIRED`, `TERMINATED` | Lifecycle of a tenancy. |
| `PaymentStatus` | `PENDING`, `PAID`, `OVERDUE` | Lifecycle of a rent payment. |

### `User.java`
**Purpose:** The account entity, mapped to the `users` table.

| Method | Purpose |
|--------|---------|
| `User()` / `User(username, password, email, role)` | Constructors (no-arg for JPA; full one for creation). |
| All getters/setters (`getId`, `setId`, `getUsername`, `setUsername`, `getPassword`, `setPassword`, `getEmail`, `setEmail`, `getRole`, `setRole`, `isEnabled`, `setEnabled`) | Standard accessors for the persisted fields. |

### `Property.java`
**Purpose:** A rental property listing, mapped to the `properties` table. Belongs to a landlord (`@ManyToOne` → `User`).

| Method | Purpose |
|--------|---------|
| `Property()` / `Property(title, description, location, type, price, landlord)` | Constructors. |
| All getters/setters | Standard accessors for `id`, `title`, `description`, `location`, `type`, `price`, `available`, `landlord`. |

### `Image.java`
**Purpose:** An uploaded image for a property, mapped to the `images` table. `@ManyToOne` → `Property`.

| Method | Purpose |
|--------|---------|
| `Image()` / `Image(filename, property)` | Constructors. |
| Getters/setters for `id`, `filename`, `property` | Standard accessors. |

### `RentalApplication.java`
**Purpose:** A tenant's application to rent a property, mapped to `rental_applications`. Links `Property` + tenant `User`.

| Method | Purpose |
|--------|---------|
| `RentalApplication()` / `RentalApplication(property, tenant)` | Constructors. Status defaults to `PENDING`, `submittedAt` defaults to now. |
| Getters/setters for `id`, `property`, `tenant`, `status`, `submittedAt`, `reviewedAt` | Standard accessors. |

### `Tenancy.java`
**Purpose:** A rental agreement resulting from an approved application, mapped to `tenancies`. References the application, property, and tenant.

| Method | Purpose |
|--------|---------|
| `Tenancy()` / `Tenancy(application, property, tenant, startDate, endDate, monthlyRent)` | Constructors. Status defaults to `ACTIVE`. |
| Getters/setters for `id`, `application`, `property`, `tenant`, `startDate`, `endDate`, `monthlyRent`, `status` | Standard accessors. |

### `Payment.java`
**Purpose:** A rent payment for a tenancy, mapped to `payments`. `@ManyToOne` → `Tenancy`.

| Method | Purpose |
|--------|---------|
| `Payment()` / `Payment(tenancy, amount, dueDate)` | Constructors. Status defaults to `PENDING`. |
| Getters/setters for `id`, `tenancy`, `amount`, `dueDate`, `paidDate`, `status` | Standard accessors. |

---

## 4. Repositories (`repository`)

All repositories extend `JpaRepository<Entity, Long>` and inherit CRUD, `findById`, `save`, `delete`, etc. These are Spring Data interfaces — implementations are generated at runtime.

### `UserRepository.java`
| Method | Purpose |
|--------|---------|
| `findByUsername(String username)` → `Optional<User>` | Find a user by username (used at login/registration). |
| `findByEmail(String email)` → `Optional<User>` | Find a user by email (used for uniqueness checks). |

### `PropertyRepository.java`
| Method | Purpose |
|--------|---------|
| `findByAvailableTrue()` → `List<Property>` | All properties that are currently available. |
| `findByLandlordId(Long landlordId)` → `List<Property>` | All properties owned by a given landlord. |
| `searchAvailable(location, type, minPrice, maxPrice)` → `List<Property>` | **Custom `@Query`:** returns available properties matching optional location (case-insensitive like), type, and price-range filters. |

### `RentalApplicationRepository.java`
| Method | Purpose |
|--------|---------|
| `findByTenantId(Long tenantId)` | Applications submitted by a tenant (tenant's "My Applications"). |
| `findByPropertyId(Long propertyId)` | Applications for a specific property. |
| `findByStatus(ApplicationStatus status)` | Applications by status. |

### `TenancyRepository.java`
| Method | Purpose |
|--------|---------|
| `findByTenantId(Long tenantId)` | Tenancies where the given user is the tenant. |
| `findByProperty_LandlordId(Long landlordId)` | Tenancies on properties owned by a landlord (landlord's "My Tenants"). |
| `findByStatus(TenancyStatus status)` | Tenancies by status. |

### `PaymentRepository.java`
| Method | Purpose |
|--------|---------|
| `findByTenancyId(Long tenancyId)` | Payments for a tenancy. |
| `findByStatus(PaymentStatus status)` | Payments by status. |
| `findByDueDateBeforeAndStatus(LocalDate date, PaymentStatus status)` | Pending payments due before a date — used to find overdue payments. |

### `ImageRepository.java`
| Method | Purpose |
|--------|---------|
| `findByPropertyId(Long propertyId)` → `List<Image>` | Images for a property (for display in browse/management views). |

---

## 5. Services (`service`)

### `UserService.java`
**Purpose:** User/account business logic — registration and admin moderation.

| Method | Purpose |
|--------|---------|
| `registerUser(username, rawPassword, email, role)` | Validates username/email uniqueness, BCrypt-hashes the password, saves and returns the new `User`. Throws if the username or email is already used. |
| `getAllUsers()` | Returns all users (for the admin users page). |
| `updateRole(userId, newRole)` | Loads a user, changes their role, saves it. |
| `setEnabled(userId, enabled)` | Loads a user, enables/disables their account, saves it. |

### `CustomUserDetailsService.java`
**Purpose:** Bridges the app's `User` entity to Spring Security during login.

| Method | Purpose |
|--------|---------|
| `loadUserByUsername(String username)` | Looks up the user; throws `UsernameNotFoundException` if missing; builds a Spring Security `UserDetails` with the stored password, `ROLE_*` authority, and `disabled` flag for accounts that are not enabled. |

### `PropertyService.java`
**Purpose:** Property business logic.

| Method | Purpose |
|--------|---------|
| `createProperty(property)` | Saves and returns a new property. |
| `getPropertiesByLandlord(landlordId)` | Properties for a landlord. |
| `getAvailableProperties()` | All available properties. |
| `getPropertyById(id)` | Finds a property, throws if not found. |
| `searchProperties(location, type, minPrice, maxPrice)` | Delegates to the repository search query for filtered results. |
| `getAllProperties()` | All properties (for admin). |
| `setAvailability(propertyId, available)` | Sets a property's availability; saves it. |

### `RentalApplicationService.java`
**Purpose:** Rental application lifecycle — submit, review, approve, reject (and auto-wiring tenancy + first payment).

| Method | Purpose |
|--------|---------|
| `submitApplication(property, tenant)` | Blocks a duplicate pending application for the same property+tenant, then saves a new `PENDING` application. |
| `getApplicationsByTenant(tenantId)` | A tenant's applications. |
| `getApplicationsForLandlordProperties(landlordId)` | All applications across a landlord's properties. |
| `getById(id)` | Finds an application, throws if missing. |
| `approve(applicationId)` | Sets status `APPROVED` + `reviewedAt`, **auto-creates a tenancy** (1-year lease starting today) via `TenancyService`, and **generates the first payment** via `PaymentService`. |
| `reject(applicationId)` | Sets status `REJECTED` + `reviewedAt`. |

### `TenancyService.java`
**Purpose:** Tenancy business logic.

| Method | Purpose |
|--------|---------|
| `createFromApplication(application, startDate, endDate)` | Builds and saves a `Tenancy` from an approved application (rent = property price, tenant = applicant). |
| `getTenanciesByTenant(tenantId)` | A tenant's tenancies. |
| `getTenanciesByLandlord(landlordId)` | Tenancies on a landlord's properties. |

### `PaymentService.java`
**Purpose:** Payment business logic — creation, status tracking, marking as paid.

| Method | Purpose |
|--------|---------|
| `createFirstPayment(tenancy)` | Creates the first rent payment for a new tenancy (amount = monthly rent, due = start date). |
| `getPaymentsByTenancy(tenancyId)` | Returns a tenancy's payments, first flagging overdue ones. |
| `markAsPaid(paymentId)` | Sets status `PAID` and `paidDate` to today. |
| `getOverduePayments()` | Pending payments whose due date is before today. |
| `updateOverdueStatus(payment)` *(private)* | If a payment is `PENDING` and due before today, flips it to `OVERDUE` and saves. |

### `FileStorageService.java`
**Purpose:** Persists uploaded image files to disk.

| Method | Purpose |
|--------|---------|
| `store(MultipartFile file)` | Rejects empty files; creates the upload dir; generates a unique UUID-based filename preserving the extension; copies the file to disk; returns the stored filename. |

---

## 6. Controllers (`controller`)

### `AuthController.java`
**Purpose:** Registration and login pages.

| Method | Purpose |
|--------|---------|
| `showRegisterForm()` | GET `/register` → returns the `register` view. |
| `registerUser(username, password, email, role, model)` | POST `/register` → registers the user; on success redirects to `/login?registered`; on error re-renders `register` with the message. |
| `showLoginForm()` | GET `/login` → returns the `login` view. |

### `HomeController.java`
**Purpose:** Root routing after login.

| Method | Purpose |
|--------|---------|
| `home(Authentication)` | GET `/` → redirects to `/admin/dashboard`, `/landlord/dashboard`, or `/tenant/dashboard` based on the user's roles. |

### `DashboardController.java`
**Purpose:** Simple view rendering for the three dashboards.

| Method | Purpose |
|--------|---------|
| `tenantDashboard()` | GET `/tenant/dashboard` → `tenant-dashboard`. |
| `landlordDashboard()` | GET `/landlord/dashboard` → `landlord-dashboard`. |
| `adminDashboard()` | GET `/admin/dashboard` → `admin-dashboard`. |

### `BrowseController.java`
**Purpose:** Tenant property browsing and search.

| Method | Purpose |
|--------|---------|
| `browseProperties(location, type, minPrice, maxPrice, model)` | GET `/tenant/browse` → searches available properties with the optional filters, attaches each property's images, and renders `browse-properties`. |

### `PropertyController.java`
**Purpose:** Landlord property management (list + create with photo upload).

| Method | Purpose |
|--------|---------|
| `listMyProperties(Authentication, model)` | GET `/landlord/properties` → the current landlord's properties with their images. |
| `showCreateForm(model)` | GET `/landlord/properties/new` → renders the create form with property types. |
| `createProperty(title, description, location, type, price, images, Authentication)` | POST `/landlord/properties/new` → creates the property for the current landlord and stores/saves any uploaded images. |
| `getCurrentUser(Authentication)` *(private)* | Resolves the logged-in user from the repository. |

### `TenantApplicationController.java`
**Purpose:** Tenant applications (submit + list).

| Method | Purpose |
|--------|---------|
| `myApplications(Authentication, model)` | GET `/tenant/applications` → the tenant's applications. |
| `apply(propertyId, Authentication, model)` | POST `/tenant/applications/apply/{propertyId}` → submits an application, catching the duplicate-pending guard error and storing it as a model error. |
| `getCurrentUser(Authentication)` *(private)* | Resolves the logged-in tenant. |

### `LandlordApplicationController.java`
**Purpose:** Landlord application review (approve/reject).

| Method | Purpose |
|--------|---------|
| `reviewApplications(Authentication, model)` | GET `/landlord/applications` → applications on the landlord's properties. |
| `approve(id)` | POST `/landlord/applications/{id}/approve` → approves (triggering tenancy + first payment) and redirects. |
| `reject(id)` | POST `/landlord/applications/{id}/reject` → rejects and redirects. |
| `getCurrentUser(Authentication)` *(private)* | Resolves the logged-in landlord. |

### `TenantTenancyController.java`
**Purpose:** Tenant "My Tenancy".

| Method | Purpose |
|--------|---------|
| `myTenancies(Authentication, model)` | GET `/tenant/tenancies` → the tenant's tenancies. |

### `LandlordTenancyController.java`
**Purpose:** Landlord "My Tenants".

| Method | Purpose |
|--------|---------|
| `myTenants(Authentication, model)` | GET `/landlord/tenancies` → tenancies on the landlord's properties. |

### `TenantPaymentController.java`
**Purpose:** Tenant payment history.

| Method | Purpose |
|--------|---------|
| `myPayments(Authentication, model)` | GET `/tenant/payments` → aggregates payments across all the tenant's tenancies and renders `tenant-payments`. |

### `LandlordPaymentController.java`
**Purpose:** Landlord payment history + marking payments paid.

| Method | Purpose |
|--------|---------|
| `viewPayments(tenancyId, model)` | GET `/landlord/payments/tenancy/{tenancyId}` → payment history for one tenancy. |
| `markPaid(id, tenancyId)` | POST `/landlord/payments/{id}/mark-paid` → marks a payment paid and redirects back to that tenancy's payments. |

### `AdminController.java`
**Purpose:** Admin moderation of users and properties.

| Method | Purpose |
|--------|---------|
| `listUsers(model)` | GET `/admin/users` → all users plus the roles for the dropdown. |
| `updateRole(id, role)` | POST `/admin/users/{id}/role` → changes a user's role. |
| `toggleEnabled(id, enabled)` | POST `/admin/users/{id}/toggle-enabled` → enables/disables a user. |
| `listProperties(model)` | GET `/admin/properties` → all properties. |
| `toggleAvailability(id, available)` | POST `/admin/properties/{id}/toggle-availability` → deactivates/reactivates a property. |

---

## 7. Application Config & Templates (`resources`)

### `src/main/resources/application.properties`
**Purpose:** Central runtime configuration.

| Key | Purpose |
|-----|---------|
| `spring.application.name` | Log/display name. |
| `spring.datasource.url` / `username` / `password` | MySQL connection details. |
| `spring.jpa.hibernate.ddl-auto=update` | Auto-create/update the schema. |
| `spring.jpa.show-sql=true` | Log generated SQL. |
| `server.port=8080` | HTTP port. |
| `app.upload.dir=uploads/properties` | Upload folder (used by `FileStorageService`/`WebConfig`). |
| `spring.servlet.multipart.*` | Upload size limits (5MB file / 15MB request). |

### `src/main/resources/templates/`
**Purpose:** Thymeleaf HTML views returned by the controllers.

| File | Purpose |
|------|---------|
| `login.html` | Login form (custom Spring Security login page). |
| `register.html` | Registration form (username, email, password, role). |
| `property-form.html` | Create-property form (incl. multi-file photo upload). |
| `fragments/nav.html` | Shared navigation fragment (Logout button). |
| `tenant-dashboard.html` | Tenant home with links to browse/applications/tenancy/payments. |
| `browse-properties.html` | Available-property list with search filters, images, and Apply buttons. |
| `tenant-applications.html` | Tenant's submitted applications with status. |
| `tenant-tenancies.html` | Tenant's active tenancy details. |
| `tenant-payments.html` | Tenant's payment history table. |
| `landlord-dashboard.html` | Landlord home. |
| `landlord-properties.html` | Landlord's property listings with images. |
| `landlord-applications.html` | Applications on the landlord's properties with Approve/Reject. |
| `landlord-tenancies.html` | Landlord's active tenants with links to payments. |
| `landlord-payments.html` | Payment history per tenancy with Mark-as-Paid. |
| `admin-dashboard.html` | Admin home. |
| `admin-users.html` | Manage users (change role, enable/disable). |
| `admin-properties.html` | Manage properties (toggle availability). |

---

## 8. Tests & Other Files

### `src/test/java/com/justice/rental_platform/RentalPlatformApplicationTests.java`
**Purpose:** Basic Spring Boot smoke test.

| Method | Purpose |
|--------|---------|
| `contextLoads()` | Verifies the Spring application context can start (no failing beans/config). |

### `mvnw`, `mvnw.cmd`
**Purpose:** Maven wrapper scripts so the project can be built without a globally installed Maven (uses the version pinned by the wrapper).

### `uploads/properties/`
**Purpose:** Runtime directory for uploaded property images (referenced by `app.upload.dir`). Git-ignored; created automatically on first upload.

### `target/`
**Purpose:** Generated Maven build output (classes, test reports, copied resources). Do not edit.

---

## Suggested "Creation Order" (Guide for Rebuilding This Project)

If you were to recreate this codebase from scratch, a sensible dependency-ordered sequence is:

1. **`pom.xml`** — declare Spring Boot 4 parent, Java 21, and all starters/dependencies.
2. **`RentalPlatformApplication.java`** — the `@SpringBootApplication` entry point.
3. **`model/` enums** — `Role`, `PropertyType`, `ApplicationStatus`, `TenancyStatus`, `PaymentStatus`.
4. **`model/` entities** — `User`, then `Property` + `Image`, then `RentalApplication`, `Tenancy`, `Payment` (respecting the FK relationships).
5. **`repository/`** — the Spring Data repositories for each entity.
6. **`config/`** — `SecurityConfig` (encoder + filter chain) and `WebConfig` (upload resource handler).
7. **`service/`** — `UserService`, `CustomUserDetailsService`, `FileStorageService`, `PropertyService`, `TenancyService`, `PaymentService`, `RentalApplicationService`.
8. **`controller/`** — auth/home/dashboard, browse/property, applications, tenancies, payments, admin.
9. **`resources/templates/`** — the Thymeleaf views + `fragments/nav.html`.
10. **`application.properties`** — wire up DB, port, uploads, JPA.
11. **`uploads/properties/`** runtime folder + tests.
