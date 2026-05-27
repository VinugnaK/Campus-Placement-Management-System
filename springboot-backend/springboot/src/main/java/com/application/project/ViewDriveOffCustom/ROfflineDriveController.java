package com.application.project.ViewDriveOffCustom;

import com.application.project.api.RpofflineApi;
import com.application.project.model.OfflineDriveViewResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ROfflineDriveController implements RpofflineApi {

    private final ROfflineDriveService viewDriveService;

    public ROfflineDriveController(ROfflineDriveService viewDriveService) {
        this.viewDriveService = viewDriveService;
    }

    @Override
    public ResponseEntity<OfflineDriveViewResponse> getRecruiterDriveView(Integer driveId) {
        return ResponseEntity.ok(
                viewDriveService.getOfflineDriveView(driveId)
        );
    }
}
