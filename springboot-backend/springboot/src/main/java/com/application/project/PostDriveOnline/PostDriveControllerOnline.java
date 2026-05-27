package com.application.project.PostDriveOnline;

import com.application.project.api.RpostonApi;
import com.application.project.model.CreateOnlineDriveRequest;
import com.application.project.model.CreateOnlineDriveResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PostDriveControllerOnline implements RpostonApi {

    private final PostDriveServiceOnline postDriveServiceOnline;

    public PostDriveControllerOnline(PostDriveServiceOnline postDriveServiceOnline) {
        this.postDriveServiceOnline = postDriveServiceOnline;
    }

    @Override
    public ResponseEntity<CreateOnlineDriveResponse> scheduleOnlineDrive(
            CreateOnlineDriveRequest request
    ) {

        CreateOnlineDriveResponse response =
                postDriveServiceOnline.createOnlineDrive(request);

        return ResponseEntity.status(201).body(response);
    }
}