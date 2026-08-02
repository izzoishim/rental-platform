# Rental Platform — End-to-End Testing & Usage Guide

This guide walks you through **running the application** and **testing every functionality end-to-end**, starting from account creation all the way to approving a rental application and marking rent payments as paid.

It is written as a step-by-step script you can follow through the browser. It covers the full lifecycle for all three roles: **Tenant**, **Landlord**, and **Admin**.

> **Prerequisite:** Complete the setup in the main `README.md` ("Prerequisites", "Installation & Setup", and "Database Setup") so MySQL is running, the database exists, and the app builds.

---

## Table of Contents

1. [Start the Application](#1-start-the-application)
2. [Overview of Test Accounts & Roles](#2-overview-of-test-accounts--roles)
3. [Part A — Registration (Account Creation)](#part-a--registration-account-creation)
4. [Part B — Logging In & Role-Based Home](#part-b--logging-in--role-based-home)
5. [Part C — Landlord: Create a Property Listing (with photos)](#part-c--landlord-create-a-property-listing-with-photos)
6. [Part D — Tenant: Browse, Search, and Apply](#part-d--tenant-browse-search-and-apply)
7. [Part E — Landlord: Review & Approve/Reject Applications](#part-e--landlord-review--approvereject-applications)
8. [Part F — Verify Tenancy Creation](#part-f--verify-tenancy-creation)
9. [Part G — Payments: First Payment Created](#part-g--payments-first-payment-created)
10. [Part H — Landlord: Mark a Payment as Paid](#part-h--landlord-mark-a-payment-as-paid)
11. [Part I — Tenant: View Payment History](#part-i--tenant-view-payment-history)
12. [Part J — Admin: Moderate Users & Properties](#part-j--admin-moderate-users--properties)
13. [Part K — Edge Cases & Security Checks](#part-k--edge-cases--security-checks)
14. [Summary Test Checklist](#summary-test-checklist)

---

## 1. Start the Application

From the project root, run:

```bash
mvn spring-boot:run
```

Wait until you see a line like:

```
Tomcat started on port 8080
Started RentalPlatformApplication ... in X.XXX seconds
```

Open your browser to:

```
http://localhost:8080
```

You should be redirected to the **login** page.

> **Tip:** The app uses Spring Boot DevTools, so Java/template changes are picked up automatically. If you change `application.properties`, restart the app.

---

## 2. Overview of Test Accounts & Roles

You will need three accounts to test everything. Register them all up front (see Part A). Suggested accounts:

| Role | Username | Purpose |
|------|----------|---------|
| `LANDLORD` | `landlord1` | Creates listings, reviews applications, marks payments paid. |
| `TENANT` | `tenant1` | Browses/searchs, applies, views tenancy and payments. |
| `TENANT` (2nd) | `tenant2` | Tests the duplicate-pending-application guard (optional). |
| `ADMIN` | `admin1` | Moderates users & properties. |

> **Note:** The registration form only exposes **Tenant** and **Landlord** as selectable roles. There is **no UI control to register an Administrator**. To create an admin, either:
> - Register as a Tenant or Landlord, then promote that user to `ADMIN` via the **Admin → Manage Users** page (from an existing admin), **or**
> - **Manually insert an admin row** directly into MySQL (see below).

### (Optional) Creating an admin directly in MySQL

The `password` column stores a **BCrypt hash** (BCrypt passwords can't be typed in plaintext). To insert an admin with a known password, generate a BCrypt hash first — e.g. via https://bcrypt-generator.com for password `admin123`, then run:

```sql
INSERT INTO users (username, password, email, role, enabled)
VALUES ('admin1', '<BCRYPT_HASH_OF_admin123>', 'admin@example.com', 'ADMIN', true);
```

---

## Part A — Registration (Account Creation)

**Test the `/register` page.**

1. Go to `http://localhost:8080/register`.
2. Fill in the form:
   - **Username:** `landlord1`
   - **Email:** `landlord1@example.com`
   - **Password:** `somePassword1`
   - **I am a:** `Landlord`
3. Click **Register**. You should be redirected to the login page with `?registered` in the URL.
4. Register the other accounts the same way:
   - `tenant1` / `tenant1@example.com` as **Tenant**
   - `tenant2` / `tenant2@example.com` as **Tenant** (optional)
5. **Negative test:** try registering with a username or email that already exists (e.g. register `landlord1` again). You should stay on `/register` and see the error message **"Username already taken"** (or the email variant).

**What's verified:** registration, BCrypt password hashing, uniqueness checks on username/email, and redirect to login.

---

## Part B — Logging In & Role-Based Home

**Test the `/login` page and role-based redirect.**

1. Go to `http://localhost:8080/login`.
2. Log in as **`landlord1`** (`somePassword1`). Spring Security authenticates via `CustomUserDetailsService`.
3. After login you'll be redirected to `/`, and `HomeController` should forward you to the **landlord dashboard** (`/landlord/dashboard`).
4. Log out (use the **Logout** button on the page), then log in as **`tenant1`**. Confirm you are sent to the **tenant dashboard** (`/tenant/dashboard`).

**What's verified:** form login, correct role extraction (`ROLE_*` authorities), and role-based home routing.

---

## Part C — Landlord: Create a Property Listing (with photos)

**Testing `/landlord/properties`.**

1. On the landlord dashboard, open **My Properties** (or go to `/landlord/properties`). It will be empty initially.
2. Click **List a New Property** (the "new" link → `property-form.html`, posted to `/landlord/properties/new`).
3. Fill the form:
   - **Title:** `Modern Downtown Loft`
   - **Description:** `A bright 1-bedroom loft near the park.`
   - **Location:** `Austin`
   - **Type:** `APARTMENT`
   - **Price (per month):** `1500.00`
   - **Photos:** select one or more image files (`.jpg`/`.png`).
4. Click **Create Listing**.
5. You should be redirected back to `/landlord/properties`, and the new property should appear **with its uploaded photos**.

**What's verified:** property creation, landlord linkage, image file upload (saved to `uploads/properties/` with a UUID name), and image display via `/uploads/**`.

**Add a second property for search testing** — e.g. "Suburban Family House", location `Dallas`, type `HOUSE`, price `2200.00`.

---

## Part D — Tenant: Browse, Search, and Apply

**Testing `/tenant/browse` and `/tenant/applications`.**

1. Log in as **`tenant1`** (or stay logged in and open `/tenant/browse`).
2. The browse page lists all **available** properties created by landlords (both the loft and the house).
3. **Search test:** use the filter form and enter:
   - **Location:** `Austin` → only the "Modern Downtown Loft" should show.
   - **Type:** `HOUSE` → only the house should show.
   - **Min Price / Max Price:** e.g. min `1000` max `2000` → only listings in range.
   - Combine filters and clear them to confirm all properties return when empty.
4. Click **Apply** on the "Modern Downtown Loft".
5. Open **My Applications** (`/tenant/applications`). The application should be listed with status **PENDING**.

**What's verified:** available-property listing, multi-field search query, apply flow, and application persistence.

---

## Part E — Landlord: Review & Approve/Reject Applications

**Testing `/landlord/applications`.**

1. Log out and log back in as **`landlord1`**.
2. Open **Applications** (`/landlord/applications`).
3. You should see the application from `tenant1` for "Modern Downtown Loft" with status **PENDING**.
4. **Test the Reject path first (optional):**
   - Have `tenant2` apply to the house, then as landlord, click **Reject**.
   - Confirm the application becomes **REJECTED** and the action buttons disappear.
5. For `tenant1`'s application on the loft, click **Approve**.

**What's verified:** landlord sees only applications on their own properties, and approve/reject transitions.

---

## Part F — Verify Tenancy Creation

**What should happen automatically:** When an application is **approved**, `RentalApplicationService.approve(...)` auto-creates a **Tenancy** (1-year lease starting today, monthly rent = property price) and generates the tenant's **first payment**.

1. Log in as **`tenant1`** and open **My Tenancy** (`/tenant/tenancies`).
   - You should see: Property "Modern Downtown Loft", Start = today, End = today + 1 year, Monthly Rent = `1500.00`, Status = **ACTIVE**.
2. Log in as **`landlord1`** and open **My Tenants** (`/landlord/tenancies`).
   - You should see the active tenancy with tenant `tenant1`, and a **View Payments** link.

**What's verified:** automatic tenancy creation with correct lease dates and rent from the property price.

---

## Part G — Payments: First Payment Created

When the tenancy was created, the first rent payment record was generated (amount = monthly rent, due date = tenancy start date, status = **PENDING**).

1. As **`landlord1`**, open **My Tenants** (`/landlord/tenancies`), and click **View Payments** on the active tenancy.
   - This opens `/landlord/payments/tenancy/{tenancyId}` (`landlord-payments.html`).
2. You should see **one payment** with:
   - **Amount:** `1500.00`
   - **Due Date:** = the tenancy start date (today)
   - **Paid Date:** *(blank)*
   - **Status:** `PENDING`
   - An **Action:** "Mark as Paid" button.

**What's verified:** first-payment auto-generation on approval.

> **About OVERDUE:** The logic marks a payment over **due** (status `OVERDUE`) if it is still `PENDING` and its due date is before today. To observe this, you'd need a payment whose due date is in the past — the current flow's first payment is due today, so it stays `PENDING`. This behavior is visible in `PaymentService.updateOverdueStatus` and it auto-saves as `OVERDUE` when viewed after the due date passes.

---

## Part H — Landlord: Mark a Payment as Paid

**Testing the payment workflow / "approving payments".**

1. Still on the landlord payment history page for `tenant1`'s tenancy, click **Mark as Paid**.
2. You'll be redirected back to the same page.
3. The payment should now show:
   - **Status:** `PAID`
   - **Paid Date:** today
   - The **"Mark as Paid"** button should no longer appear (it's hidden once status is `PAID`).

**What's verified:** `PaymentService.markAsPaid` sets status `PAID` and records the paid date; the UI reflects this.

---

## Part I — Tenant: View Payment History

**Testing `/tenant/payments`.**

1. Log in as **`tenant1`**.
2. Open **My Payments** (`/tenant/payments`).
3. You should see the payment for the loft with amount `1500.00`, due date, and status **PAID** (with today's paid date).

**What's verified:** tenants see only the payments attached to their tenancies, including the paid status.

---

## Part J — Admin: Moderate Users & Properties

**Testing `/admin/users`, `/admin/properties`, and role-based access.**

1. Log in as an **admin** (see Part A note on creating an admin).
2. Open **Manage Users** (`/admin/users`).
   - All registered users are listed with username, email, role, and enabled flag.
   - **Change Role test:** pick `tenant2` and change role to `LANDLORD`, click **Update**; the row's role should change. (You can change it back.)
   - **Disable/Enable test:** click **Disable** on `tenant2`; the row shows `enabled=false`. Log out and try logging in as `tenant2` — login should be **denied** (disabled account). Log back in as admin and re-enable them.
3. Open **Manage Properties** (`/admin/properties`).
   - All properties are listed with landlord, location, price, and available flag.
   - **Toggle availability test:** click **Deactivate Listing** on "Modern Downtown Loft".
4. **Cross-check the effect of deactivating:**
   - Log in as a tenant and open `/tenant/browse`: the deactivated property should **not** appear (browse only shows available properties).
   - Back as admin, click **Reactivate Listing** and confirm it reappears in browse.

**What's verified:** admin user-moderation (role change + enable/disable) and property moderation (availability toggle), plus the effect on tenant browsing.

---

## Part K — Edge Cases & Security Checks

1. **Duplicate pending application:**
   - As `tenant1`, try applying again to the same property (the one they already have a pending/approved application for).
   - The application should **not** be duplicated (guarded by `submitApplication`). If it's pending, you'll get an error message; if it's already approved, no new application is created.

2. **Role-based URL security:**
   - While logged in as a **tenant**, try to visit `/landlord/dashboard`, `/landlord/properties`, or `/admin/users`.
   - You should be **blocked** (access denied / redirected) because those paths require the `LANDLORD` or `ADMIN` role.
   - While logged in as a **landlord**, try `/tenant/browse` (blocked) and `/admin/**` (blocked).
   - While not logged in, try `/tenant/dashboard` — you should be redirected to `/login`.

3. **Large file upload limit:**
   - Try uploading an image larger than **5 MB** (or a request over **15 MB**). The multipart limits should reject it with an error.

4. **Property availability effect on applications:**
   - A property that is not available does not appear in tenant browse, so tenants cannot apply to it through the UI.

---

## Summary Test Checklist

Use this to confirm all functionality is working:

**Authentication & Accounts**
- [ ] Registration works and rejects duplicate username/email
- [ ] Login works; wrong credentials are rejected
- [ ] Home `/` routes to the correct role dashboard
- [ ] Disabled account cannot log in

**Landlord**
- [ ] Can list a property with multiple images
- [ ] Sees only their own properties
- [ ] Can approve an application → tenancy auto-created
- [ ] Can reject an application
- [ ] Sees their tenants and payment history

**Tenant**
- [ ] Can browse only available properties
- [ ] Can search by location, type, and price range
- [ ] Can apply to a property (no duplicates)
- [ ] Sees their applications with status
- [ ] Sees their tenancy (1-year lease, rent = property price)
- [ ] Sees their payment history

**Payments**
- [ ] First payment auto-generated on approval
- [ ] Landlord can mark a payment as paid (status `PAID`, paid date set)
- [ ] Mark-as-paid button disappears once paid
- [ ] Tenant sees the paid status

**Admin**
- [ ] Can change a user's role
- [ ] Can disable/enable a user
- [ ] Can deactivate/reactivate a property listing
- [ ] Deactivated property disappears from tenant browse

**Security**
- [ ] Role-based access blocks tenants/landlords from admin and other-role paths
- [ ] Unauthenticated users are redirected to login
- [ ] Upload size limits enforced

---

## Quick Reference of Key URLs

| URL | Role | Purpose |
|-----|------|---------|
| `/register` | Public | Create an account |
| `/login` | Public | Log in |
| `/` | Any logged-in | Redirect to role dashboard |
| `/landlord/dashboard` | LANDLORD | Landlord home |
| `/landlord/properties` | LANDLORD | List my properties |
| `/landlord/properties/new` | LANDLORD | Create a property + upload images |
| `/landlord/applications` | LANDLORD | Review & approve/reject applications |
| `/landlord/tenancies` | LANDLORD | My active tenants |
| `/landlord/payments/tenancy/{id}` | LANDLORD | Payment history for a tenancy |
| `/tenant/dashboard` | TENANT | Tenant home |
| `/tenant/browse` | TENANT | Browse & search properties |
| `/tenant/applications` | TENANT | My applications |
| `/tenant/tenancies` | TENANT | My tenancy |
| `/tenant/payments` | TENANT | My payment history |
| `/admin/dashboard` | ADMIN | Admin home |
| `/admin/users` | ADMIN | Manage users (role, enable/disable) |
| `/admin/properties` | ADMIN | Manage properties (availability) |
