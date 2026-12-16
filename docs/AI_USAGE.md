# AI Use Record

## Tool and purpose

ChatGPT was used as an AI coding assistant to help interpret the assessment, convert the starter implementation to Java 21 and Spring Boot, design the enrollment and FIFO waitlist behavior, create focused tests, update the GitHub Actions workflow, and draft project documentation.

The candidate supplied the assessment requirements, chose Java with Spring Boot, provided direction on repository changes, and asked for online verification because Java was not installed locally. ChatGPT made direct edits to the GitHub repository. The candidate should review the implementation and be prepared to explain the design and test results.

## Prompts and instructions used

The following are representative prompts and instructions from the work:

- "Let's switch to Java and Spring Boot. Guide me step by step, starting with the existing GitHub repository."
- "Remove all existing Python based things ... do this all as per expectations."
- The assessment requirements supplied in the conversation: implement enrollment and drop for one course offering; enforce capacity and duplicate prevention; maintain FIFO waitlist order; promote an eligible learner when a seat opens; document prerequisite and waitlist assumptions; add focused automated tests; provide a design specification, AI-use record, and run instructions.
- "u can test it online with any tools" (request to verify the REST API online).

These are representative excerpts, not a complete exported transcript of every interaction.

## Suggestions and design decisions

### Accepted

- Use Java 21, Spring Boot, Maven, and JUnit 5 for a small REST service.
- Use a LinkedHashSet for enrolled learners, an ArrayDeque for FIFO waitlist order, and status/prerequisite state to track learners.
- Protect state transitions and snapshots with one synchronized service lock so capacity checks, drops, and promotion are atomic within this single process.
- When a seat opens, remove candidates from the front of the queue until an eligible learner is found. Mark ineligible candidates SKIPPED and remove them so they do not block later eligible learners.
- Use GitHub Actions to build and test the project, and add live HTTP smoke checks using curl and jq.

### Modified or clarified during implementation

- The initial repository was Python-based. At the candidate's direction, the implementation was changed to Java 21 and Spring Boot; the Python service and its test were removed.
- The eligibility rule was made explicit: prerequisites are checked when a learner requests enrollment; a waitlisted learner's eligibility can later be updated through the API. An ineligible learner at the queue head is skipped and removed during promotion, rather than retained at the front.
- The solution was kept intentionally limited to one in-memory course offering and a small REST API, rather than expanding into a larger registration platform.

### Rejected or not pursued

- No separate proposed core implementation suggestion was explicitly rejected during the recorded work.
- Database persistence, a frontend, authentication/authorization integration, payments, course catalog functionality, multi-course or multi-term registration, and deployment were not pursued because they are outside the stated assessment scope.
- A public hosted deployment was not created. The online API check runs temporarily inside the GitHub Actions runner.

## Files created or changed with AI assistance

The repository was converted to the Java/Spring Boot implementation and supporting documentation/workflow. The relevant files include:

- Removed: src/enrollment_service.py and src/tests/test_enrollment_service.py (the prior Python implementation and test).
- pom.xml — Maven project and dependencies.
- src/main/java/com/schwab/course/CourseWaitlistApplication.java — Spring Boot application entry point.
- src/main/java/com/schwab/course/controller/EnrollmentController.java — REST endpoints.
- src/main/java/com/schwab/course/controller/ApiExceptionHandler.java — API error handling.
- src/main/java/com/schwab/course/model/EnrollmentStatus.java, EnrollmentRequest.java, EligibilityRequest.java, EnrollmentResponse.java, and EnrollmentSnapshot.java — request, response, and state model types.
- src/main/java/com/schwab/course/service/EnrollmentService.java — enrollment, drop, eligibility, waitlist, and promotion logic.
- src/main/resources/application.properties — application name and default course capacity.
- src/test/java/com/schwab/course/service/EnrollmentServiceTest.java — focused unit tests, including a concurrent enrollment test.
- .github/workflows/ci.yml — Java 21 build/test workflow and live HTTP smoke checks.
- README.md — build, run, and API instructions.
- docs/DESIGN.md — scope, invariants, assumptions, concurrency approach, and limitations.
- docs/AI_USAGE.md — this AI-use record.

## Verification evidence

The following GitHub Actions run completed successfully:

- Workflow run: https://github.com/kiranwakhradkar94-debug/course-waitlist-assessment/actions/runs/49880911642
- Run ID: 49880911642
- Commit tested: 8bd082d7372f0850fdf2c76cc9932381f7e0a35d
- Result: build and unit-test step succeeded; live HTTP smoke-test step succeeded; workflow conclusion was success.

The automated checks include enrollment with available capacity, full-capacity waitlisting, duplicate request handling, FIFO promotion after a drop, prerequisite rejection, repeated/unknown drops, invalid blank learner IDs, and service-level concurrency coverage.

The HTTP smoke tests exercised the running application on the GitHub Actions runner. This is CI verification, not a separately deployed public service. The candidate should open the workflow run and review its logs before submission.

## Candidate review before submission

The candidate should personally review the service logic, controller endpoints, tests, and design assumptions; confirm the workflow run above; and be ready to explain why the implementation uses a single lock, how FIFO promotion works, and what happens to an ineligible learner at the front of the waitlist. This record documents AI assistance and does not claim that AI-generated code was independently authored or reviewed by the candidate.

## Scope exclusions and limitations

The implementation is in-memory, so state is lost when the application restarts. It does not provide authentication/authorization, a persistent database, a waitlist-cancellation endpoint, multiple course offerings, or a public deployment. Prerequisite status is supplied by the API caller for this focused exercise.
