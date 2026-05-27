package com.application.project.panelistGetStudentsInterview;

import com.application.project.model.PanelistStudentListResponse;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/panelists")
public class PanelistGetStudentsInterviewController {

    private final PanelistGetStudentsInterviewService service;

    public PanelistGetStudentsInterviewController(
            PanelistGetStudentsInterviewService service) {
        this.service = service;
    }

    // GET /panelists/drives/{driveId}/students
    @GetMapping("/drives/{driveId}/students")
    public PanelistStudentListResponse getStudentsForDrive(
            @PathVariable Integer driveId) {

        return service.getStudentsForDrive(driveId);
    }
}