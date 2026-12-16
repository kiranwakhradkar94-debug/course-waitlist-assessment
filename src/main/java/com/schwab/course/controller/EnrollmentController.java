package com.schwab.course.controller;
import com.schwab.course.model.*;
import com.schwab.course.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {
    private final EnrollmentService service;
    public EnrollmentController(EnrollmentService service) { this.service = service; }
    @PostMapping public EnrollmentResponse enroll(@Valid @RequestBody EnrollmentRequest request) { return service.enroll(request.learnerId(), request.prerequisitesMet()); }
    @DeleteMapping("/{learnerId}") public EnrollmentResponse drop(@PathVariable String learnerId) { return service.drop(learnerId); }
    @PutMapping("/{learnerId}/eligibility") public EnrollmentResponse updateEligibility(@PathVariable String learnerId, @RequestBody EligibilityRequest request) { return service.updatePrerequisiteStatus(learnerId, request.prerequisitesMet()); }
    @GetMapping public EnrollmentSnapshot snapshot() { return service.snapshot(); }
}