# AI Use Record

## AI tool and purpose

ChatGPT was used as an AI coding assistant to help interpret the assessment, implement the solution in Java 21 with Spring Boot, suggest focused tests, update the CI workflow, and prepare project documentation.

## Representative prompts and instructions

- "Let's switch to Java and Spring Boot. Guide me step by step, starting with the existing GitHub repository."
- The assessment requirements supplied in the conversation: implement enrollment and drop for one course offering, enforce capacity and duplicate prevention, maintain FIFO waitlist order, promote an eligible learner when a seat opens, document assumptions, and add focused automated tests.
- "u can test it online with any tools" (request to verify the REST API through CI).

These are representative prompts, not a complete transcript.

## Suggestions and decisions

### Accepted

- Use Java 21, Spring Boot, Maven, and JUnit 5 for a small REST service.
- Use an ordered collection for enrolled learners and an ArrayDeque for FIFO waitlist order.
- Protect state transitions with one synchronized service lock so enrollment, drops, and promotion are atomic within this single process.
- Use GitHub Actions to build and test the project, including live HTTP smoke checks.

### Modified or clarified

- The waitlist eligibility assumption was made explicit: if the learner at the front is ineligible when a seat opens, mark that learner SKIPPED and remove them, then continue to the next eligible learner.
- Keep the implementation limited to one in-memory course offering and the required REST API.

### Rejected or not pursued

- No specific alternative core implementation suggestion was explicitly rejected during the recorded work.
- Database persistence, frontend, authentication integration, payments, course catalog functionality, multi-course registration, and public deployment were not pursued because they are outside the assessment scope.

## Files and areas assisted

AI assistance contributed to implementation, tests, workflow, and documentation in these files:

- `pom.xml` — Maven configuration and dependencies.
- `src/main/java/com/schwab/course/` — Spring Boot application, REST controllers, request/response models, and enrollment service.
- `src/main/resources/application.properties` — application configuration and default capacity.
- `src/test/java/com/schwab/course/service/EnrollmentServiceTest.java` — focused service tests, including concurrency coverage.
- `.github/workflows/ci.yml` — Java build, automated tests, and live HTTP smoke checks.
- `README.md` — setup, run, and API instructions.
- `docs/DESIGN.md` — scope, invariants, assumptions, concurrency approach, and limitations.
- `docs/AI_USAGE.md` — this record.

## Verification evidence

GitHub Actions run:

- Run: https://github.com/kiranwakhradkar94-debug/course-waitlist-assessment/actions/runs/49880911642
- Commit tested: `8bd082d7372f0850fdf2c76cc9932381f7e0a35d`
- Result: build and unit-test step succeeded; live HTTP smoke-test step succeeded; overall workflow conclusion was success.

The checks cover available capacity, full-capacity waitlisting, duplicate requests, FIFO promotion, prerequisite rejection, repeated and unknown drops, invalid learner IDs, and service-level concurrency.

The HTTP smoke tests ran against the application started temporarily on the GitHub Actions runner. This is CI verification, not a public deployment.

## Candidate review

Before submission, review the service logic, API endpoints, tests, and documented assumptions. Be prepared to explain the synchronization approach, FIFO promotion, and handling of an ineligible learner at the front of the waitlist. This record documents AI assistance; it does not claim independent authorship or review that has not yet occurred.

## Limitations

The application uses in-memory state, which is lost on restart. It has no authentication/authorization, persistent database, waitlist-cancellation endpoint, or multiple course offerings. Prerequisite status is supplied by the API caller for this focused exercise.
