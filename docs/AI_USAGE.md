# AI-Assisted Development

## 1. How I Used AI

I used ChatGPT as a development assistant throughout this
assignment.

I reviewed the assignment requirements and worked on defining
the application structure, candidate data model, API requirements
and the scenarios that needed to be tested.

I used AI to generate the initial implementation and assist
with technical decisions, code review and documentation.

AI was primarily used for:

- Application architecture and initial implementation
- REST API development
- Dynamic searching and filtering
- Input validation and exception handling
- Integration test implementation
- Technical documentation

## 2. My Contribution

I reviewed and finalized the candidate entity fields based on
the information required to manage candidate records, including
personal details, contact information, skills, experience and
recruitment status.

I also reviewed and finalized the scenarios that needed to be
covered by automated tests, including CRUD operations, duplicate
emails, search filters, pagination, invalid inputs and missing
candidate records.

After the initial implementation was generated, I reviewed
the code layer by layer, evaluated alternative approaches
and made adjustments based on the project requirements.

## 3. Changes Made After Reviewing AI Output

### Transaction Management

The initial implementation used saveAndFlush() and explicit
database flushing during write operations.

After reviewing the transaction boundaries, I replaced
unnecessary explicit flush operations with standard repository
methods, as Hibernate already manages flushing within a transaction.

### Exception Handling

I reviewed the generated exception handling implementation
and removed redundant overrides for exceptions that Spring
already handles.

Custom handlers were retained wherever application-specific
error responses were required.

These changes helped keep the implementation simpler and
easier to maintain without affecting the covered functionality.

## 4. How I Validated the Implementation

I validated the implementation through both manual testing
and automated integration testing.

The validation process included:

- Reviewing the code and understanding the interaction between
  the controller, service, repository and database layers.
- Successfully compiling and running the application locally.
- Testing candidate creation, retrieval and updates using Postman.
- Inspecting the H2 database to verify stored candidate information.
- Reviewing the automated test scenarios.
- Running the complete integration test suite.

### Automated Test Results

| Result | Count |
|---|---|
| Total tests | 10 |
| Passed | 10 |
| Failed | 0 |

The test suite covers both successful operations and negative
scenarios, including input validation, duplicate emails,
invalid filters and non-existing candidate records.

## 5. Engineering Decisions

My main focus was to keep the application maintainable and
appropriate for the given requirements.

I retained JPA Specifications for dynamic searching because
they support multiple optional filters without requiring
separate repository methods for every filter combination.

I used pagination to limit the number of records returned
in a single response.

Database-level email uniqueness and transaction management
were retained to maintain data consistency.

I chose a simple layered architecture instead of introducing
additional technologies or infrastructure that were not
necessary for the current scope.

## 6. Conclusion

AI helped accelerate development and provided alternative
approaches during implementation and code review.

I used its output as a starting point, reviewed the implementation,
made engineering decisions and validated the application locally.

The final solution reflects both AI-assisted development and
my own review, technical judgement and testing.