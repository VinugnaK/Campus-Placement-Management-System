package com.application.project.IntStudentProfile;

import com.application.project.model.PanelistStudentListResponse;
import com.application.project.model.StudentProfileResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/students")
public class IntStudentProfileController {

    private final IntStudentProfileService service;

    public IntStudentProfileController(IntStudentProfileService service) {
        this.service = service;
    }

    // PROFILE
    @GetMapping("/{studentId}/profile")
    public StudentProfileResponse getStudentProfile(
            @PathVariable Integer studentId
    ) {
        return service.getStudentProfile(studentId);
    }

}