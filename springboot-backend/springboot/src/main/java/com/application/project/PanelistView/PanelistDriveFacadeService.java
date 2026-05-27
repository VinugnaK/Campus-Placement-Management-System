package com.application.project.PanelistView;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import com.application.project.PanelistOfflineView.PanelistOfflineDriveService;
import com.application.project.PanelistOnlineView.PanelistOnlineDriveService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PanelistDriveFacadeService {

    private final DriveRepository driveRepository;
    private final PanelistOfflineDriveService offlineService;
    private final PanelistOnlineDriveService onlineService;

    public PanelistDriveFacadeService(
            DriveRepository driveRepository,
            PanelistOfflineDriveService offlineService,
            PanelistOnlineDriveService onlineService) {

        this.driveRepository = driveRepository;
        this.offlineService = offlineService;
        this.onlineService = onlineService;
    }

    public Object getPanelistDriveView(Integer driveId) {

        // Drive  not found
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Drive not found"
                ));

        String mode = drive.getDriveType().getMode();

        if ("OFFLINE".equalsIgnoreCase(mode)) {
            return offlineService.getPanelistOfflineDriveView(driveId);
        }

        if ("ONLINE".equalsIgnoreCase(mode)) {
            return onlineService.getPanelistOnlineDriveView(driveId);
        }

        // Safety check (should never happen)
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid drive type"
        );
    }
}