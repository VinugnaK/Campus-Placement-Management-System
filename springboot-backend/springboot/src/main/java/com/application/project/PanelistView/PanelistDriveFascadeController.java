//view drive combined for panelist 
package com.application.project.PanelistView;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/panelist/drives")
public class PanelistDriveFascadeController {

    private final PanelistDriveFacadeService facadeService;

    public PanelistDriveFascadeController(PanelistDriveFacadeService facadeService) {
        this.facadeService = facadeService;
    }

    @GetMapping("/{driveId}")
    public ResponseEntity<?> getPanelistDriveView(
            @PathVariable Integer driveId) {

        return ResponseEntity.ok(
                facadeService.getPanelistDriveView(driveId)
        );
    }
}