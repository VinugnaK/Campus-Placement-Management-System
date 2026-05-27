package com.application.project.PutDriveOffline;

import com.application.project.api.RputoffApi;
import com.application.project.model.UpdateOfflineDriveRequest;
import com.application.project.model.CreateOfflineDriveResponse; 


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UpdateDriveControllerOffline implements RputoffApi {

    private final UpdateDriveServiceOffline updateDriveServiceOffline;

    public UpdateDriveControllerOffline(UpdateDriveServiceOffline updateDriveServiceOffline) {
        this.updateDriveServiceOffline = updateDriveServiceOffline;
    }

    @Override
    public ResponseEntity<CreateOfflineDriveResponse> updateOfflineDrive(
            Integer driveId,
            UpdateOfflineDriveRequest request
    ) {
        CreateOfflineDriveResponse response =
                updateDriveServiceOffline.updateOfflineDrive(driveId, request);

        return ResponseEntity.ok(response);
    }
}