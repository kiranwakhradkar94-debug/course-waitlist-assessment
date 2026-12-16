package com.schwab.course.model;
import java.util.List;
import java.util.Map;
public record EnrollmentSnapshot(int capacity, List<String> enrolled, List<String> waitlist, Map<String, EnrollmentStatus> learnerStatuses) { }