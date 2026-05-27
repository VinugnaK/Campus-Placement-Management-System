package com.application.project.interviewManagement;

import com.application.project.model.CurrentRoundResponse;
import com.application.project.model.GiveFeedbackRequest;
import com.application.project.model.GiveFeedbackResponse;
import com.application.project.model.WrittenTestEvaluationRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class InterviewManagementController {

    private final InterviewManagementService interviewManagementService;

    public InterviewManagementController(
            InterviewManagementService interviewManagementService) {
        this.interviewManagementService = interviewManagementService;
    }

    // Recruiter enters written test marks
    @PostMapping("/students/{studentId}/interviews/written-test/evaluate")
    public ResponseEntity<Void> evaluateWrittenTest(
            @PathVariable Integer studentId,
            @RequestBody WrittenTestEvaluationRequest request) {

        interviewManagementService.evaluateWrittenTest(studentId, request);
        return ResponseEntity.ok().build();
    }

}