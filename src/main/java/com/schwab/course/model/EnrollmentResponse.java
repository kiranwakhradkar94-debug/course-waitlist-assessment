package com.schwab.course.model;
public record EnrollmentResponse(String learnerId, EnrollmentStatus status, String message) { }