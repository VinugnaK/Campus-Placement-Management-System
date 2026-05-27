package com.application.project.panAvaiOffPut;

import com.application.project.model.OfflineAvailabilityRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/panelavailupdateoffline/offline")
public class PanelistOfflineAvailabilityController {

    private final PanelistOfflineAvailabilityService service;

    public PanelistOfflineAvailabilityController(
            PanelistOfflineAvailabilityService service) {
        this.service = service;
    }

    @PutMapping("/drives/{driveId}/availability")
    public ResponseEntity<Void> updateOfflineDriveAvailability(
            @PathVariable Integer driveId,
            @RequestBody OfflineAvailabilityRequest request) {

        service.updateOfflineAvailability(driveId, request);
        return ResponseEntity.ok().build();
    }
}
