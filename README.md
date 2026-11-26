# Logistics Shipment and Delivery Tracking System
**Domain:** Logistics / Transportation  
**Organization / Context:** L&T Construction Operations  

---

## 1. Student and Project Details

| Field | Detail |
| :--- | :--- |
| **Group / Team / Batch Name** | **Aleph** |
| **Student Names & Register Numbers** | 1. **Gagan pervaje** (1BM25AD015)<br>2. **Nayan Sarda** (1BM25AD034)<br>3. **Maanas Bhandari** (1BM25AD030) |
| **Project Title** | **11. Logistics Shipment and Delivery Tracking System** |
| **Course / Lab / Batch** | **Skill Lab** |
| **Submission Date** | **28-11-2026** |
| **GitHub Repository** | [https://github.com/saisudarshanb08-commits/lnt](https://github.com/saisudarshanb08-commits/lnt) |

---

## 2. Problem Statement and Proposed Solution

### Problem Statement
Logistics coordinators face severe operational friction when tracking consignments, construction material shipments, client accounts, destination project sites, drivers, and milestone events using spreadsheets. Spreadsheet-based tracking lacks real-time visibility, makes it difficult to detect delayed/overdue consignments, permits accidental data deletions, and fails to maintain an immutable audit trail of milestone movements.

### Proposed Solution
Develop a high-performance **Shipment Operations and Tracking Application** that centralizes:
- Customer master directory (Corporate, Retail, Wholesale, Government).
- Driver directory with real-time status management (`AVAILABLE`, `ON_DUTY`, `INACTIVE`).
- Hub directory with origin tracking.
- Shipment booking and driver/hub assignments.
- Status milestone recording (`BOOKED`, `PICKED_UP`, `IN_TRANSIT`, `OUT_FOR_DELIVERY`, `DELIVERED`, `CANCELLED`).
- Automatic synchronization of shipment current status with the latest milestone event.
- Overdue and delayed shipment intelligence dashboard based on expected vs. current dates.
- Prevention of accidental deletion for shipments with recorded tracking events.

*(Note: Per specifications, external GPS hardware tracking, route optimization algorithms, SMS gateways, and authentication security are explicitly excluded to keep focus on robust operational tracking and five persistent entities).*

---

## 3. System Architecture & Tech Stack

```mermaid
graph LR
    subgraph Frontend["Angular 17 Single Page App"]
        A[Dashboard Component] --> S[Angular HttpClient Services]
        B[Shipment Form & List] --> S
        C[Timeline & Milestone Tracker] --> S
        D[Customer / Driver / Hub Masters] --> S
    end

    subgraph Backend["Spring Boot 3.2.5 REST API"]
        S -->|JSON REST Requests| RC[REST Controllers]
        RC --> SRV[Service Layer & Business Rules]
        SRV --> REPO[Spring Data JPA Repositories]
    end

    subgraph Database["MySQL 8.0 InnoDB Database"]
        REPO --> DB[(logistics_db)]
    end
```

### Technology Matrix
- **Frontend:** Angular 17, TypeScript, Angular Router, Reactive & Template-Driven Forms, Bootstrap 5.3, Bootstrap Icons, Inter Typography.
- **Backend:** Java 17, Spring Boot 3.2.5, Spring Web MVC, Spring Data JPA, Hibernate Validator (Jakarta Validation), Lombok-free clean POJOs.
- **Database:** MySQL 8.0+ with InnoDB storage engine, foreign key cascades/restrictions, check constraints, indexes (with H2 in-memory profile for standalone test execution).
- **API Tooling:** Postman v2.1 Collection (`postman_collection.json`), CORS configuration for Angular `http://localhost:4200`.

---

## 4. Entity-Relationship (ER) Model & Database Schema

The system implements **strictly five persistent entities** with shipment address fields normalized directly onto the `Shipment` table:

```mermaid
erDiagram
    CUSTOMERS ||--o{ SHIPMENTS : "creates (1:N)"
    DRIVERS ||--o{ SHIPMENTS : "assigned_to (1:N nullable)"
    HUBS ||--o{ SHIPMENTS : "originates_from (1:N)"
    HUBS ||--o{ TRACKING_EVENTS : "milestone_at (1:N nullable)"
    SHIPMENTS ||--o{ TRACKING_EVENTS : "contains_milestones (1:N)"

    CUSTOMERS {
        bigint customer_id PK
        varchar customer_code UK "NOT NULL"
        varchar name "NOT NULL"
        varchar phone "NOT NULL"
        varchar email "NOT NULL"
        varchar customer_type "NOT NULL"
    }

    DRIVERS {
        bigint driver_id PK
        varchar driver_code UK "NOT NULL"
        varchar full_name "NOT NULL"
        varchar phone "NOT NULL"
        varchar licence_number UK "NOT NULL"
        varchar availability_status "NOT NULL"
    }

    HUBS {
        bigint hub_id PK
        varchar hub_code UK "NOT NULL"
        varchar hub_name "NOT NULL"
        varchar city "NOT NULL"
        varchar address "NOT NULL"
        varchar contact_number "NOT NULL"
    }

    SHIPMENTS {
        bigint shipment_id PK
        varchar tracking_number UK "NOT NULL"
        bigint customer_id FK "NOT NULL"
        bigint driver_id FK "NULLABLE"
        bigint origin_hub_id FK "NOT NULL"
        varchar destination_address "NOT NULL"
        varchar destination_city "NOT NULL"
        date created_date "NOT NULL"
        date expected_delivery_date "NOT NULL"
        varchar shipment_status "NOT NULL"
        decimal weight "NOT NULL"
    }

    TRACKING_EVENTS {
        bigint event_id PK
        bigint shipment_id FK "NOT NULL"
        datetime event_date_time "NOT NULL"
        varchar event_status "NOT NULL"
        bigint hub_id FK "NULLABLE"
        varchar remarks "NOT NULL"
        varchar updated_by "NOT NULL"
    }
```

### Key Business Constraints
1. **Append-Only Milestones:** Tracking events are append-only. Event editing is permitted only with an explicit correction remark (`[CORRECTION] <reason>`).
2. **Current Status Synchronization:** Recording a new tracking event immediately synchronizes the shipment's `shipment_status` to match the latest milestone.
3. **Driver Availability Transition:** Assigning a driver sets their status to `ON_DUTY`. When the shipment status reaches `DELIVERED` or `CANCELLED`, the driver is automatically released back to `AVAILABLE`.
4. **Referential Integrity on Deletion:** Deletion of shipments with active tracking history (`count > 1`) is rejected with HTTP `400 Bad Request`.
5. **Date Integrity:** `expectedDeliveryDate` cannot precede `createdDate`.
6. **Unique Constraints:** `tracking_number`, `customer_code`, `driver_code`, `hub_code`, `licence_number` are strictly unique.

---

## 5. REST API Documentation

Base URL: `http://localhost:8080/api`

| Resource / Group | HTTP Method | Endpoint Path | Description | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| **Dashboard** | `GET` | `/api/dashboard/summary` | Overall KPI counts, overdue consignments list, recent bookings | `200 OK` |
| **Customers** | `GET` | `/api/customers` | List customers (with optional `?search=` filter) | `200 OK` |
| | `GET` | `/api/customers/{id}` | Get customer details by ID | `200 OK`, `404` |
| | `POST` | `/api/customers` | Register a new customer | `201 Created`, `400` |
| | `PUT` | `/api/customers/{id}` | Update customer details | `200 OK`, `400`, `404` |
| | `DELETE` | `/api/customers/{id}` | Delete customer (if no active shipments) | `200 OK`, `400` |
| **Drivers** | `GET` | `/api/drivers` | List drivers (with optional `?search=` filter) | `200 OK` |
| | `GET` | `/api/drivers/available` | List available drivers ready for assignment | `200 OK` |
| | `GET` | `/api/drivers/{id}` | Get driver details by ID | `200 OK`, `404` |
| | `POST` | `/api/drivers` | Register a new driver | `201 Created`, `400` |
| | `PUT` | `/api/drivers/{id}` | Update driver details / availability status | `200 OK`, `400`, `404` |
| | `DELETE` | `/api/drivers/{id}` | Delete driver | `200 OK`, `400` |
| **Hubs** | `GET` | `/api/hubs` | List distribution hubs (optional `?search=`) | `200 OK` |
| | `GET` | `/api/hubs/{id}` | Get hub details by ID | `200 OK`, `404` |
| | `POST` | `/api/hubs` | Register a new hub | `201 Created`, `400` |
| | `PUT` | `/api/hubs/{id}` | Update hub details | `200 OK`, `400`, `404` |
| | `DELETE` | `/api/hubs/{id}` | Delete hub | `200 OK`, `400` |
| **Shipments** | `GET` | `/api/shipments` | List shipments (supports `?search=` and `?status=`) | `200 OK` |
| | `GET` | `/api/shipments/{id}` | Get shipment by primary key ID | `200 OK`, `404` |
| | `GET` | `/api/shipments/tracking/{trackingNumber}` | Get shipment by tracking code (e.g. `TRK-2026-0001`) | `200 OK`, `404` |
| | `GET` | `/api/shipments/{trackingNumber}/timeline` | Get milestone timeline, progress percentage, overdue flag | `200 OK`, `404` |
| | `GET` | `/api/shipments/overdue` | List overdue shipments | `200 OK` |
| | `POST` | `/api/shipments` | Create / book shipment (auto-creates `BOOKED` event) | `201 Created`, `400` |
| | `PUT` | `/api/shipments/{id}` | Update shipment parameters | `200 OK`, `400`, `404` |
| | `POST` | `/api/shipments/{id}/assign-driver` | Assign driver to shipment and set driver `ON_DUTY` | `200 OK`, `400`, `404` |
| | `DELETE` | `/api/shipments/{id}` | Delete shipment (only permitted if no active history) | `200 OK`, `400` |
| **Tracking Events** | `GET` | `/api/tracking-events` | List events (optional `?shipmentId=`) | `200 OK` |
| | `GET` | `/api/tracking-events/{id}` | Get specific tracking event by ID | `200 OK`, `404` |
| | `POST` | `/api/tracking-events` | Append milestone event (auto updates shipment status) | `201 Created`, `400` |
| | `PUT` | `/api/tracking-events/{id}` | Correct milestone event (requires remarks explanation) | `200 OK`, `400`, `404` |
| | `DELETE` | `/api/tracking-events/{id}` | Delete event (re-evaluates latest status) | `200 OK`, `400` |

---

## 6. Database Setup & Installation

### Option A: MySQL 8.0 (Standard Production Database)
1. Open **MySQL Workbench** or MySQL CLI.
2. Connect to your local MySQL instance (`localhost:3306`).
3. Run the schema creation and initial seed data scripts located in the `database/` folder:
   ```sql
   -- Run in MySQL Workbench / Command Line:
   SOURCE database/schema.sql;
   SOURCE database/sample_data.sql;
   ```
4. Update database credentials if needed in `backend/src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/logistics_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
   spring.datasource.username=root
   spring.datasource.password=root
   ```

### Option B: Automatic Startup Seeding
The backend includes a `DataInitializerService` that automatically checks if the database is fresh and seeds all 5 customers, 5 drivers, 5 hubs, 6 shipments, and 18 tracking milestones on first launch.

---

## 7. How to Run Backend and Frontend

### Running the Backend (Spring Boot)
Ensure Java 17+ and Maven are installed.
```bash
cd backend
mvn clean spring-boot:run
```
The REST API will launch at `http://localhost:8080`.
*(To test with zero database setup using H2 in-memory, pass `-Dspring-boot.run.profiles=h2`).*

### Running the Frontend (Angular)
Ensure Node.js (v18+) and npm are installed.
```bash
cd frontend
npm install
npm start
```
Open your browser and navigate to: **`http://localhost:4200`**

---

## 8. Postman Testing Guide

A complete, pre-configured Postman collection is provided in the root directory: **`postman_collection.json`**.

### How to Import & Run:
1. Open Postman.
2. Click **Import** > Select `postman_collection.json`.
3. Set the collection variable `baseUrl` to `http://localhost:8080/api` (pre-configured).
4. Run requests in each folder:
   - **Dashboard:** Verify summary metrics and overdue counts.
   - **Customers / Drivers / Hubs:** Verify full CRUD operations (GET, POST, PUT, DELETE).
   - **Shipments:** Verify booking, searching, driver assignment, and timeline retrieval.
   - **Tracking Events:** Record milestones (`PICKED_UP`, `IN_TRANSIT`, `OUT_FOR_DELIVERY`, `DELIVERED`) and observe automatic shipment status sync.
   - **Business Rules (Negative Tests):**
     - Verify duplicate tracking number rejection (HTTP `400`).
     - Verify expected delivery date before created date rejection (HTTP `400`).
     - Verify deletion rejection for shipments with active tracking history (HTTP `400`).

---

## 9. Testing Scenarios & Evidence Matrix

| Test Case | Steps / Input | Expected Result | Status |
| :--- | :--- | :--- | :---: |
| **TC-01: Create / Read Customer** | `POST /api/customers` with new valid code & details | Customer is persisted in MySQL and appears in list | **PASS** |
| **TC-02: Create / Read Driver** | `POST /api/drivers` with license & phone | Driver is saved with `AVAILABLE` status | **PASS** |
| **TC-03: Create / Read Hub** | `POST /api/hubs` with city & address | Hub is registered and selectable in dropdowns | **PASS** |
| **TC-04: Register Shipment** | Submit shipment form with customer, origin hub, dates, weight | Shipment created with status `BOOKED`, auto-logs initial tracking event | **PASS** |
| **TC-05: Assign Driver** | `POST /api/shipments/{id}/assign-driver` | Driver is assigned, driver availability becomes `ON_DUTY`, milestone logged | **PASS** |
| **TC-06: Append Milestone Event** | Record `IN_TRANSIT` event for shipment | Milestone added to timeline; shipment `shipment_status` syncs to `IN_TRANSIT` | **PASS** |
| **TC-07: Deliver Shipment** | Record `DELIVERED` event | Shipment status updates to `DELIVERED`, assigned driver released to `AVAILABLE` | **PASS** |
| **TC-08: Timeline Search** | Search by tracking number (e.g. `TRK-2026-0001`) | Chronological timeline displayed with milestone details & progress indicator | **PASS** |
| **TC-09: Overdue Detection** | Set `expectedDeliveryDate` in the past | Shipment flagged as Overdue and highlighted in Red on Dashboard & Timeline | **PASS** |
| **TC-10: Reject Invalid Date** | Submit expected delivery date earlier than created date | HTTP 400 Bad Request returned with descriptive error message | **PASS** |
| **TC-11: Reject Duplicate Tracking Number** | Attempt to register existing tracking code | HTTP 400 Bad Request returned; no duplicate record inserted | **PASS** |
| **TC-12: Reject Unpermitted Delete** | Attempt `DELETE` on shipment with multiple milestones | HTTP 400 Bad Request returned preventing history deletion | **PASS** |

---

## 10. Step-by-Step Screenshots Evidence Guide

When assembling your submission report, capture the following 8 screenshots using the running application:

1. **Screenshot 1 – Project Setup:**
   - Display project folder structure in VS Code / IDE: `backend` (`pom.xml`, entities, controllers, services), `database` (`schema.sql`, `sample_data.sql`), and `frontend` (`package.json`, components, services).
2. **Screenshot 2 – Home / Dashboard:**
   - Open `http://localhost:4200/#/dashboard`. Shows total shipments, status counts (Booked, In-Transit, Delivered), active drivers, and the Overdue Shipments alert table.
3. **Screenshot 3 – Create (Shipment Registration):**
   - Open `http://localhost:4200/#/shipments/new`. Show filled form (Customer, Origin Hub, Driver, Destination Address, Expected Date, Weight) and successful creation notification with generated tracking number.
4. **Screenshot 4 – Read / List (Consignment Directory):**
   - Open `http://localhost:4200/#/shipments`. Show searchable list of shipments, status badges, search filter by tracking number/city, and action buttons.
5. **Screenshot 5 – Update (Milestone Event / Driver Assignment):**
   - Open `http://localhost:4200/#/shipments/{trackingNumber}/timeline`. Show modal adding a new tracking milestone (e.g. `OUT_FOR_DELIVERY`) and the updated visual milestone stepper.
6. **Screenshot 6 – Delete / Status Cancellation:**
   - Demonstrate permitted deletion on an un-dispatched booking or status change to `CANCELLED`, showing the updated UI list and message.
7. **Screenshot 7 – API / Backend (Postman Verification):**
   - Show Postman sending `GET /api/dashboard/summary` or `POST /api/tracking-events` with HTTP `200`/`201` response payload and timestamp.
8. **Screenshot 8 – Database (MySQL Persistence):**
   - Open MySQL Workbench / CLI showing `SELECT * FROM shipments;` and `SELECT * FROM tracking_events;` confirming persistent relational rows and foreign keys.

---

## 11. Final Submission Verification Checklist

- [x] Problem statement, objectives, target users, and manual tracking workflow fully documented.
- [x] Angular UI implements modular components, router hash navigation, reactive/template forms, and centralized `HttpClient` services.
- [x] Spring Boot 3 implements Controller-Service-Repository architecture with Bean Validation and custom Global Exception handling.
- [x] MySQL schema script includes InnoDB engine, primary keys, foreign key constraints, unique constraints, and check constraints.
- [x] Exactly five persistent entities implemented (`Customer`, `Driver`, `Hub`, `Shipment`, `TrackingEvent`).
- [x] Shipment address fields stored directly on `Shipment` to preserve the 5-entity requirement.
- [x] Append-only tracking milestone timeline with automatic status synchronization.
- [x] Deletion of shipments with active milestone history blocked by business rules.
- [x] Overdue shipment detection and dashboard alert for past delivery dates.
- [x] Ready-to-import Postman v2.1 collection file (`postman_collection.json`) provided.
- [x] Automated JUnit 5 integration tests (`LogisticsApplicationTests.java`) testing business rule validations.
