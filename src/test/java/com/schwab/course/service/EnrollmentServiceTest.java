package com.schwab.course.service;
import com.schwab.course.model.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.IntStream;
import static org.junit.jupiter.api.Assertions.*;
class EnrollmentServiceTest {
    @Test void capacityAndWaitlistAreEnforced() {
        EnrollmentService s = new EnrollmentService(2);
        assertEquals(EnrollmentStatus.ENROLLED, s.enroll("A", true).status());
        assertEquals(EnrollmentStatus.ENROLLED, s.enroll("B", true).status());
        assertEquals(EnrollmentStatus.WAITLISTED, s.enroll("C", true).status());
        assertEquals(2, s.snapshot().enrolled().size()); assertEquals(List.of("C"), s.snapshot().waitlist());
    }
    @Test void duplicateRequestDoesNotDuplicateWaitlistEntry() {
        EnrollmentService s = new EnrollmentService(1); s.enroll("A", true); s.enroll("B", true);
        assertEquals(EnrollmentStatus.WAITLISTED, s.enroll("B", true).status()); assertEquals(1, s.snapshot().waitlist().size());
    }
    @Test void dropPromotesInFifoOrder() {
        EnrollmentService s = new EnrollmentService(1); s.enroll("A", true); s.enroll("B", true); s.enroll("C", true);
        s.drop("A"); assertEquals(List.of("B"), s.snapshot().enrolled()); assertEquals(List.of("C"), s.snapshot().waitlist());
    }
    @Test void ineligibleHeadIsSkippedAndNextEligibleIsPromoted() {
        EnrollmentService s = new EnrollmentService(1); s.enroll("A", true); s.enroll("B", true); s.enroll("C", true);
        s.updatePrerequisiteStatus("B", false); s.drop("A");
        assertEquals(List.of("C"), s.snapshot().enrolled()); assertEquals(EnrollmentStatus.SKIPPED, s.snapshot().learnerStatuses().get("B"));
    }
    @Test void prerequisiteFailureCanBeRetried() {
        EnrollmentService s = new EnrollmentService(1); assertNull(s.enroll("A", false).status());
        assertEquals(EnrollmentStatus.ENROLLED, s.enroll("A", true).status());
    }
    @Test void invalidRepeatedAndWaitlistedDropsDoNotChangeEnrollment() {
        EnrollmentService s = new EnrollmentService(1); s.enroll("A", true); s.enroll("B", true);
        assertEquals(EnrollmentStatus.WAITLISTED, s.drop("B").status());
        assertEquals(EnrollmentStatus.DROPPED, s.drop("A").status()); assertEquals(EnrollmentStatus.DROPPED, s.drop("A").status());
        assertEquals(List.of("B"), s.snapshot().enrolled());
    }
    @Test void droppedLearnerCannotReenroll() {
        EnrollmentService s = new EnrollmentService(1); s.enroll("A", true); s.drop("A");
        assertEquals(EnrollmentStatus.DROPPED, s.enroll("A", true).status());
    }
    @Test void rejectsBlankLearnerAndNonPositiveCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new EnrollmentService(0));
        assertThrows(IllegalArgumentException.class, () -> new EnrollmentService(1).enroll(" ", true));
    }
    @Test void concurrentEnrollmentsNeverExceedCapacity() throws Exception {
        int capacity = 5, count = 40; EnrollmentService s = new EnrollmentService(capacity);
        ExecutorService pool = Executors.newFixedThreadPool(8); CountDownLatch ready = new CountDownLatch(8), start = new CountDownLatch(1);
        try {
            var jobs = IntStream.range(0, count).<Callable<EnrollmentResponse>>mapToObj(i -> () -> { ready.countDown(); start.await(); return s.enroll("learner-" + i, true); }).toList();
            var futures = jobs.stream().map(pool::submit).toList(); assertTrue(ready.await(5, TimeUnit.SECONDS)); start.countDown();
            for (var f : futures) f.get(5, TimeUnit.SECONDS);
            assertEquals(capacity, s.snapshot().enrolled().size()); assertEquals(count-capacity, s.snapshot().waitlist().size());
        } finally { pool.shutdownNow(); }
    }
}