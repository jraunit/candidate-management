# Candidate Management API

A REST API built using Java and Spring Boot to manage candidate
information. It supports CRUD operations, keyword-based searching,
multiple filters and pagination.

## Technology Stack

- Java 17
- Spring Boot
- Spring Data JPA
- Hibernate
- H2 Database
- JUnit 5 and MockMvc
- Maven

## Prerequisites

- Java 17 or higher
- Maven 3.9+
- Internet connection for downloading Maven dependencies

No external database or Docker setup is required.

## Running the Application

Open the project in IntelliJ IDEA as a Maven project or run the
following command from the project directory:

```bash
mvn spring-boot:run
```

Alternatively, build and run the JAR file:

```bash
mvn clean package
java -jar target/candidate-management-1.0.0.jar
```

The application is available at:

http://localhost:8080

## Database

The application uses a file-based H2 database. Candidate data is
stored in the `data/` directory and persists across application restarts.

The database can be accessed through the H2 Console:

http://localhost:8080/h2-console

Connection details:

| Field | Value |
|---|---|
| JDBC URL | jdbc:h2:file:./data/candidates |
| Username | sa |
| Password | Leave empty |

## API Endpoints

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| POST | /api/candidates | Create a candidate | 201 |
| GET | /api/candidates/{id} | Get candidate by ID | 200 |
| GET | /api/candidates | View, search and filter candidates | 200 |
| PUT | /api/candidates/{id} | Update candidate | 200 |
| DELETE | /api/candidates/{id} | Delete candidate | 204 |

### Create Candidate

POST /api/candidates

Sample request body:

```json
{
    "fullName": "Rahul Sharma",
    "email": "rahul@example.com",
    "phone": "+91 9876543210",
    "location": "Noida",
    "skills": "Java, Spring Boot, MySQL",
    "experienceYears": 2,
    "status": "APPLIED"
}
```

The candidate ID is generated automatically.

The email address must be valid and unique. All fields except
the phone number are mandatory.

Supported candidate statuses:

- APPLIED
- SCREENING
- INTERVIEW
- HIRED
- REJECTED

## Search and Filtering

The application supports keyword searching and multiple optional filters.

| Parameter | Description |
|---|---|
| q | Search by name, email or skills |
| location | Filter by location |
| skill | Filter by skill |
| status | Filter by candidate status |
| minExperience | Minimum years of experience |
| maxExperience | Maximum years of experience |
| page | Page number, starting from 0 |
| size | Number of records per page |

### Examples

Search by keyword:

```http
GET /api/candidates?q=Rahul
```

Filter by location:

```http
GET /api/candidates?location=Noida
```

Apply multiple filters:

```http
GET /api/candidates?location=Noida&skill=Java&minExperience=2
```

Pagination:

```http
GET /api/candidates?page=0&size=10
```

All filters are optional and are combined using AND conditions.
Keyword searching checks the candidate's name, email or skills.

The search is case-insensitive. Results are sorted by candidate ID
in ascending order.

The default page size is 20, and the maximum allowed page size is 100.

## Validation and Error Handling

Input validation is handled using Bean Validation.
A global exception handler is used for custom application exceptions.

| HTTP Status | Description |
|---|---|
| 400 | Invalid input or request parameters |
| 404 | Candidate not found |
| 409 | Duplicate email or database constraint conflict |
| 500 | Unexpected server error |

Custom errors include a message, HTTP status, timestamp and request
path. Request body validation errors also include field-level details.
Other framework errors use Spring's default error handling.

## Project Structure

```text
src/
├── main/
│   ├── java/com/example/candidates/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── model/
│   │   ├── dto/
│   │   └── exception/
│   └── resources/
│       └── application.properties
└── test/
    ├── java/
    └── resources/

docs/
├── DESIGN.md
└── AI_USAGE.md
```

## Automated Testing

Integration tests are implemented using JUnit 5 and MockMvc.

The test cases cover:

- Candidate CRUD operations
- Keyword searching
- Multiple criteria filtering
- Pagination
- Duplicate email validation
- Invalid and missing request fields
- Malformed JSON and invalid enum values
- Invalid pagination and experience ranges
- Missing candidate handling
- SQL wildcard handling

Run the tests using:

```bash
mvn clean test
```

All 10 integration tests passed during local testing.

A separate in-memory H2 database is used for testing so that the
actual application data remains unaffected.

## Limitations and Future Improvements

- Add authentication and role-based authorization.
- Use PostgreSQL or MySQL for production environments.
- Add appropriate database indexes based on query performance.
- Improve search performance for larger datasets.
- Store skills in a structured format for exact skill-based filtering.
- Add optimistic locking for concurrent updates.

The application is intended for local development and testing.
The H2 Console should be disabled and proper security controls
should be added before exposing the application publicly.

## Additional Documentation

- [Technical Design and Scalability](docs/DESIGN.md)
- [AI-Assisted Development Process](docs/AI_USAGE.md)