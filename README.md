# Course Enrollment and FIFO Waitlist

Java 21, Spring Boot, Maven, and JUnit 5 implementation of the focused course-waitlist assessment.

## Build and run
Local requirements: Java 21 and Maven 3.9+. Run `mvn clean verify`, then `mvn spring-boot:run`. The API listens on http://localhost:8080. Default capacity is 2 in `src/main/resources/application.properties`.

You do not need Java installed to check the build online: GitHub Actions runs Maven tests on pushes to main and pull requests.

## API examples
Enroll: `POST /api/enrollments` with JSON `{"learnerId":"learner-101","prerequisitesMet":true}`.
Drop: `DELETE /api/enrollments/learner-101`.
Update a waitlisted learner's eligibility: `PUT /api/enrollments/learner-102/eligibility` with JSON `{"prerequisitesMet":false}`.
View state: `GET /api/enrollments`.

See [docs/DESIGN.md](docs/DESIGN.md) for assumptions and [docs/AI_USAGE.md](docs/AI_USAGE.md) for the AI-use record and candidate review checklist.
