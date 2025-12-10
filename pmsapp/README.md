# PMS - Project Management System

## Project Structure

```
pmsapp/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── recruitcrm/
│   │   │           └── pms/
│   │   │               ├── controller/     # REST Controllers
│   │   │               ├── service/        # Business Logic
│   │   │               ├── repository/     # Data Access Layer
│   │   │               ├── model/          # Entity Classes
│   │   │               ├── dto/            # Data Transfer Objects
│   │   │               ├── config/         # Configuration Classes
│   │   │               ├── exception/      # Custom Exceptions
│   │   │               └── PmsApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
│           └── com/
│               └── recruitcrm/
│                   └── pms/
├── pom.xml
└── .gitignore
```

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Running the Application

1. Build: `mvn clean install -DskipTests`
2. Run: `mvn spring-boot:run`
3. Access H2 Console: `http://localhost:8080/h2-console`

### API Endpoints

#### Get Employees with Filters
```
GET /api/v1/employees
Query Parameters:
- performanceScore (optional): Minimum performance score (0-10)
- reviewDate (optional): Review date for performance filter (ISO format: YYYY-MM-DD)
- departments (optional): List of department names
- projects (optional): List of project names
- page (optional): Page number (default: 0)
- size (optional): Page size (default: 20, max: 100)
```

#### Get Employee Details
```
GET /api/v1/employees/{id}
Path Parameters:
- id: Employee ID
```

## Tech Stack
- Spring Boot 3.4.5
- Spring Data JPA
- H2 Database (In-memory)
- Lombok
- SpringDoc OpenAPI (Swagger)
- Maven

## Database Schema

The application uses an in-memory H2 database with the following entities:
- Employee
- Department
- Project
- PerformanceReview
- EmployeeProject (Junction table)

Sample data is automatically loaded from `src/main/resources/data.sql`
