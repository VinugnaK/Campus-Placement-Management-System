package com.application.project.PutDriveOnline;

import com.application.project.api.RputonApi;
import com.application.project.model.UpdateOnlineDriveRequest;
import com.application.project.model.CreateOnlineDriveResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PutDriveOnlineController implements RputonApi {

    private final PutDriveOnlineService service;

    public PutDriveOnlineController(PutDriveOnlineService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<CreateOnlineDriveResponse> updateOnlineDrive(
            Integer driveId,
            UpdateOnlineDriveRequest request
    ) {

        CreateOnlineDriveResponse response =
                service.updateOnlineDrive(driveId, request);

        return ResponseEntity.ok(response);
    }
}