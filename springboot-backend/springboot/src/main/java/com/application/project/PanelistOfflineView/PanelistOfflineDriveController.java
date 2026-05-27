package com.application.project.PanelistOfflineView;

import com.application.project.model.PanelistOfflineDriveViewResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/panelistoff/drives")
public class PanelistOfflineDriveController {

    private final PanelistOfflineDriveService service;

    public PanelistOfflineDriveController(PanelistOfflineDriveService service) {
        this.service = service;
    }

    @GetMapping("/{driveId}")
    public ResponseEntity<PanelistOfflineDriveViewResponse> getPanelistOfflineDriveView(
            @PathVariable Integer driveId) {

        return ResponseEntity.ok(
                service.getPanelistOfflineDriveView(driveId)
        );
    }
}
