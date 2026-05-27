package com.application.project.RpAllDrives;

import com.application.project.api.RpallApi;
import com.application.project.model.DriveListCardResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RpAllDriveController implements RpallApi {

    private final RpAllDriveService rpAllDriveService;
    private final HttpServletRequest request;

    public RpAllDriveController(
            RpAllDriveService rpAllDriveService,
            HttpServletRequest request) {

        this.rpAllDriveService = rpAllDriveService;
        this.request = request;
    }

    @Override
    public ResponseEntity<List<DriveListCardResponse>> getAllDrivesForRecruiter() {

        String type = request.getParameter("type");
        String status = request.getParameter("status");
        String college = request.getParameter("college");

        return ResponseEntity.ok(
                rpAllDriveService.getAllDrivesForRecruiter(type, status, college)
        );
    }
}