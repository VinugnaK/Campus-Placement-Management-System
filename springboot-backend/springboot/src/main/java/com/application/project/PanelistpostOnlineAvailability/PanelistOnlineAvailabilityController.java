package com.application.project.PanelistpostOnlineAvailability;

import com.application.project.api.PanelavailapplyonlineApi;
import com.application.project.model.OnlineAvailabilityRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PanelistOnlineAvailabilityController
        implements PanelavailapplyonlineApi {

    private final PanelistOnlineAvailabilityService service;

    public PanelistOnlineAvailabilityController(
            PanelistOnlineAvailabilityService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<Void> applyOnlineDriveAvailability(
            Integer driveId,
            OnlineAvailabilityRequest onlineAvailabilityRequest) {

        service.applyOnlineAvailability(driveId, onlineAvailabilityRequest);
        return ResponseEntity.status(201).build();
    }
}
