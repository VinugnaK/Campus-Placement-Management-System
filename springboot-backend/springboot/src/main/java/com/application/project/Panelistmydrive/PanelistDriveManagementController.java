package com.application.project.Panelistmydrive;

import com.application.project.api.PanelistApi;
import com.application.project.model.PanelistMyDriveCardResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PanelistDriveManagementController implements PanelistApi {

    private final PanelistMyDrivesService panelistMyDrivesService;

    public PanelistDriveManagementController(
            PanelistMyDrivesService panelistMyDrivesService) {
        this.panelistMyDrivesService = panelistMyDrivesService;
    }

    @Override
    public ResponseEntity<List<PanelistMyDriveCardResponse>> getMyAppliedDrives() {
        return ResponseEntity.ok(
                panelistMyDrivesService.getMyAppliedDrives()
        );
    }
}
