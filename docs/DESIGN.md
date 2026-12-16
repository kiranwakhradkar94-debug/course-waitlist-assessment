# Design: Course Enrollment and FIFO Waitlist

## Scope
One in-memory course offering. A small REST API makes the behavior easy to exercise without a UI. No catalog, identity provider, payments, persistence, or multi-term registration.

## State and invariants
- Capacity is fixed at construction and must be positive.
- A learner is in at most one active collection: enrolled or waitlisted.
- Enrolled count never exceeds capacity.
- ArrayDeque preserves FIFO order.
- One private lock protects each state transition and snapshot.
- Accepted requests (ENROLLED or WAITLISTED) are one-time. Dropped and skipped learners cannot enroll again.
- A prerequisite-failed request is not recorded and may be retried after prerequisites are satisfied.

## Eligibility assumption
Prerequisites are checked at enrollment. Eligibility can subsequently change for a waitlisted learner through the eligibility endpoint. When a seat opens, candidates are removed from the head until an eligible learner is found. Ineligible candidates become SKIPPED and are removed; they do not block later eligible learners and are not automatically requeued.

## API
- POST /api/enrollments: enroll or append to waitlist.
- DELETE /api/enrollments/{learnerId}: drop an enrolled learner and promote the next eligible learner.
- PUT /api/enrollments/{learnerId}/eligibility: update a waitlisted learner's prerequisite status.
- GET /api/enrollments: return capacity, enrolled learners, waitlist, and statuses.

## Concurrency
All operations synchronize on one lock, making capacity checks, drops, and promotion atomic in this single process. A multi-instance production service would need shared transactional persistence.

## Limitations
State is lost on restart; no authentication/authorization; prerequisite status is supplied by the caller for this focused exercise; only one offering is modeled; no waitlist cancellation endpoint.
