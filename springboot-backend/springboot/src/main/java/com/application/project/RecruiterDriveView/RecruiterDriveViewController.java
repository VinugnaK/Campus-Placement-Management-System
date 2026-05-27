package com.application.project.RecruiterDriveView;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/recruiter/drives")
public class RecruiterDriveViewController {

    private final RecruiterDriveViewFacadeService facadeService;

    public RecruiterDriveViewController(
            RecruiterDriveViewFacadeService facadeService) {
        this.facadeService = facadeService;
    }

    @GetMapping("/{driveId}")
    public ResponseEntity<?> getDriveDetails(@PathVariable Integer driveId) {
        return ResponseEntity.ok(
                facadeService.getDriveView(driveId)
        );
    }
}