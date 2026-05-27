package com.application.project.panAvaiOnDelete;

import com.application.project.api.PaneldeleteonApi;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PanelistOnDeleteAvailController implements PaneldeleteonApi {

    private final PanelistOnDeleteAvailService service;

    public PanelistOnDeleteAvailController(
            PanelistOnDeleteAvailService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<Void> deleteOnlineAvailability(Integer driveId) {

        service.deleteOnlineAvailability(driveId);

        return ResponseEntity.noContent().build();
    }
}