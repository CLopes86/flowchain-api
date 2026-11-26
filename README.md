# FlowChain API

> Internal operations management system for multi-unit restaurant chains.

FlowChain replaces manual WhatsApp and Excel-based workflows with a structured, traceable, and role-based REST API — covering weekly supply orders, warehouse stock control, distribution planning, daily chicken stock tracking, urgent inter-unit transfers, and supplier payment registration.

---

## 🚀 Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 21 (LTS) | Programming language |
| Spring Boot | 3.5.13 | Main framework |
| Spring Security + JWT (jjwt) | 0.12.6 | Authentication & authorization |
| Spring Data JPA + Hibernate | 3.x | Database ORM |
| PostgreSQL | 16 | Relational database |
| Docker + Docker Compose | Latest | Containerization |
| Maven | 3.x | Build & dependency management |
| JUnit 5 + Mockito | Latest | Unit & integration testing |
| Swagger / OpenAPI | 2.8.8 | API documentation |
| Lombok | Latest | Boilerplate reduction |

---

## 🏗️ Architecture

The system follows a **Layered Architecture** with clear separation of concerns:

```
Client (Mobile App / Browser)
        ↓ HTTP Request + JWT
JwtAuthenticationFilter   ← Validates the token, sets the security context
        ↓ Authenticated
Spring Security rules     ← Is the request allowed through at all?
        ↓ Authorized
@PreAuthorize on methods  ← Does this user's role allow this operation?
        ↓ Permitted
Controller Layer          ← Receives HTTP requests, validates DTOs
        ↓
Service Layer             ← Business logic, validations, transactions
        ↓
Repository Layer          ← Spring Data JPA, database communication
        ↓
PostgreSQL Database
```

Authentication is **stateless**: no sessions are created. Every request carries
its own proof (the JWT), and the user's identity and role are read from the
token itself — no database lookup is needed to identify the caller.

---

## 👥 System Roles

| Role | Description |
|---|---|
| **ADMIN** | Full access — consolidated lists, all units, user management |
| **WAREHOUSE** | Stock management, distributions, delivery confirmation |
| **UNIT** | Weekly orders, daily chicken stock, payment registration |
| **COURIER** | Urgent transfers between units |

---

## 🏪 Operational Units

The system manages 7 operational units:

| Unit | Type | Special Role |
|---|---|---|
| **Alpha** | Restaurant | Portioning center — bacalhau & entrecosto |
| **Beta** | Restaurant + Take Away | Operations hub — soups, rice, prepared dishes + courier base |
| **Gamma** | Restaurant + Take Away | — |
| **Delta** | Restaurant + Take Away | — |
| **Epsilon** | Take Away | — |
| **Zeta** | Take Away | — |
| **Eta** | Take Away | — |

---

## 📅 Weekly Operational Calendar

| Day | Operation | Responsible |
|---|---|---|
| Monday | Charcoal distribution | Warehouse |
| Tuesday | Warehouse products distribution | Warehouse |
| Thursday | External supplier purchases + distribution | Admin + Warehouse |
| Friday | Meats & prepared dishes distribution | Warehouse |
| Daily | Chicken stock control | Each Unit |
| Any time | Urgent transfers between units | Courier |

---

## 🗺️ Project Roadmap

### ✅ Phase 1 — Setup & Foundations *(Completed)*
- [x] Requirements analysis
- [x] Data model design (12 entities)
- [x] System architecture diagram
- [x] Spring Boot 3.x project setup
- [x] GitHub repository initialization
- [x] Docker Compose — PostgreSQL + pgAdmin
- [x] Project folder structure
- [x] Unit entity with JPA mappings
- [x] UnitRepository, UnitService, UnitController
- [x] First REST endpoint — GET /api/units
- [x] Swagger UI integration
- [x] Global exception handling with `@RestControllerAdvice`

### ✅ Phase 2 — Authentication & Authorization *(Completed)*
- [x] User entity + Role enum (ADMIN, WAREHOUSE, UNIT, COURIER)
- [x] UserRepository with email lookup
- [x] BCrypt password hashing
- [x] Spring Security enabled — stateless `SecurityFilterChain`
- [x] User seeding on startup (`CommandLineRunner`)
- [x] JWT token generation with jjwt (`JwtService`)
- [x] Login endpoint — `POST /api/auth/login`
- [x] JWT authentication filter — token validated on every request
- [x] Role-based access control — `@EnableMethodSecurity` + `@PreAuthorize`
- [x] Verified end to end: same request returns 403 for COURIER and 201 for ADMIN

### 🔄 Phase 3 — Order Management *(In Progress)*
- [x] Order data model — Supplier, Product, WeeklyOrder, OrderItem + OrderStatus enum
- [x] Header-and-lines structure: one order, N product lines
- [x] `BigDecimal` quantities for exact decimal arithmetic
- [x] Reference data seeding (suppliers and products)
- [x] Weekly order submission — `POST /api/orders`
- [x] Transactional creation — order header and all lines saved atomically
- [x] Cascading validation — each order line validated, not just the envelope
- [ ] Prepared dishes order (soup, rice, bacalhau, etc.)
- [ ] Automatic consolidated order list per supplier
- [ ] Order status transitions (PENDING → CONFIRMED → DELIVERED)
- [ ] Prevent duplicate orders (same unit + supplier + week)

### ⏳ Phase 4 — Warehouse & Stock Management
- [ ] Warehouse stock entries and exits
- [ ] Weekly distribution planning per unit
- [ ] Portioning registration (Alpha & Beta units)
- [ ] Delivery confirmation per unit

### ⏳ Phase 5 — Daily Operations
- [ ] Daily chicken stock control (per unit)
- [ ] Urgent product transfers between units
- [ ] Supplier payment registration with invoice photo
- [ ] Operations history and audit trail

### ⏳ Phase 6 — Testing & Documentation
- [ ] Unit tests with JUnit 5 + Mockito
- [ ] Integration tests
- [ ] Full Swagger / OpenAPI documentation
- [ ] API usage examples

### ⏳ Phase 7 — Security & Quality
- [ ] Input validation on all endpoints
- [ ] System logging
- [ ] Externalize secrets (environment variables)
- [ ] Return 401 (instead of 403) for unauthenticated requests
- [ ] Security review

---

## 📁 Project Structure

```
flowchain-api/
├── docs/                          # Project documentation (PDF)
│   ├── FlowChain_Analise_Requisitos.pdf
│   ├── FlowChain_Modelo_Dados.pdf
│   ├── FlowChain_Arquitetura.pdf
│   └── FlowChain_UseCases.html
├── src/
│   ├── main/
│   │   ├── java/com/flowchain/api/
│   │   │   ├── config/            # Startup configuration (DataSeeder)
│   │   │   ├── controller/        # REST Controllers (Unit, Auth, Order)
│   │   │   ├── service/           # Business logic (Unit, Auth, Order)
│   │   │   ├── repository/        # Spring Data JPA repositories
│   │   │   ├── entity/            # JPA entities — Unit, User, Supplier,
│   │   │   │                      #   Product, WeeklyOrder, OrderItem
│   │   │   │                      #   + UnitType, Role, OrderStatus enums
│   │   │   ├── dto/               # Data Transfer Objects
│   │   │   ├── security/          # SecurityConfig, JwtService,
│   │   │   │                      #   JwtAuthenticationFilter
│   │   │   └── exception/         # GlobalExceptionHandler
│   │   └── resources/
│   │       └── application.yaml   # App configuration
│   └── test/                      # Unit & integration tests
├── docker-compose.yml             # PostgreSQL + pgAdmin containers
├── pom.xml                        # Maven dependencies
└── README.md
```

---

## 🐳 Running Locally

### Prerequisites
- Java 21
- Docker + Docker Compose
- Maven 3.x

### Steps

**1. Clone the repository**
```bash
git clone https://github.com/CLopes86/flowchain-api.git
cd flowchain-api
```

**2. Start the database**
```bash
docker compose up -d
```

**3. Run the application**
```bash
./mvnw spring-boot:run
```

**4. Access Swagger UI**
```
http://localhost:8080/swagger-ui/index.html
```

On first startup the application seeds two users, two suppliers and a small
product catalogue, so the API can be tried out immediately.

---

## 🔑 Authentication & Authorization

All endpoints are protected by default. Only `/api/auth/**` and the Swagger
paths are public.

Seeded users:

| Email | Password | Role |
|---|---|---|
| `admin@flowchain.com` | `admin123` | `ADMIN` |
| `estafeta@flowchain.com` | `estafeta123` | `COURIER` |

**1. Get a token**

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@flowchain.com","password":"admin123"}'
```

Response:

```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9...",
  "type": "Bearer",
  "email": "admin@flowchain.com",
  "name": "Patroa",
  "role": "ADMIN"
}
```

**2. Call a protected endpoint**

```bash
curl -X GET http://localhost:8080/api/units \
  -H "Authorization: Bearer <token>"
```

Without the header, the same request is rejected before it ever reaches the
controller.

**3. Role rules in action**

Creating a unit is restricted to `ADMIN`. The same request, with two different
tokens:

```bash
curl -i -X POST http://localhost:8080/api/units \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Iota","type":"TAKEAWAY","prepCenter":false}'
```

| Token | Result |
|---|---|
| `COURIER` | `403 Forbidden` — authenticated, but not permitted |
| `ADMIN` | `201 Created` — unit created |

**How it works**

- The token is signed with an HMAC-SHA key and is valid for 24 hours
- Its payload carries `sub` (email), `role`, `iat` and `exp`
- `JwtAuthenticationFilter` validates the signature on every request and places
  the authenticated user in the Spring Security context
- `@PreAuthorize("hasRole('ADMIN')")` then checks the role before the method runs
- Passwords are never stored — only their BCrypt hash, with a unique salt per user

> ⚠️ Development credentials only. Change them, and move the JWT secret to an
> environment variable, before any real deployment.

---

## 📦 Submitting a Weekly Order

A weekly order is a **header plus N product lines** — a unit orders several
products from one supplier for a given week. Restricted to `UNIT` and `ADMIN`.

```bash
curl -i -X POST http://localhost:8080/api/orders \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "unitId": "<unit uuid>",
    "supplierId": "<supplier uuid>",
    "weekDate": "2026-11-30",
    "items": [
      { "productId": "<product uuid>", "quantity": 20.5, "notes": "fresh if available" },
      { "productId": "<product uuid>", "quantity": 15 }
    ]
  }'
```

Response — `201 Created`, with names resolved and the unit of measure attached
to each line:

```json
{
  "id": "103d1756-8647-44ed-90c5-4958a75f44d9",
  "unitName": "Gamma",
  "supplierName": "Recheio",
  "weekDate": "2026-11-30",
  "status": "PENDING",
  "createdAt": "2026-11-26T15:46:50.07289",
  "items": [
    { "productName": "Bacalhau", "unitOfMeasure": "kg", "quantity": 20.50, "notes": "fresh if available" },
    { "productName": "Arroz", "unitOfMeasure": "kg", "quantity": 15.00, "notes": null }
  ]
}
```

**Design notes**

- The whole operation runs in a single transaction — if any product does not
  exist, nothing is persisted, so an order is never half-saved
- Quantities use `BigDecimal`, not `double`: binary floating point cannot
  represent decimals exactly, and the errors accumulate when summing order lines
- The status is set by the server, never by the client — an order always starts
  as `PENDING`
- Validation cascades into each line, so a negative quantity is rejected before
  the service runs

---

## 📋 Main API Endpoints

| Method | Endpoint | Role | Description | Status |
|---|---|---|---|---|
| POST | `/api/auth/login` | Public | User login — returns JWT | ✅ |
| GET | `/api/units` | Authenticated | List all units | ✅ |
| GET | `/api/units/{id}` | Authenticated | Get unit by ID | ✅ |
| POST | `/api/units` | ADMIN | Create new unit | ✅ |
| DELETE | `/api/units/{id}` | ADMIN | Delete unit | ✅ |
| POST | `/api/orders` | UNIT, ADMIN | Submit weekly order | ✅ |
| GET | `/api/orders/consolidated` | ADMIN, WAREHOUSE | Consolidated order list | ⏳ |
| POST | `/api/warehouse/stock` | WAREHOUSE | Register stock movement | ⏳ |
| POST | `/api/distributions` | WAREHOUSE | Create distribution | ⏳ |
| PUT | `/api/distributions/{id}/confirm` | WAREHOUSE | Confirm delivery | ⏳ |
| POST | `/api/chicken-stock` | UNIT | Daily chicken stock | ⏳ |
| POST | `/api/transfers` | COURIER | Register urgent transfer | ⏳ |
| POST | `/api/payments` | UNIT | Register supplier payment | ⏳ |

> ✅ endpoints are implemented and enforce the role shown. ⏳ endpoints are
> planned for the phases above; their roles are the intended design.

---

## 📄 Documentation

Full project documentation is available in the `/docs` folder:

- 📋 [Requirements Analysis](docs/FlowChain_Analise_Requisitos.pdf)
- 🗄️ [Data Model](docs/FlowChain_Modelo_Dados.pdf)
- 🏗️ [Architecture Diagram](docs/FlowChain_Arquitetura.pdf)
- 📊 [Use Case Diagram](docs/FlowChain_UseCases.html)

---

## 👨‍💻 Author

<img src="https://github.com/CLopes86.png" alt="Cesaltino Lopes" width="100" style="border-radius: 50%"/>

**Cesaltino Lopes**
Computer Science Student @ IPCB — Castelo Branco, Portugal

[![GitHub](https://img.shields.io/badge/GitHub-CLopes86-181717?style=flat&logo=github)](https://github.com/CLopes86)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Cesaltino%20Lopes-0077B5?style=flat&logo=linkedin)](https://www.linkedin.com/in/cesaltino-lopes/)
[![Email](https://img.shields.io/badge/Email-c.lopes46cv@gmail.com-D14836?style=flat&logo=gmail)](mailto:c.lopes46cv@gmail.com)

---

*This project is under active development. New features are added progressively following the roadmap above.*