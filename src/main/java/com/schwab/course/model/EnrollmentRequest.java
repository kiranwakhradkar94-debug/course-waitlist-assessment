package com.schwab.course.model;
import jakarta.validation.constraints.NotBlank;
public record EnrollmentRequest(@NotBlank String learnerId, boolean prerequisitesMet) { }