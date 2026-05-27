package com.application.project.ViewDriveOnlCustom;

import com.application.project.api.RponlineApi;
import com.application.project.model.OnlineDriveViewResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ROnlineController implements RponlineApi {

    private final ViewDriveService viewDriveService;

    public ROnlineController(ViewDriveService viewDriveService) {
        this.viewDriveService = viewDriveService;
    }

    @Override
    public ResponseEntity<OnlineDriveViewResponse> getOnlineDriveView(Integer driveId) {
        return ResponseEntity.ok(
                viewDriveService.getOnlineDriveView(driveId)
        );
    }
}
