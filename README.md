# OPD Token Allocation Engine

A comprehensive token allocation system for hospital Outpatient Department (OPD) that supports elastic capacity management with dynamic reallocation and prioritization.

## Overview

This system manages token allocation for hospital OPD operations, handling multiple token sources, dynamic capacity management, cancellations, no-shows, and emergency insertions. Built with Spring Boot and Spring JPA.

## Features

- **Fixed Time Slot Management**: Doctors operate in fixed time slots (e.g., 9-10, 10-11) with maximum capacity per slot
- **Multiple Token Sources**: Supports Online Booking, Walk-in, Paid Priority, and Follow-up patients
- **Dynamic Reallocation**: Automatically reallocates tokens when conditions change
- **Prioritization System**: Intelligent prioritization between different token sources
- **Edge Case Handling**: Handles cancellations, no-shows, and emergency insertions
- **Hard Limits Enforcement**: Enforces per-slot capacity limits
- **RESTful API**: Complete REST API for all operations

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **H2 Database** (In-memory, can be switched to PostgreSQL/MySQL)
- **Maven**

## Project Structure

```
src/main/java/com/hospital/opd/
├── model/              # Entity models (Doctor, TimeSlot, Token, Patient)
├── repository/         # JPA repositories
├── service/            # Business logic and token allocation algorithm
├── controller/         # REST API controllers
├── dto/                # Data Transfer Objects
├── exception/          # Exception handling
└── simulation/         # OPD day simulation

```

## API Endpoints

### Doctor Management

- `POST /api/doctors` - Create a new doctor
- `GET /api/doctors` - Get all active doctors
- `GET /api/doctors/{id}` - Get doctor by ID

### Patient Management

- `POST /api/patients` - Create or get existing patient
- `GET /api/patients` - Get all patients
- `GET /api/patients/{id}` - Get patient by ID

### Time Slot Management

- `POST /api/time-slots` - Create a time slot
- `GET /api/time-slots/doctor/{doctorId}?date={date}` - Get slots by doctor and date
- `GET /api/time-slots/date/{date}` - Get all slots for a date
- `GET /api/time-slots/{id}` - Get slot by ID

### Token Allocation

- `POST /api/tokens/allocate` - Allocate a new token
- `GET /api/tokens/slot/{slotId}` - Get all tokens for a slot
- `GET /api/tokens/{tokenNumber}` - Get token by token number
- `POST /api/tokens/cancel` - Cancel a token
- `POST /api/tokens/no-show/{tokenNumber}` - Mark token as no-show

### Simulation

- `POST /api/simulation/run` - Run OPD day simulation

## Token Allocation Algorithm

### Core Algorithm Design

The token allocation algorithm implements the following logic:

1. **Slot Validation**: Checks if the requested time slot exists and is active
2. **Capacity Check**: Verifies if the slot has available capacity
3. **Priority Calculation**: Calculates priority score based on source and patient type
4. **Allocation Strategy**:
   - If slot has capacity: Allocate directly
   - If slot is full and not emergency: Find alternative slot
   - If slot is full and emergency: Reallocate lowest priority token
5. **Sequence Assignment**: Assigns sequence number based on allocation order

### Prioritization Logic

The system uses a priority scoring mechanism where **higher scores = higher priority**:

| Source | Base Score | Notes |
|--------|-----------|-------|
| Emergency | 1000 | Highest priority, can trigger reallocation |
| Paid Priority | 500 | Premium patients |
| Follow-up | 300 | Returning patients |
| Online Booking | 200 | Pre-booked appointments |
| Walk-in | 100 | Lowest priority |

**Additional Bonuses:**
- Priority patients (marked as priority): +50 points
- Emergency flag: Sets score to 1000 regardless of source

**Priority Order (Highest to Lowest):**
1. Emergency cases
2. Paid Priority patients
3. Follow-up patients
4. Online Booking
5. Walk-in patients

### Dynamic Reallocation

The system handles reallocation in the following scenarios:

#### 1. Emergency Insertion in Full Slot
- When an emergency token is requested for a full slot:
  - Find the lowest priority token in that slot
  - Attempt to move it to an alternative slot for the same doctor
  - If alternative slot found: Move token and allocate emergency
  - If no alternative: Emergency may need to wait (logged as warning)

#### 2. Cancellation
- When a token is cancelled:
  - Mark token as CANCELLED
  - Decrease slot capacity counter
  - Trigger reallocation check (for future waitlist implementation)

#### 3. No-Show
- When a patient doesn't show up:
  - Mark token as NO_SHOW
  - Decrease slot capacity counter
  - Free up slot for potential reallocation

### Hard Limits Enforcement

- Each time slot has a `maxCapacity` field that defines the hard limit
- The system tracks `currentAllocated` tokens per slot
- Allocation is blocked when `currentAllocated >= maxCapacity` (unless emergency)
- Capacity is automatically updated on allocation, cancellation, and no-show

## Edge Cases Handling

### 1. Full Slot Scenario
**Scenario**: All slots for a doctor are full
**Handling**: 
- System throws `IllegalStateException` with message indicating no available slots
- API returns HTTP 409 (Conflict) status
- Alternative: Could implement waitlist mechanism

### 2. Emergency in Full Slot
**Scenario**: Emergency token requested when slot is full
**Handling**:
- System identifies lowest priority token in the slot
- Attempts to move it to alternative slot
- If successful, emergency token is allocated
- If no alternative available, logs warning (could implement queue system)

### 3. Cancellation of Completed Token
**Scenario**: Attempt to cancel a token that's already completed
**Handling**:
- System throws `IllegalStateException`
- API returns HTTP 400 (Bad Request)
- Prevents invalid state transitions

### 4. Duplicate Token Allocation
**Scenario**: Same patient tries to get multiple tokens for same slot
**Handling**:
- Currently allowed (business logic decision)
- Could add validation to prevent if needed

### 5. Invalid Time Slot
**Scenario**: Request for non-existent time slot
**Handling**:
- System throws `IllegalArgumentException`
- API returns HTTP 400 (Bad Request)
- Clear error message returned

### 6. Patient Not Found
**Scenario**: Token allocation for non-existent patient
**Handling**:
- System throws `IllegalArgumentException`
- API returns HTTP 400 (Bad Request)

### 7. Concurrent Allocations
**Scenario**: Multiple requests for same slot simultaneously
**Handling**:
- Database transactions ensure atomicity
- `@Transactional` annotation prevents race conditions
- Sequence numbers assigned atomically

## Failure Handling

### Database Failures
- Spring Data JPA handles connection issues
- Transactions rollback on failure
- Errors logged with stack traces

### Validation Failures
- `@Valid` annotations on request DTOs
- `GlobalExceptionHandler` catches validation errors
- Returns detailed field-level error messages

### Business Logic Failures
- Custom exceptions for business rule violations
- Meaningful error messages returned to client
- Appropriate HTTP status codes (400, 409, 404, 500)

### Error Response Format
```json
{
  "error": "Error message description"
}
```

For validation errors:
```json
{
  "fieldName": "Field-specific error message"
}
```

## Data Schema

### Doctor
- `id`: Primary key
- `name`: Doctor name
- `specialization`: Medical specialization
- `department`: Department name
- `isActive`: Active status flag

### TimeSlot
- `id`: Primary key
- `doctor`: Foreign key to Doctor
- `date`: Slot date
- `startTime`: Slot start time
- `endTime`: Slot end time
- `maxCapacity`: Maximum tokens allowed
- `currentAllocated`: Currently allocated tokens
- `isActive`: Active status flag

### Patient
- `id`: Primary key
- `name`: Patient name
- `phoneNumber`: Unique phone number
- `email`: Email address
- `age`: Patient age
- `address`: Address
- `isPriority`: Priority patient flag

### Token
- `id`: Primary key
- `tokenNumber`: Unique token identifier (format: T-{doctorId}-{slotId}-{sequence})
- `patient`: Foreign key to Patient
- `timeSlot`: Foreign key to TimeSlot
- `source`: Token source (enum)
- `status`: Token status (enum)
- `sequenceNumber`: Position in queue
- `createdAt`: Creation timestamp
- `servedAt`: Service timestamp
- `cancelledAt`: Cancellation timestamp
- `cancellationReason`: Reason for cancellation
- `isEmergency`: Emergency flag
- `priorityScore`: Calculated priority score

## Running the Application

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Build and Run
```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Run with simulation (optional)
mvn spring-boot:run -Dsimulate.opd.day=true
```

### Access Points
- Application: http://localhost:8080
- H2 Console: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:opd_db`
  - Username: `sa`
  - Password: (empty)

## Running the Simulation

### Via API
```bash
curl -X POST http://localhost:8080/api/simulation/run
```

### Via Command Line
Set system property when running:
```bash
mvn spring-boot:run -Dsimulate.opd.day=true
```

### Simulation Scenarios
The simulation demonstrates:
1. **Normal Allocation**: Allocating tokens from different sources
2. **Full Slot**: Attempting to fill a slot beyond capacity
3. **Emergency Insertion**: Emergency token in a full slot
4. **Cancellations**: Token cancellation and capacity release
5. **No-Shows**: Marking tokens as no-show

## Example API Usage

### Create a Doctor
```bash
curl -X POST http://localhost:8080/api/doctors \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Dr. John Doe",
    "specialization": "Cardiology",
    "department": "Cardiology"
  }'
```

### Create a Patient
```bash
curl -X POST http://localhost:8080/api/patients \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jane Smith",
    "phoneNumber": "9876543210",
    "email": "jane@example.com",
    "age": 35,
    "isPriority": false
  }'
```

### Create a Time Slot
```bash
curl -X POST http://localhost:8080/api/time-slots \
  -H "Content-Type: application/json" \
  -d '{
    "doctorId": 1,
    "date": "2024-01-15",
    "startTime": "09:00:00",
    "endTime": "10:00:00",
    "maxCapacity": 5
  }'
```

### Allocate a Token
```bash
curl -X POST http://localhost:8080/api/tokens/allocate \
  -H "Content-Type: application/json" \
  -d '{
    "patientId": 1,
    "doctorId": 1,
    "date": "2024-01-15",
    "startTime": "09:00:00",
    "endTime": "10:00:00",
    "source": "ONLINE_BOOKING",
    "isEmergency": false
  }'
```

### Cancel a Token
```bash
curl -X POST http://localhost:8080/api/tokens/cancel \
  -H "Content-Type: application/json" \
  -d '{
    "tokenNumber": "T-1-1-001",
    "reason": "Patient requested cancellation"
  }'
```

## Testing

### Unit Tests
```bash
mvn test
```

### Integration Tests
The simulation serves as an integration test demonstrating:
- End-to-end token allocation flow
- Multiple doctors and time slots
- Various token sources
- Edge cases (full slots, emergencies, cancellations)

## Future Enhancements

1. **Waitlist System**: Queue patients when all slots are full
2. **Notification System**: SMS/Email notifications for token allocation
3. **Analytics Dashboard**: Token allocation statistics and reports
4. **Multi-day Booking**: Support for booking multiple days in advance
5. **Slot Optimization**: AI-based slot capacity optimization
6. **Real-time Updates**: WebSocket support for real-time token status
7. **Payment Integration**: Handle paid priority payments
8. **Audit Logging**: Comprehensive audit trail for all operations

## License

This project is created for educational/assignment purposes.

## Author

OPD Token Allocation Engine - Assignment Implementation



