package com.schwab.course.service;
import com.schwab.course.model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class EnrollmentService {
    private final int capacity;
    private final Object lock = new Object();
    private final LinkedHashSet<String> enrolled = new LinkedHashSet<>();
    private final Deque<String> waitlist = new ArrayDeque<>();
    private final Map<String, EnrollmentStatus> statuses = new LinkedHashMap<>();
    private final Map<String, Boolean> prerequisites = new HashMap<>();

    public EnrollmentService(@Value("${course.capacity:2}") int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Course capacity must be positive");
        this.capacity = capacity;
    }
    public EnrollmentResponse enroll(String learnerId, boolean prerequisitesMet) {
        String id = normalize(learnerId);
        synchronized (lock) {
            if (statuses.containsKey(id)) return response(id, statuses.get(id), "Learner has already submitted an accepted enrollment request.");
            if (!prerequisitesMet) return response(id, null, "Prerequisites are not satisfied; no enrollment or waitlist entry was created.");
            prerequisites.put(id, true);
            if (enrolled.size() < capacity && waitlist.isEmpty()) {
                enrolled.add(id); statuses.put(id, EnrollmentStatus.ENROLLED);
                return response(id, EnrollmentStatus.ENROLLED, "Enrollment confirmed.");
            }
            waitlist.addLast(id); statuses.put(id, EnrollmentStatus.WAITLISTED);
            return response(id, EnrollmentStatus.WAITLISTED, "Course is full; learner added to the end of the waitlist.");
        }
    }
    public EnrollmentResponse drop(String learnerId) {
        String id = normalize(learnerId);
        synchronized (lock) {
            if (statuses.get(id) != EnrollmentStatus.ENROLLED) return response(id, statuses.get(id), "Learner is not currently enrolled; no change made.");
            enrolled.remove(id); statuses.put(id, EnrollmentStatus.DROPPED);
            String promoted = promoteNextEligible();
            return response(id, EnrollmentStatus.DROPPED, promoted == null ? "Enrollment dropped; no eligible learner was waiting." : "Enrollment dropped; " + promoted + " was promoted from the waitlist.");
        }
    }
    public EnrollmentResponse updatePrerequisiteStatus(String learnerId, boolean prerequisitesMet) {
        String id = normalize(learnerId);
        synchronized (lock) {
            if (statuses.get(id) != EnrollmentStatus.WAITLISTED) return response(id, statuses.get(id), "Only a currently waitlisted learner can have eligibility updated.");
            prerequisites.put(id, prerequisitesMet);
            return response(id, EnrollmentStatus.WAITLISTED, prerequisitesMet ? "Prerequisites now satisfied." : "Learner marked ineligible; they will be skipped during promotion.");
        }
    }
    public EnrollmentSnapshot snapshot() {
        synchronized (lock) {
            return new EnrollmentSnapshot(capacity, List.copyOf(enrolled), List.copyOf(waitlist), Collections.unmodifiableMap(new LinkedHashMap<>(statuses)));
        }
    }
    private String promoteNextEligible() {
        while (enrolled.size() < capacity && !waitlist.isEmpty()) {
            String candidate = waitlist.removeFirst();
            if (Boolean.TRUE.equals(prerequisites.get(candidate))) {
                enrolled.add(candidate); statuses.put(candidate, EnrollmentStatus.ENROLLED); return candidate;
            }
            statuses.put(candidate, EnrollmentStatus.SKIPPED);
        }
        return null;
    }
    private static String normalize(String learnerId) {
        if (learnerId == null || learnerId.isBlank()) throw new IllegalArgumentException("learnerId must not be blank");
        return learnerId.trim();
    }
    private static EnrollmentResponse response(String id, EnrollmentStatus status, String message) { return new EnrollmentResponse(id, status, message); }
}