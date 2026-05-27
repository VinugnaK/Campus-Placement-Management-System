package com.application.project.PanelistOnlineView;

import com.application.project.api.PanelistonlneviewApi;
import com.application.project.model.PanelistOnlineDriveViewResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PanelistOnlineDriveController implements PanelistonlneviewApi {

    private final PanelistOnlineDriveService service;

    public PanelistOnlineDriveController(PanelistOnlineDriveService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<PanelistOnlineDriveViewResponse> getPanelistOnlineDriveView(
            Integer driveId) {

        return ResponseEntity.ok(
                service.getPanelistOnlineDriveView(driveId)
        );
    }
}
