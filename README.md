# Government Office Queue Management System (GovQueue)
### Second-Year Full-Stack Java Engineering Project

A full-stack, enterprise-grade Queue and Appointment Management System for public government offices (Tehsildar/Revenue, Regional Transport Office [RTO], and Municipal Corporation).

---

## 🏗️ System Architecture & Technology Stack

| Layer | Technology | Role |
| :--- | :--- | :--- |
| **Frontend** | HTML5, CSS3, Modern JavaScript (ES6+), Fetch API | Responsive citizen, staff & admin dashboards |
| **Backend** | Java 17+, Spring Boot 3.3.4, Spring Web, Spring Security | RESTful API controllers, business logic & security |
| **Persistence / ORM** | Spring Data JPA, Hibernate ORM | Object-relational mapping, transactional queries |
| **Database** | Embedded H2 Relational Database (`/h2-console`) | Persistent SQL schema, entity mapping & console |
| **Security** | BCrypt Password Hashing (`BCryptPasswordEncoder`) | One-way salted hash for secure credential storage |

---

## 📁 Project Structure

```
gov-queue-system/
├── README.md
├── vercel.json                              # Vercel static frontend configuration
├── run-backend.bat                          # 1-Click Windows Launcher (H2 mode JAR)
├── frontend/                                # Modern HTML/CSS/JS User Interface
│   ├── index.html                           # Main Landing Portal
│   ├── print-qr-signs.html                  # Printable A4 Desk Counter QR Signs
│   ├── assets/logo.svg                      # Government Emblem
│   ├── css/style.css                        # Design System Stylesheet
│   ├── js/
│   │   ├── api.js                           # Fetch API connector for Spring Boot REST
│   │   ├── store.js                         # Dual-mode data engine (Live REST + Client Cache)
│   │   ├── data.js                          # Initial reference data
│   │   ├── qr-helper.js                     # ISO/IEC 18004 SVG QR Code generator
│   │   ├── jsQR.js                          # Real-time camera QR decoder
│   │   └── script.js                        # Toast alerts & UI utilities
│   ├── citizen/                             # Citizen Portal
│   │   ├── index.html                       # Citizen Login & Registration
│   │   ├── book.html                        # Appointment Booking Wizard
│   │   ├── scan.html                        # Physical Desk QR Scanner (Arrival check-in)
│   │   ├── queue.html                       # Live Ticker (People Ahead & Wait Time)
│   │   └── js/citizen.js
│   ├── staff/                               # Staff Counter Console
│   │   ├── index.html                       # Desk Officer Login
│   │   ├── dashboard.html                   # Call Next Citizen & Complete Service
│   │   └── js/staff.js
│   └── admin/                               # Executive Oversight Console
│       ├── index.html                       # Admin login
│       ├── dashboard.html                   # Live KPIs, Desk Monitor & QR Sheets
│       └── js/admin.js
│
└── backend/                                 # Spring Boot Java 17+ Backend
    ├── pom.xml                              # Maven Configuration (Dependencies & Plugins)
    ├── run.bat                              # 1-Click Windows Launcher
    └── src/
        └── main/
            ├── java/com/govqueue/
            │   ├── GovQueueApplication.java # Spring Boot Main Application Entry Point
            │   ├── config/                  # Configuration & Seeding
            │   │   ├── CorsConfig.java      # Cross-Origin Resource Sharing (CORS) setup
            │   │   ├── SecurityConfig.java  # BCrypt & SecurityFilterChain
            │   │   └── DataInitializer.java # Auto-seeds DB on first run
            │   ├── controller/              # RESTful API Endpoints
            │   │   ├── AuthController.java
            │   │   ├── OfficeController.java
            │   │   ├── AppointmentController.java
            │   │   ├── QueueController.java
            │   │   ├── StaffController.java
            │   │   ├── AdminController.java
            │   │   └── GlobalExceptionHandler.java
            │   ├── dto/                     # Data Transfer Objects (Request/Response)
            │   │   ├── ApiResponse.java
            │   │   ├── AuthRequest.java / AuthResponse.java
            │   │   ├── RegisterRequest.java
            │   │   ├── AppointmentRequest.java
            │   │   ├── CheckInRequest.java
            │   │   ├── TokenStatusResponse.java
            │   │   ├── DeskQueueResponse.java
            │   │   └── AdminStatsResponse.java
            │   ├── entity/                  # JPA Database Entities
            │   │   ├── Role.java (CITIZEN, STAFF, ADMIN)
            │   │   ├── User.java
            │   │   ├── GovernmentOffice.java
            │   │   ├── Department.java
            │   │   ├── ServiceEntity.java
            │   │   ├── Desk.java (holds unique permanent QR code)
            │   │   ├── Appointment.java
            │   │   ├── AppointmentStatus.java
            │   │   ├── QueueToken.java
            │   │   └── TokenStatus.java
            │   ├── repository/              # Spring Data JPA Repositories
            │   │   ├── UserRepository.java
            │   │   ├── OfficeRepository.java
            │   │   ├── DepartmentRepository.java
            │   │   ├── ServiceRepository.java
            │   │   ├── DeskRepository.java
            │   │   ├── AppointmentRepository.java
            │   │   └── QueueTokenRepository.java
            │   └── service/                 # Core Business Logic Layer
            │       ├── AuthService.java
            │       ├── OfficeService.java
            │       ├── AppointmentService.java
            │       ├── QueueService.java
            │       ├── StaffService.java
            │       └── AdminService.java
            └── resources/
                └── application.properties   # Embedded H2 & H2 Console settings
```

---

## 🚀 How to Run the Project

### Option A: Full-Stack Mode (Spring Boot + H2 Database)
Double-click `run-backend.bat` (or run inside `backend/` using Maven `mvn spring-boot:run`).
- Portal URL: `http://localhost:8080`
- REST APIs: `http://localhost:8080/api/offices`
- H2 Web SQL Console: `http://localhost:8080/h2-console` (`JDBC URL: jdbc:h2:mem:govqueue_db`, User: `sa`, Password empty)

### Option B: Static Frontend Deployment (Vercel)
The `frontend/` directory works standalone on Vercel via `vercel.json` (client-cache dual mode).

---

## 🔑 Default Seed Credentials

| Role | Email / ID | Password | Access Details |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin@govqueue.in` | `admin123` | Full Executive Console, KPI metrics, Desk status |
| **Desk 1 Staff** | `sharma@district.gov.in` | `sharma123` | Desk 1 (Tehsildar Certificates) |
| **Desk 2 Staff** | `patil@district.gov.in` | `patil123` | Desk 2 (Tehsildar Land Records) |
| **Desk 3 Staff** | `verma@rto.gov.in` | `verma123` | Desk 3 (RTO Driving Licenses) |
| **Citizen** | `citizen@gmail.com` | `citizen123` | Appointment booking, desk arrival QR & tracking (or register any new email) |

---

## 📌 Core System Rules & External Viva Q&A

### 1. Why is there ONE QR code per desk instead of per appointment?
> **Viva Answer:** In government offices, generating an appointment QR code slip allows dishonest citizens to scan early from home or pass slips to others. Our architecture places **one permanent physical QR code on the desk counter sign**. The citizen must physically walk to the department counter to scan it. The backend verifies their appointment eligibility on the spot and generates a real-time queue token.

### 2. How do you prevent duplicate check-ins for the same appointment?
> **Viva Answer:** In `QueueService.checkInAtDesk()`, when an appointment booking reference is submitted, the backend verifies if `appointment.getStatus() == AppointmentStatus.CHECKED_IN`. If already checked in, the backend throws an `IllegalStateException` and returns **HTTP 409 Conflict**, preventing multiple queue tokens from being generated.

### 3. How does the system calculate dynamic queue position and wait time?
> **Viva Answer:**
> - **People Ahead:** Count of all tokens at that desk with status `WAITING` created before (`createdAt < token.createdAt`) the citizen's token (FIFO order).
> - **Estimated Wait Time:** Calculated dynamically as `(peopleAhead + 1) * averageServiceMinutes` (approx 8–10 minutes).
> - When staff calls next citizen, previous token transitions to `COMPLETED`, next becomes `SERVING`, and everyone behind moves up automatically.

### 4. How are passwords secured?
> **Viva Answer:** We use Spring Security's `BCryptPasswordEncoder`. BCrypt uses a salted, adaptive one-way hashing function with a configurable work factor. Plain text passwords are never persisted in the database.
