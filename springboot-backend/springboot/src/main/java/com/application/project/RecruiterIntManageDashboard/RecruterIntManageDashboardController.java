package com.application.project.RecruiterIntManageDashboard;

import com.application.project.model.RecruiterInterviewDashboardResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/recruiter/interview-management")
public class RecruterIntManageDashboardController {

    private final RecruterIntManageDashboardService service;

    public RecruterIntManageDashboardController(
            RecruterIntManageDashboardService service) {
        this.service = service;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<RecruiterInterviewDashboardResponse> getDashboard() {

        RecruiterInterviewDashboardResponse response = service.getDashboard();
        return ResponseEntity.ok(response);
    }
}