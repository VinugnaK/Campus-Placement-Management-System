package com.application.project.panelistInterviewManagement;

import com.application.project.model.GiveFeedbackRequest;
import com.application.project.model.GiveFeedbackResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/panelists")
public class panelistInterviewManagementController {

    private final panelistInterviewManagementService service;

    public panelistInterviewManagementController(
            panelistInterviewManagementService service) {
        this.service = service;
    }

    // START INTERVIEW
    @PostMapping("/students/{studentId}/interviews/start")
    public ResponseEntity<Void> startInterview(@PathVariable Integer studentId) {
        service.startInterview(studentId);
        return ResponseEntity.ok().build();
    }

    // GIVE FEEDBACK
    @PostMapping("/students/{studentId}/interviews/feedback")
    public GiveFeedbackResponse giveFeedback(
            @PathVariable Integer studentId,
            @RequestBody GiveFeedbackRequest request) {

        return service.giveFeedback(studentId, request);
    }
}