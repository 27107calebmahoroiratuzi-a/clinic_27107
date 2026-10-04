# Clinic Management System — Setup & Run Guide

This project is a Spring Boot REST API for managing clinic operations, including Offices, Doctors, Patients, Appointments, and Specializations.

---

## 1. Prerequisites

Make sure the following are installed and running on your system:
- **Java 21** (`openjdk version "21.x"`):
  Verify with:
  ```bash
  java -version
  ```
- **PostgreSQL**:
  Verify your PostgreSQL cluster is active:
  ```bash
  pg_isready -h localhost -p 5433
  ```

---

## 2. Database Configuration

The application is configured to connect to PostgreSQL with the following settings in `src/main/resources/application.properties`:

- **Host**: `localhost`
- **Port**: `5433` *(Note: your local PostgreSQL 16 cluster runs on port 5433)*
- **Database Name**: `clinic`
- **Username**: `postgres`
- **Password**: `12004`

### Ensuring the Database Exists:
If the `clinic` database is not created yet, create it using:
```bash
PGPASSWORD=12004 psql -U postgres -h localhost -p 5433 -d postgres -c "CREATE DATABASE clinic;"
```

---

## 3. How to Run the Application

### Option A: From the Terminal (Recommended)

1. Open your terminal and navigate to the `clinic` project folder:
   ```bash
   cd /media/mahoro-caleb/GODZILLA/clinic1/clinic
   ```

2. Compile and run using the Maven Wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```

3. When successful, you will see output ending with:
   ```text
   Tomcat started on port 8080 (http) with context path '/'
   Started ClinicApplication in ... seconds
   ```

---

### Option B: From VS Code

1. In the file explorer, navigate to:
   `clinic/src/main/java/kigali/clinic/rw/ClinicApplication.java`
2. Click the **Run** code lens directly above `public static void main(...)` (or press `F5`).

---

## 4. API Endpoints Reference

Base URL: `http://localhost:8080`

### 🩺 Doctor API (`/api/doctor`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/doctor/save` | Create a new Doctor |
| `GET` | `/api/doctor/all` | Get all Doctors |
| `GET` | `/api/doctor/{id}` | Get Doctor by UUID |
| `PUT` | `/api/doctor/update/{id}` | Update Doctor |
| `DELETE` | `/api/doctor/delete/{id}` | Delete Doctor |
| `POST` | `/api/doctor/{doctorId}/specialization/{specializationId}` | Link a Specialization to a Doctor |
| `DELETE` | `/api/doctor/{doctorId}/specialization/{specializationId}` | Unlink a Specialization from a Doctor |
| `GET` | `/api/doctor/{doctorId}/specializations` | List a Doctor's Specializations |

#### Example: Create Doctor
```bash
curl -X POST http://localhost:8080/api/doctor/save \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "dateOfBirth": "1982-06-15"
  }'
```

Doctors can be linked to existing specializations by including their UUIDs:
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "specializations": [
    { "id": "<SPECIALIZATION_UUID>" }
  ]
}
```

### 🩻 Specialization API (`/api/specialization`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/specialization/save` | Create a specialization |
| `GET` | `/api/specialization/all` | Get all specializations |
| `GET` | `/api/specialization/{id}` | Get specialization by UUID |
| `PUT` | `/api/specialization/update/{id}` | Update specialization and its doctors |
| `DELETE` | `/api/specialization/delete/{id}` | Delete specialization |
| `GET` | `/api/specialization/{id}/doctors` | List doctors having this specialization |

To create a specialization and assign existing doctors, send their UUIDs:
```bash
curl -X POST http://localhost:8080/api/specialization/save \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Cardiology",
    "doctors": [
      { "id": "<DOCTOR_UUID>" }
    ]
  }'
```

You can assign more than one doctor to a specialization, and a doctor can be included in more than one specialization. Send `"doctors": []` in an update to remove all doctor links. Omit `doctors` during an update to leave existing links unchanged.

#### Existing database migration

The earlier relationship mapping created foreign keys on the wrong join-table columns. For an existing database, stop the application and run the included migration once before restarting:

```bash
psql -h localhost -p 5433 -U postgres -d clinic \
  -f src/main/resources/db/migration/V1__correct_doctor_specialization_foreign_keys.sql
```

The script only removes the old, incorrectly directed foreign-key constraints. Hibernate creates the correctly directed constraints when the application starts again.

---

### 🏥 Patient API (`/api/patient`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/patient/save` | Create a new Patient |
| `GET` | `/api/patient/all` | Get all Patients |
| `GET` | `/api/patient/{id}` | Get Patient by UUID |
| `PUT` | `/api/patient/update/{id}` | Update Patient |
| `DELETE` | `/api/patient/delete/{id}` | Delete Patient |

#### Example: Create Patient
```bash
curl -X POST http://localhost:8080/api/patient/save \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jane",
    "lastName": "Smith",
    "dateOfBirth": "1995-11-20"
  }'
```

---

### 🚪 Office API (`/api/office`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/office/save` | Create a new Office |
| `GET` | `/api/office/all` | Get all Offices |
| `GET` | `/api/office/{id}` | Get Office by UUID |
| `PUT` | `/api/office/update/{id}` | Update Office |
| `DELETE` | `/api/office/delete/{id}` | Delete Office by UUID |
| `DELETE` | `/api/office/delete/number/{officeNumber}` | Delete Office by office number |

#### Example: Create Office
```bash
curl -X POST http://localhost:8080/api/office/save \
  -H "Content-Type: application/json" \
  -d '{
    "name": "General Consultation Room",
    "officeNumber": 101
  }'
```

### 📅 Appointment API (`/api/appointment`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/appointment/save` | Book a new Appointment |
| `GET` | `/api/appointment/all` | Get all Appointments |
| `GET` | `/api/appointment/{id}` | Get Appointment by UUID |
| `GET` | `/api/appointment/doctor/{doctorId}` | Get Appointments for a Doctor |
| `GET` | `/api/appointment/patient/{patientId}` | Get Appointments for a Patient |
| `PUT` | `/api/appointment/update/{id}` | Update Appointment details |
| `PUT` | `/api/appointment/cancel/{id}` | Cancel Appointment |
| `DELETE` | `/api/appointment/delete/{id}` | Delete Appointment |

#### Example: Book Appointment
```bash
curl -X POST http://localhost:8080/api/appointment/save \
  -H "Content-Type: application/json" \
  -d '{
    "appointmentDate": "2026-10-10",
    "reason": "General Checkup",
    "status": "SCHEDULED",
    "doctor": { "id": "<DOCTOR_UUID>" },
    "patient": { "id": "<PATIENT_UUID>" }
  }'
```

---

### 🔎 Query API — Exercise 4 (`/api/query/appointment`, temporary)

| Method | Endpoint | Query |
| :--- | :--- | :--- |
| `GET` | `/doctor/{doctorId}/pending` | Derived: a doctor's PENDING appointments ordered by date |
| `GET` | `/overdue` | JPQL: PENDING appointments whose date has passed, as a DTO |
| `GET` | `/count-per-doctor` | Aggregate: appointments per doctor, busiest first |
| `GET` | `/specialization/{name}` | JOIN: appointments of doctors having a specialization |
| `GET` | `/doctor/{doctorId}/page?page=1&size=10` | Pagination: a doctor's appointments sorted by date (`page` is 1-based) |

The same queries are tested in `src/test/java/kigali/clinic/rw/repository/AppointmentRepositoryQueryTest.java` (`./mvnw test`). Adding the `PENDING` status needs `src/main/resources/db/migration/V2__allow_pending_appointment_status.sql` run once on an existing database.

---

## 5. Common Issues & Troubleshooting

- **`Unable to determine Dialect without JDBC metadata`**:
  - PostgreSQL is either not running or running on a different port.
  - Verify PostgreSQL is running on port `5433` and that database `clinic` exists.
- **`Fatal error compiling: error: release version 23 not supported`**:
  - Your system has Java 21 installed. `pom.xml` has been set to `<java.version>21</java.version>`.
- **`Port 8080 already in use`**:
  - Check what is running on port 8080: `lsof -i :8080`
  - Stop the running process or change `server.port=8081` in `application.properties`.
# clinic_27107
