# Technical Design

## 1. Architecture

The application follows a layered architecture using Spring Boot.
A monolithic application was chosen because the current requirements
are small and do not require multiple services.

Request flow:

Client -> Controller -> Service -> Repository -> Database

### Controller Layer

Handles HTTP requests, validates input and returns appropriate
HTTP responses.

### Service Layer

Contains business logic such as candidate creation, updates,
email normalization, duplicate email checks and transaction management.

### Repository Layer

Uses Spring Data JPA for database operations and JPA Specifications
for dynamic searching and filtering.

### Model Layer

Represents the candidate entity and its database structure.

### DTO Layer

Separates API request and response objects from database entities.

### Exception Handling

Provides centralized handling of application exceptions and
request validation errors.

## 2. Database Design

The application uses a file-based H2 database to store candidate
information. H2 was selected to simplify setup and avoid the need
for a separate database installation.

The candidate table contains the following fields:

| Field | Data Type | Description |
|---|---|---|
| id | Long | Auto-generated primary key |
| fullName | String | Candidate name |
| email | String | Unique email address |
| phone | String | Optional phone number |
| location | String | Candidate location |
| skills | String | Candidate skills |
| experienceYears | Integer | Years of experience |
| status | Enum | Recruitment status |

Email addresses are converted to lowercase before saving.
A database-level unique constraint prevents duplicate email
entries, including duplicate inserts from concurrent requests.

The candidate status is stored as a string instead of an integer
to make the stored values easier to understand.

Explicit indexes on filtering fields have not been added at this
stage. They can be introduced based on actual query performance
as the number of records grows.

## 3. Search and Filtering

JPA Specifications are used to build dynamic queries based on the
parameters provided by the user.

This avoids creating separate repository methods for every possible
combination of search filters.

The search functionality supports:

- Keyword searching by name, email or skills
- Location filtering
- Skill filtering
- Candidate status filtering
- Minimum and maximum experience filtering

Multiple filters are combined using AND conditions.

Keyword searching uses OR conditions across the supported fields.

Searches are case-insensitive, and SQL wildcard characters provided
by the user are treated as literal characters.

Filtering is performed directly in the database instead of loading
all candidates into application memory.

## 4. Pagination

Pagination is implemented using Spring Data JPA's PageRequest.

Instead of returning all matching records in a single response,
the application returns a limited number of records per page.

- Default page size: 20
- Maximum page size: 100
- Sorting: Candidate ID in ascending order

The response includes the current page, page size, total matching
records and total pages.

This helps reduce unnecessary data transfer and memory usage.

## 5. Validation and Exception Handling

Bean Validation is used to validate incoming request data.

The service layer handles business-specific validations such as
duplicate emails and invalid experience ranges.

A GlobalExceptionHandler is used to handle custom exceptions and
provide meaningful HTTP responses.

Common error scenarios include:

- Invalid request data
- Candidate not found
- Duplicate email
- Invalid filters
- Database constraint violations
- Unexpected application errors

Spring's default exception handling is retained for other
standard framework exceptions.

## 6. Transaction Management

The create, update and delete methods use the @Transactional
annotation to manage database transactions.

If an operation fails with an unhandled runtime exception, the
transaction is rolled back by default to maintain data consistency.

Hibernate manages pending database changes and flushes them
before a successful transaction commit.

## 7. Automated Testing

Integration tests are implemented using JUnit 5, Spring Boot Test
and MockMvc.

The tests cover the interaction between the controller, service,
repository and database layers.

A separate in-memory H2 database is used for testing to avoid
modifying the application's actual data.

The test suite covers:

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

All 10 integration tests passed during local testing.

File-based persistence across application restarts can be
verified separately from the in-memory automated tests.

## 8. Scalability Strategy

The current implementation is suitable for a small application.
As the number of users and candidate records increases, the
following improvements can be considered.

### Database Migration

H2 can be replaced with PostgreSQL or MySQL for better support
of large datasets and concurrent users.

### Database Indexing

Indexes can be added to frequently filtered columns such as
location, status and experienceYears to improve query performance.

Index selection can be based on actual search patterns and
database query performance.

### Search Performance

The current implementation uses SQL LIKE queries for keyword
and skill searching.

For larger datasets, more efficient database search techniques,
such as full-text search, can be considered.

Skills can also be stored in a separate table to support
more accurate skill-based filtering.

### Pagination

The application already supports pagination to avoid returning
all candidate records in a single response.

For larger datasets, pagination can be further optimized based
on database query performance.

### Security

Authentication and role-based authorization can be added to
restrict access to candidate information.

HTTPS and secure database configuration can also be introduced
before deploying the application to production.

## 9. Current Limitations

- Authentication and authorization are not implemented.
- H2 is used instead of a production database.
- Skills are stored as free text.
- Substring matching may return partial skill matches.
- Explicit search indexes are not currently implemented.
- Simultaneous updates are not specially handled.
- H2 Console is enabled for local development.

These limitations are acceptable for the current assignment
scope and can be addressed as the application grows.