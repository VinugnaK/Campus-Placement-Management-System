package com.application.project.panAvaiOffDelete;

import com.application.project.api.PaneldeleteoffApi;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PanelistOffDeleteAvailController implements PaneldeleteoffApi {

    private final PanelistOffDeleteAvailService service;

    public PanelistOffDeleteAvailController(
            PanelistOffDeleteAvailService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<Void> deleteOfflineAvailability(Integer driveId) {

        service.deleteOfflineAvailability(driveId);

        return ResponseEntity.noContent().build();
    }
}