package com.application.project.panelistMyInterviewFeedbacks;

import com.application.project.model.PanelistInterviewListResponse;
import com.application.project.model.PanelistFeedbackResponse;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/panelists")
public class PanelistMyInterviewFeedbacksController {

    private final PanelistMyInterviewFeedbacksService service;

    public PanelistMyInterviewFeedbacksController(
            PanelistMyInterviewFeedbacksService service) {
        this.service = service;
    }

    // 1️⃣ GET ALL INTERVIEWS TAKEN
    @GetMapping("/my-interviews")
    public PanelistInterviewListResponse getMyInterviews() {
        return service.getMyInterviews();
    }

    // 2️⃣ GET FEEDBACK BY STUDENT
    @GetMapping("/students/{studentId}/feedback")
    public PanelistFeedbackResponse getFeedback(
            @PathVariable Integer studentId) {

        return service.getFeedbackByStudent(studentId);
    }
}