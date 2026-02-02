# Quick Start Guide

## Prerequisites
- Java 17 or higher
- Maven 3.6+

## Steps to Run

### 1. Build the Project
```bash
mvn clean install
```

### 2. Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 3. Run the Simulation (Optional)
```bash
# Via API (after starting the application)
curl -X POST http://localhost:8080/api/simulation/run

# Or via command line
mvn spring-boot:run -Dsimulate.opd.day=true
```

## Quick Test

### 1. Create a Doctor
```bash
curl -X POST http://localhost:8080/api/doctors \
  -H "Content-Type: application/json" \
  -d '{"name":"Dr. John Doe","specialization":"Cardiology","department":"Cardiology"}'
```

### 2. Create a Patient
```bash
curl -X POST http://localhost:8080/api/patients \
  -H "Content-Type: application/json" \
  -d '{"name":"Jane Smith","phoneNumber":"9876543210","email":"jane@example.com","age":35}'
```

### 3. Create a Time Slot
```bash
curl -X POST http://localhost:8080/api/time-slots \
  -H "Content-Type: application/json" \
  -d '{"doctorId":1,"date":"2024-01-15","startTime":"09:00:00","endTime":"10:00:00","maxCapacity":5}'
```

### 4. Allocate a Token
```bash
curl -X POST http://localhost:8080/api/tokens/allocate \
  -H "Content-Type: application/json" \
  -d '{"patientId":1,"doctorId":1,"date":"2024-01-15","startTime":"09:00:00","endTime":"10:00:00","source":"ONLINE_BOOKING","isEmergency":false}'
```

## Access H2 Console

1. Navigate to: http://localhost:8080/h2-console
2. JDBC URL: `jdbc:h2:mem:opd_db`
3. Username: `sa`
4. Password: (leave empty)
5. Click Connect

## API Documentation

See `API_DOCUMENTATION.md` for complete API reference.

## Full Documentation

See `README.md` for comprehensive documentation including:
- Algorithm design
- Prioritization logic
- Edge cases handling
- Failure handling



