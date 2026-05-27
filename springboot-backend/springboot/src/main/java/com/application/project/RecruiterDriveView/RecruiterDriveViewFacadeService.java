//combined call for recruiter for viewing a drive
package com.application.project.RecruiterDriveView;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import com.application.project.ViewDriveOffCustom.ROfflineDriveService;
import com.application.project.ViewDriveOnlCustom.ViewDriveService;
import org.springframework.stereotype.Service;

@Service
public class RecruiterDriveViewFacadeService {

    private final DriveRepository driveRepository;
    private final ROfflineDriveService offlineService;
    private final ViewDriveService onlineService;

    public RecruiterDriveViewFacadeService(
            DriveRepository driveRepository,
            ROfflineDriveService offlineService,
            ViewDriveService onlineService) {

        this.driveRepository = driveRepository;
        this.offlineService = offlineService;
        this.onlineService = onlineService;
    }

    public Object getDriveView(Integer driveId) {

        //  fetch drive
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new RuntimeException("Drive not found"));

        // decide ONLINE / OFFLINE
        String mode = drive.getDriveType().getMode();

        //delegate to correct service
        if ("ONLINE".equalsIgnoreCase(mode)) {
            return onlineService.getOnlineDriveView(driveId);
        } else {
            return offlineService.getOfflineDriveView(driveId);
        }
    }
}