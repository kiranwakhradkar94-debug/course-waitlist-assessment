# AI Use Record

## Tool and purpose
ChatGPT assisted with translating the assessment into a small Java 21 / Spring Boot implementation, proposing test scenarios, and drafting documentation.

## Prompts used
- "Let's switch to Java and Spring Boot. Guide me step by step, starting with the existing GitHub repository."
- "Remove all existing Python based things ... do this all as per expectations."
- The assessment requirements shared in this conversation: enrollment, capacity, duplicate prevention, FIFO promotion, prerequisite assumptions, drops, focused tests, design spec, AI-use record, and run instructions.

## Suggestions accepted
- Java 21, Maven, Spring Boot REST endpoints, JUnit 5, and GitHub Actions for online build/test.
- A single synchronized service boundary for atomic state changes.
- ArrayDeque for FIFO ordering.
- Skip and remove an ineligible learner at the head during promotion, then continue to the next eligible learner.

## Candidate review and verification
Review every class, endpoint, state transition, and test before submission. Check the GitHub Actions run and fix any failures. Exercise the API and record any candidate edits here. Do not claim tests passed until the workflow reports success.

## Excluded
Database, frontend, authentication integration, payment integration, course catalog, deployment, and multi-course support are outside this assessment's scope.
