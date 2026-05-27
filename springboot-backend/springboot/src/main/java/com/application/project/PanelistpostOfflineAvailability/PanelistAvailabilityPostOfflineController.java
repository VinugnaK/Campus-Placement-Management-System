package com.application.project.PanelistpostOfflineAvailability;

import com.application.project.api.PanelavailapplyofflineApi;
import com.application.project.model.OfflineAvailabilityRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class PanelistAvailabilityPostOfflineController
        implements PanelavailapplyofflineApi {

    private final PanelistAvailabilityPostOfflineService service;

    public PanelistAvailabilityPostOfflineController(
            PanelistAvailabilityPostOfflineService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<Void> applyOfflineDriveAvailability(
            Integer driveId,
            OfflineAvailabilityRequest request) {

        service.postOfflineAvailability(driveId, request);
        return ResponseEntity.status(201).build();
    }
}
