# Car Showroom 🚗

A Spring Boot web application for a car dealership network.
Customers browse cars in different showrooms and book test drives;
administrators manage showrooms, cars, drivers and approve test-drive requests.

**GitHub:** https://github.com/akimkaludaev0000-cpu/testDemo

---

## Domain description

| Entity | Description |
|---|---|
| **Showroom** | A dealer center with a name and address. |
| **Car** | A car (brand, model, year, price, horsepower, availability) that belongs to one showroom. |
| **Driver** | A customer identified by a unique driver-license number. Created automatically on first booking. |
| **TestDrive** | A booking of one car by one driver on a date, with a status. |

### Relationships

- **Showroom 1 : N Car**: one showroom has many cars (`car.showroom_id` FK).
- **Driver N : M Car**: through the `test_drive` join table (a driver can test many cars, a car can be tested by many drivers). The join table also stores `drive_date` and `status`.

### Business rules (service layer)

- A test drive can be booked only for an **available** car.
- The date must be **from tomorrow up to 30 days ahead**.
- A driver cannot book the **same car twice on the same day**.
- Status flow: `PENDING → APPROVED → COMPLETED`, `PENDING → REJECTED`, `PENDING/APPROVED → CANCELLED`. Any other change is rejected.
- A showroom **cannot be deleted while it still has cars**.
- Showroom names must be **unique**.
- Errors are reported with custom exceptions `NotFoundException` and `BusinessException`, handled by `@ControllerAdvice`.

---

## Tech stack

- Java 17+ (tested on JDK 27), Spring Boot 4.2
- Spring MVC + Thymeleaf (web UI)
- Spring JDBC (`JdbcTemplate`) + H2 in-memory database
- Bean Validation (`@NotBlank`, `@Min`, `@Pattern` …)
- JUnit 5 (service tests)

## Project structure

```
src/main/java/com/example/demo
├── model/          Showroom, Car, Driver, TestDrive, TestDriveStatus (domain entities)
├── dto/            BookingForm (customer booking form)
├── repository/     CRUD interfaces (ShowroomRepository, CarRepository, ...)
│   └── jdbc/       JdbcTemplate implementations
├── service/        Business logic and validation (@Service)
├── exception/      NotFoundException, BusinessException, global handlers
└── controller/
    ├── web/        Customer UI (CustomerController)
    ├── admin/      Admin panel controllers
    └── api/        Read-only JSON API
src/main/resources
├── application.properties
├── schema.sql      tables
├── data.sql        seed data
├── templates/      Thymeleaf pages (customer/, admin/)
└── static/css/     styles
```

All dependencies are injected **through constructors** (Spring IoC/DI).
Controllers only talk to services, services only talk to repository **interfaces**.

---

## How to build and run

Requirements: JDK 17 or newer (Maven is included as `mvnw`).

```bash
mvn spring-boot:run
# or, without installed Maven:
./mvnw spring-boot:run        # Linux / macOS
mvnw.cmd spring-boot:run      # Windows
```

Then open **http://localhost:8080**.

Run tests:

```bash
mvn test
```

The database is in-memory: it is recreated from `schema.sql` and `data.sql` on every start.

H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:showroomdb`, user `sa`, empty password).

---

## Endpoints

### Customer UI

| Method | URL | Description |
|---|---|---|
| GET | `/` | Catalog of available cars |
| GET | `/?showroomId={id}` | Catalog filtered by showroom |
| GET | `/cars/{id}` | Car details + booking form |
| POST | `/cars/{id}/book` | Book a test drive |
| GET | `/my-bookings?phone={phone}` | Customer's bookings by phone |
| POST | `/my-bookings/{id}/cancel` | Cancel own booking |

### Admin panel

| Method | URL | Description |
|---|---|---|
| GET | `/admin` | Dashboard (counters) |
| GET | `/admin/test-drives` | All test drives |
| POST | `/admin/test-drives/{id}/status` | Approve / reject / complete (`status` param) |
| GET | `/admin/cars` | List cars |
| GET | `/admin/cars/new` | New car form |
| GET | `/admin/cars/{id}/edit` | Edit car form |
| POST | `/admin/cars` | Create or update car |
| POST | `/admin/cars/{id}/toggle` | Show / hide car in catalog |
| POST | `/admin/cars/{id}/delete` | Delete car |
| GET | `/admin/showrooms` | List showrooms |
| GET | `/admin/showrooms/new` | New showroom form |
| GET | `/admin/showrooms/{id}/edit` | Edit showroom form |
| POST | `/admin/showrooms` | Create or update showroom |
| POST | `/admin/showrooms/{id}/delete` | Delete showroom (only if it has no cars) |
| GET | `/admin/drivers` | List drivers |
| POST | `/admin/drivers/{id}/delete` | Delete driver and their test drives |

### JSON API (read-only)

| Method | URL | Description |
|---|---|---|
| GET | `/api/cars` | All cars |
| GET | `/api/cars/{id}` | One car (404 JSON if not found) |
| GET | `/api/showrooms` | All showrooms |
| GET | `/api/test-drives` | All test drives |

---

## Demo scenario

1. **Customer:** open `/`, filter by showroom, open a car and book a test drive (e.g. phone `+996555111222`, license `KG1234567`).
2. **Customer:** open *My bookings* and enter the phone to see the request with status `PENDING`.
3. **Admin:** open `/admin/test-drives` and approve the request, then mark it completed.
4. **Admin:** add a new car in `/admin/cars/new`, hide a car from the catalog, try to delete a showroom that has cars (an error is shown).
