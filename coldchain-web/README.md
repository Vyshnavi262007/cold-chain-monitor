# ColdChain Monitor (coldchain-web)

Java 21+ / Spring Boot 3.5 MVC + Thymeleaf + Spring JDBC (JdbcTemplate) + PostgreSQL + Spring Security (BCrypt). No JavaScript is used: charts are server-rendered SVG.

## Run (Windows CMD)
```
cd coldchain-web
set DB_PASSWORD=your_local_postgres_password
set MVN=E:\Downloads\apache-maven-3.10.0-bin\apache-maven-3.10.0\bin\mvn.cmd
%MVN% test
%MVN% spring-boot:run
```
Optional: `set DB_USERNAME=postgres`, `set DB_URL=jdbc:postgresql://localhost:5432/coldchain_db?currentSchema=coldchain_web`. Open http://localhost:8080.
If the older backend already uses port 8080, stop it or add `-Dspring-boot.run.arguments=--server.port=8081`.

Tables are created in a separate schema `coldchain_web` of `coldchain_db` (`CREATE ... IF NOT EXISTS`, nothing is dropped). Demo users, products and shipments are seeded idempotently.

## Local-development demo accounts (not production credentials)
`admin@`, `warehouse@`, `transport@`, `driver@`, `hospital@`, `supplier@`, `inspector@` + `coldchain.local`; password `Admin@123` (`DEMO_PASSWORD`). Demonstration MFA code `123456` (`MFA_CODE`), 5-minute expiry, 5 attempts.

## Login and dashboards
Pick your role on the login page. If it does not match the role stored for that account you get "Selected role does not match this account." (the database role is always authoritative). After MFA each role lands on its own dashboard: `/dashboard/admin`, `/warehouse`, `/transport`, `/driver`, `/hospital`, `/supplier`, `/inspector`. Opening another role's dashboard URL gives "Access denied".

## Implemented
- Auth: BCrypt, demo MFA gate (expiry, attempt limit), CSRF, logout, role-based URL rules plus server-side data scoping (drivers: own shipments; suppliers: own products and their shipments; hospital staff: shipments addressed to them).
- Users (Admin): create, edit, role, activate/deactivate, generated temporary password (shown once), audit log.
- Inventory: products and batches (create, edit, delete with reference checks), search, low-stock/expiring/expired status, pagination.
- Shipments: create with unique tracking numbers and stock reservation (row locks), assignment, validated status transitions with history, cancellation releases stock, delivery confirmation with received quantity, notes and discrepancy alert (duplicate delivery blocked), search, filter, pagination.
- Simulation: Spring `@Scheduled` simulated temperature/humidity/GPS, product-specific thresholds, SVG charts. Also detects delayed shipments, stale sensors, expired and low-stock batches.
- Alerts: one unresolved alert per type per shipment/batch (a resolved alert never blocks a new one), acknowledge, investigation notes, resolve with note.
- Reports (role-restricted) with date/text filters, pagination and CSV export with formula-injection protection.

## Known limitations
- A shipment carries one product/batch line (no multi-line shipments).
- Alert assignment to a named person and per-alert status history tables are not implemented (acknowledge/resolve actors and timestamps are stored on the alert).
- A user deactivated or reset while logged in keeps their current session until it ends.
- Tests: unit tests only (rules, MFA, CSV). There are no database-backed integration tests yet.
- Nothing in this project has been compiled or run by its author in the build environment; see the delivery notes.

## Swing desktop client (com.coldchain.gui)
The Swing application is a separate client of the running Spring Boot backend. It never touches the database or duplicates business rules.

    Swing GUI -> services (com.coldchain.gui) -> ApiClient (HTTP + session cookie + CSRF) -> existing Spring Boot controllers -> JdbcTemplate -> PostgreSQL

`com.coldchain.api` is the only backend addition: a `HandlerInterceptor` that, when a request has `Accept: application/json`, returns the model the existing controller produced as JSON instead of rendering the Thymeleaf page. No existing backend file was modified, so URL security rules, role scoping, transactions and validation are exactly those of the web app. The web pages keep working.

Run (two CMD windows, DB_PASSWORD and MVN set as above):

    Window 1:  %MVN% spring-boot:run
    Window 2:  %MVN% compile exec:java -Dexec.mainClass=com.coldchain.gui.SwingApp

Other backend address: add `-Dcoldchain.url=http://localhost:8081`. Sign in with a demo account, choose the matching role, then enter the MFA code.

### Added in this revision
- **Temperature/humidity history chart** (shipment details, tab "Temperature history"): plots the sensor readings the backend returns, shades the product's permitted range, marks out-of-range readings. Uses a new additive model attribute `series` (up to the latest 60 readings) in `GET /shipments/{id}`; the Thymeleaf page is unaffected.
- **Product edit / delete** (Inventory screen): uses the existing `POST /inventory/products/{id}/update|delete`. Edit: Administrator, Warehouse Manager, and Suppliers for their own products. Delete: Administrator and Warehouse Manager; the backend still refuses products that have batches or shipments. The product code cannot be changed (backend rule).
- **Shipment edit** (shipment details, button "Edit shipment"): NEW backend endpoint `POST /shipments/{id}/edit` (Administrator, Transport Manager, Warehouse Manager - the same roles as shipment creation; also enforced in `SecurityConfig`). Rules: only shipments with status CREATED; quantity, origin, destination, expected delivery, receiving hospital and instructions can change; the batch stays fixed; a quantity change adjusts the batch reservation under a row lock with the same availability and expiry checks as creation; a status-history row and an audit-log row are written. Driver/transport-manager assignment keeps using the existing assign endpoint.
- **User name/email edit** (User management, "Edit name / email"): uses the existing `POST /users/{id}/edit` (Administrator only via `/users/**`). Name 1-100 chars, valid email, duplicate emails rejected by the backend. If you edit the account you are signed in with, the new name shows after the next sign-in.

All client forms validate first for quick feedback; the backend remains the authority.

Still not in the Swing client: changing the batch of an existing shipment (by design - cancel and recreate instead), and reports/charts beyond the shipment history chart.

## Verification status (this delivery)
Executed in the build environment (JDK 21 only):
- All 52 classes of `com.coldchain.gui` compile with `javac` (exit 0).
- A headless smoke run (not shipped) passed 22 checks: the shipment/product/user validators, timestamp conversion, chart rendering to an image (permitted band, limit lines, out-of-range marker, empty-data case), and the four new requests (`POST /shipments/{id}/edit`, `/inventory/products/{id}/update`, `/inventory/products/{id}/delete`, `/users/{id}/edit`) against a local stub HTTP server that rejects POSTs without the CSRF token. The stub is NOT the real backend.
- The changed backend files (`AppController`, `ShipmentFlowController`, `SecurityConfig`) were parse-checked with `javac`: no syntax errors, but a real compile was impossible without the Spring jars.
- Endpoint paths, HTTP methods and parameter names used by the GUI were compared by reading with the controllers and `SecurityConfig`.

NOT executed (no Maven, Spring jars, PostgreSQL or network available):
- `mvn test` and `mvn package`. The JUnit tests `JsonTest` and the new `EditFeaturesTest` were written but never run.
- Any run against the real Spring Boot backend and PostgreSQL: login, MFA, session/CSRF behaviour, the new `/shipments/{id}/edit` endpoint and its stock-reservation SQL, the `series` JSON, and all Swing screens on a real display.
- Role-based access of the seven roles end to end.
- Expired sessions: for `Accept: application/json`, Spring Security may answer 403 instead of a redirect, so the client can say "no permission" rather than "session expired". Sign in again if that happens.
- Times: the backend serialises timestamps in UTC; the edit form converts them to the desktop's time zone and the backend parses the entered time in the server's zone. This is correct when both run in the same zone.

First thing to do on your machine: start PostgreSQL and the backend, run `mvn test`, launch the Swing client and exercise each new feature with each permitted role.

## Setup summary
- Prerequisites: JDK 21, Maven 3.9+, PostgreSQL. Copy `.env.example` values into your own environment; never commit real passwords.
- Database: create `coldchain_db`; `schema.sql` initialises the `coldchain_web` schema when the backend starts.
- Backend URL for Swing: `-Dcoldchain.url=http://host:port` (default `http://localhost:8080`).
