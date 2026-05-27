//IGNOREE
package com.application.project.PostDrive;
//combined(OPTIONAL)
import com.application.project.PostDriveOffline.PostDriveServiceOffline;
import com.application.project.PostDriveOnline.PostDriveServiceOnline;
import com.application.project.model.CreateOfflineDriveRequest;
import com.application.project.model.CreateOnlineDriveRequest;
import org.springframework.stereotype.Service;

@Service
public class RecruiterPostDriveFacadeService {

    private final PostDriveServiceOffline offlineService;
    private final PostDriveServiceOnline onlineService;

    public RecruiterPostDriveFacadeService(
            PostDriveServiceOffline offlineService,
            PostDriveServiceOnline onlineService) {

        this.offlineService = offlineService;
        this.onlineService = onlineService;
    }

    public void createDrive(Object request) {

        // Decide based on request type coming from Swagger / FE
        if (request instanceof CreateOnlineDriveRequest onlineRequest) {
            onlineService.createOnlineDrive(onlineRequest);
            return;
        }

        if (request instanceof CreateOfflineDriveRequest offlineRequest) {
            offlineService.createOfflineDrive(offlineRequest);
            return;
        }

        throw new RuntimeException("Invalid drive request type");
    }
}