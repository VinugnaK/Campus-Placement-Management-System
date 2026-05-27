package com.application.project.PostDriveOffline;

import com.application.project.api.RpostaffApi;
import com.application.project.model.CreateOfflineDriveRequest;
import com.application.project.model.CreateOfflineDriveResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PostDriveControllerOffline implements RpostaffApi {

    private final PostDriveServiceOffline postDriveServiceOffline;

    public PostDriveControllerOffline(PostDriveServiceOffline postDriveServiceOffline) {
        this.postDriveServiceOffline = postDriveServiceOffline;
    }

    @Override
    public ResponseEntity<CreateOfflineDriveResponse> scheduleOfflineDrive(
            CreateOfflineDriveRequest request) {

        CreateOfflineDriveResponse response =
                postDriveServiceOffline.createOfflineDrive(request);

        return ResponseEntity.status(201).body(response);
    }
}
