
from dataclasses import dataclass
from threading import RLock


@dataclass(frozen=True)
class OperationResult:
    status: str
    message: str
    learner_id: str | None = None
    promoted_learner_id: str | None = None


class CourseWaitlist:
    """Manage enrollment and FIFO waitlist for one course offering."""

    def __init__(self, capacity: int):
        if isinstance(capacity, bool) or not isinstance(capacity, int) or capacity <= 0:
            raise ValueError("Capacity must be a positive integer.")

        self.capacity = capacity
        self._enrolled = []
        self._waitlist = []
        self._status = {}
        self._prerequisites = {}
        self._lock = RLock()

    @staticmethod
    def _valid_learner_id(learner_id):
        return isinstance(learner_id, str) and bool(learner_id.strip())

    def enroll(self, learner_id: str, prerequisites_met: bool):
        if not self._valid_learner_id(learner_id):
            return OperationResult("invalid_request", "A valid learner ID is required.")

        if not isinstance(prerequisites_met, bool):
            return OperationResult("invalid_request", "Prerequisite status must be boolean.")

        learner_id = learner_id.strip()

        with self._lock:
            current_status = self._status.get(learner_id)

            if current_status == "enrolled":
                return OperationResult("already_enrolled", "Learner is already enrolled.", learner_id)

            if current_status == "waitlisted":
                return OperationResult("already_waitlisted", "Learner is already on the waitlist.", learner_id)

            if current_status is not None:
                return OperationResult("already_processed", "Learner has already completed this enrollment attempt.", learner_id)

            if not prerequisites_met:
                return OperationResult("prerequisite_not_met", "Learner does not meet the prerequisites.", learner_id)

            self._prerequisites[learner_id] = True

            if len(self._enrolled) < self.capacity:
                self._enrolled.append(learner_id)
                self._status[learner_id] = "enrolled"
                return OperationResult("enrolled", "Enrollment successful.", learner_id)

            self._waitlist.append(learner_id)
            self._status[learner_id] = "waitlisted"
            return OperationResult("waitlisted", "Course is full. Learner added to waitlist.", learner_id)

    def update_prerequisite_status(self, learner_id: str, prerequisites_met: bool):
        """Refresh eligibility for a learner who is currently waitlisted."""
        if not self._valid_learner_id(learner_id) or not isinstance(prerequisites_met, bool):
            return OperationResult("invalid_request", "Valid learner ID and boolean prerequisite status are required.")

        learner_id = learner_id.strip()

        with self._lock:
            if self._status.get(learner_id) != "waitlisted":
                return OperationResult("not_waitlisted", "Learner is not on the waitlist.", learner_id)

            self._prerequisites[learner_id] = prerequisites_met
            return OperationResult("eligibility_updated", "Prerequisite status updated.", learner_id)

    def drop(self, learner_id: str):
        if not self._valid_learner_id(learner_id):
            return OperationResult("invalid_request", "A valid learner ID is required.")

        learner_id = learner_id.strip()

        with self._lock:
            if self._status.get(learner_id) != "enrolled":
                return OperationResult("not_enrolled", "Learner is not currently enrolled.", learner_id)

            self._enrolled.remove(learner_id)
            self._status[learner_id] = "dropped"

            promoted = self._promote_next_eligible()

            return OperationResult(
                "dropped",
                "Learner dropped successfully.",
                learner_id,
                promoted,
            )

    def _promote_next_eligible(self):
        while self._waitlist:
            learner_id = self._waitlist.pop(0)

            if not self._prerequisites.get(learner_id, False):
                self._status[learner_id] = "skipped"
                continue

            self._enrolled.append(learner_id)
            self._status[learner_id] = "enrolled"
            return learner_id

        return None

    def snapshot(self):
        """Return a consistent copy of the current course state."""
        with self._lock:
            return {
                "capacity": self.capacity,
                "enrolled": list(self._enrolled),
                "waitlist": list(self._waitlist),
                "statuses": dict(self._status),
            }
