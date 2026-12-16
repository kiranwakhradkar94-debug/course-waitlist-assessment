
import pytest

from src.enrollment_service import CourseWaitlist


def test_enrollment_when_capacity_available():
    course = CourseWaitlist(capacity=2)

    result = course.enroll("L1", True)

    assert result.status == "enrolled"
    assert course.snapshot()["enrolled"] == ["L1"]


def test_eligible_learner_joins_waitlist_when_full():
    course = CourseWaitlist(capacity=1)

    course.enroll("L1", True)
    result = course.enroll("L2", True)

    assert result.status == "waitlisted"
    assert course.snapshot()["waitlist"] == ["L2"]


def test_duplicate_enrollment_is_prevented():
    course = CourseWaitlist(capacity=2)

    course.enroll("L1", True)
    result = course.enroll("L1", True)

    assert result.status == "already_enrolled"
    assert course.snapshot()["enrolled"] == ["L1"]


def test_duplicate_waitlist_request_is_prevented():
    course = CourseWaitlist(capacity=1)

    course.enroll("L1", True)
    course.enroll("L2", True)
    result = course.enroll("L2", True)

    assert result.status == "already_waitlisted"
    assert course.snapshot()["waitlist"] == ["L2"]


def test_drop_promotes_first_waitlisted_learner():
    course = CourseWaitlist(capacity=1)

    course.enroll("L1", True)
    course.enroll("L2", True)
    course.enroll("L3", True)

    result = course.drop("L1")

    state = course.snapshot()

    assert result.status == "dropped"
    assert result.promoted_learner_id == "L2"
    assert state["enrolled"] == ["L2"]
    assert state["waitlist"] == ["L3"]


def test_prerequisite_failure_prevents_enrollment():
    course = CourseWaitlist(capacity=2)

    result = course.enroll("L1", False)

    assert result.status == "prerequisite_not_met"
    assert course.snapshot()["enrolled"] == []
    assert course.snapshot()["waitlist"] == []


def test_ineligible_waitlisted_learner_is_skipped():
    course = CourseWaitlist(capacity=1)

    course.enroll("L1", True)
    course.enroll("L2", True)
    course.enroll("L3", True)

    course.update_prerequisite_status("L2", False)

    result = course.drop("L1")
    state = course.snapshot()

    assert result.promoted_learner_id == "L3"
    assert state["enrolled"] == ["L3"]
    assert state["waitlist"] == []
    assert state["statuses"]["L2"] == "skipped"


def test_invalid_drop_does_not_change_state():
    course = CourseWaitlist(capacity=1)
    course.enroll("L1", True)

    before = course.snapshot()
    result = course.drop("INVALID")

    assert result.status == "not_enrolled"
    assert course.snapshot() == before


def test_repeated_drop_does_not_corrupt_state():
    course = CourseWaitlist(capacity=1)
    course.enroll("L1", True)

    first = course.drop("L1")
    state_after_first = course.snapshot()

    second = course.drop("L1")

    assert first.status == "dropped"
    assert second.status == "not_enrolled"
    assert course.snapshot() == state_after_first


def test_invalid_enrollment_request():
    course = CourseWaitlist(capacity=1)

    result = course.enroll("", True)

    assert result.status == "invalid_request"
    assert course.snapshot()["enrolled"] == []


def test_capacity_is_never_exceeded():
    course = CourseWaitlist(capacity=2)

    for learner in ["L1", "L2", "L3", "L4"]:
        course.enroll(learner, True)

    assert len(course.snapshot()["enrolled"]) == 2
    assert len(course.snapshot()["enrolled"]) <= course.capacity
