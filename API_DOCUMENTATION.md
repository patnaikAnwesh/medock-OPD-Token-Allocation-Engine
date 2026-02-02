# API Documentation

## Base URL
```
http://localhost:8080/api
```

## Authentication
Currently, the API does not require authentication. In production, implement JWT or OAuth2.

---

## Doctor Endpoints

### Create Doctor
**POST** `/doctors`

**Request Body:**
```json
{
  "name": "Dr. John Doe",
  "specialization": "Cardiology",
  "department": "Cardiology"
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "name": "Dr. John Doe",
  "specialization": "Cardiology",
  "department": "Cardiology",
  "isActive": true
}
```

### Get All Doctors
**GET** `/doctors`

**Response:** `200 OK`
```json
[
  {
    "id": 1,
    "name": "Dr. John Doe",
    "specialization": "Cardiology",
    "department": "Cardiology",
    "isActive": true
  }
]
```

### Get Doctor by ID
**GET** `/doctors/{id}`

**Response:** `200 OK`
```json
{
  "id": 1,
  "name": "Dr. John Doe",
  "specialization": "Cardiology",
  "department": "Cardiology",
  "isActive": true
}
```

**Error:** `404 Not Found` if doctor doesn't exist

---

## Patient Endpoints

### Create or Get Patient
**POST** `/patients`

**Request Body:**
```json
{
  "name": "Jane Smith",
  "phoneNumber": "9876543210",
  "email": "jane@example.com",
  "age": 35,
  "address": "123 Main St",
  "isPriority": false
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "name": "Jane Smith",
  "phoneNumber": "9876543210",
  "email": "jane@example.com",
  "age": 35,
  "address": "123 Main St",
  "isPriority": false
}
```

**Note:** If patient with same phone number exists, returns existing patient.

### Get All Patients
**GET** `/patients`

**Response:** `200 OK`
```json
[
  {
    "id": 1,
    "name": "Jane Smith",
    "phoneNumber": "9876543210",
    "email": "jane@example.com",
    "age": 35,
    "isPriority": false
  }
]
```

### Get Patient by ID
**GET** `/patients/{id}`

**Response:** `200 OK`
```json
{
  "id": 1,
  "name": "Jane Smith",
  "phoneNumber": "9876543210",
  "email": "jane@example.com",
  "age": 35,
  "isPriority": false
}
```

---

## Time Slot Endpoints

### Create Time Slot
**POST** `/time-slots`

**Request Body:**
```json
{
  "doctorId": 1,
  "date": "2024-01-15",
  "startTime": "09:00:00",
  "endTime": "10:00:00",
  "maxCapacity": 5
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "doctor": {
    "id": 1,
    "name": "Dr. John Doe"
  },
  "date": "2024-01-15",
  "startTime": "09:00:00",
  "endTime": "10:00:00",
  "maxCapacity": 5,
  "currentAllocated": 0,
  "isActive": true
}
```

### Get Time Slots by Doctor
**GET** `/time-slots/doctor/{doctorId}?date=2024-01-15`

**Response:** `200 OK`
```json
[
  {
    "id": 1,
    "date": "2024-01-15",
    "startTime": "09:00:00",
    "endTime": "10:00:00",
    "maxCapacity": 5,
    "currentAllocated": 2
  }
]
```

### Get All Time Slots by Date
**GET** `/time-slots/date/2024-01-15`

**Response:** `200 OK`
```json
[
  {
    "id": 1,
    "doctor": {
      "id": 1,
      "name": "Dr. John Doe"
    },
    "date": "2024-01-15",
    "startTime": "09:00:00",
    "endTime": "10:00:00",
    "maxCapacity": 5,
    "currentAllocated": 2
  }
]
```

### Get Time Slot by ID
**GET** `/time-slots/{id}`

**Response:** `200 OK`
```json
{
  "id": 1,
  "date": "2024-01-15",
  "startTime": "09:00:00",
  "endTime": "10:00:00",
  "maxCapacity": 5,
  "currentAllocated": 2
}
```

---

## Token Endpoints

### Allocate Token
**POST** `/tokens/allocate`

**Request Body:**
```json
{
  "patientId": 1,
  "doctorId": 1,
  "date": "2024-01-15",
  "startTime": "09:00:00",
  "endTime": "10:00:00",
  "source": "ONLINE_BOOKING",
  "isEmergency": false
}
```

**Token Source Values:**
- `ONLINE_BOOKING`
- `WALK_IN`
- `PAID_PRIORITY`
- `FOLLOW_UP`

**Response:** `201 Created`
```json
{
  "tokenId": 1,
  "tokenNumber": "T-1-1-001",
  "patientId": 1,
  "patientName": "Jane Smith",
  "doctorId": 1,
  "doctorName": "Dr. John Doe",
  "timeSlotId": 1,
  "slotStartTime": "09:00:00",
  "slotEndTime": "10:00:00",
  "source": "ONLINE_BOOKING",
  "status": "PENDING",
  "sequenceNumber": 1,
  "createdAt": "2024-01-15T08:30:00",
  "isEmergency": false,
  "message": "Token allocated successfully"
}
```

**Error Responses:**
- `400 Bad Request`: Invalid request (missing fields, invalid data)
- `409 Conflict`: Slot is full and no alternatives available

**Alternative Slot Response:**
When original slot is full but alternative found:
```json
{
  "tokenId": 2,
  "tokenNumber": "T-1-2-001",
  "message": "Original slot full. Allocated to alternative slot: 10:00-11:00"
}
```

### Get Tokens by Slot
**GET** `/tokens/slot/{slotId}`

**Response:** `200 OK`
```json
[
  {
    "tokenId": 1,
    "tokenNumber": "T-1-1-001",
    "patientName": "Jane Smith",
    "sequenceNumber": 1,
    "status": "PENDING",
    "source": "ONLINE_BOOKING"
  }
]
```

### Get Token by Number
**GET** `/tokens/{tokenNumber}`

**Response:** `200 OK`
```json
{
  "tokenId": 1,
  "tokenNumber": "T-1-1-001",
  "patientName": "Jane Smith",
  "doctorName": "Dr. John Doe",
  "slotStartTime": "09:00:00",
  "slotEndTime": "10:00:00",
  "status": "PENDING",
  "sequenceNumber": 1
}
```

**Error:** `404 Not Found` if token doesn't exist

### Cancel Token
**POST** `/tokens/cancel`

**Request Body:**
```json
{
  "tokenNumber": "T-1-1-001",
  "reason": "Patient requested cancellation"
}
```

**Response:** `200 OK`
```json
{
  "message": "Token cancelled successfully"
}
```

**Error Responses:**
- `400 Bad Request`: Token already cancelled or completed
- `404 Not Found`: Token not found

### Mark No-Show
**POST** `/tokens/no-show/{tokenNumber}`

**Response:** `200 OK`
```json
{
  "message": "Token marked as no-show"
}
```

**Error Responses:**
- `400 Bad Request`: Token not in PENDING status
- `404 Not Found`: Token not found

---

## Simulation Endpoint

### Run Simulation
**POST** `/simulation/run`

**Response:** `200 OK`
```json
{
  "message": "Simulation completed successfully"
}
```

**Error:** `500 Internal Server Error` if simulation fails

---

## Error Response Format

### Validation Error
**Status:** `400 Bad Request`
```json
{
  "patientId": "Patient ID is required",
  "doctorId": "Doctor ID is required"
}
```

### Business Logic Error
**Status:** `400 Bad Request` or `409 Conflict`
```json
{
  "error": "No available slots for doctor 1 on 2024-01-15. All slots are full."
}
```

### Not Found Error
**Status:** `404 Not Found`
```json
{
  "error": "Token not found"
}
```

---

## Token Number Format

Token numbers follow the pattern:
```
T-{doctorId}-{slotId}-{sequenceNumber}
```

Example: `T-1-1-001`
- Doctor ID: 1
- Slot ID: 1
- Sequence: 001

---

## Date and Time Formats

- **Date**: `YYYY-MM-DD` (e.g., `2024-01-15`)
- **Time**: `HH:mm:ss` (e.g., `09:00:00`)

---

## Status Codes Summary

| Code | Meaning | Usage |
|------|---------|-------|
| 200 | OK | Successful GET, PUT, DELETE |
| 201 | Created | Successful POST (resource created) |
| 400 | Bad Request | Validation errors, invalid input |
| 404 | Not Found | Resource doesn't exist |
| 409 | Conflict | Business rule violation (e.g., slot full) |
| 500 | Internal Server Error | Server-side errors |



