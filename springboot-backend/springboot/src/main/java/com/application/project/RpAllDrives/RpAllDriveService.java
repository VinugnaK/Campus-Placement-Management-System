//drive card view for both recruiter and panelist
package com.application.project.RpAllDrives;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.OnlineSlot.OnlineSlotRepository;
import com.application.project.PanelistAvailability.PanelistAvailabilityRepository;
import com.application.project.collegedrive.CollegeDrive;
import com.application.project.collegedrive.CollegeDriveRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class RpAllDriveService {

    private final DriveRepository driveRepository;
    private final CollegeDriveRepository collegeDriveRepository;
    private final PanelistAvailabilityRepository panelistAvailabilityRepository;
    private final OnlineSlotRepository onlineSlotRepository;
    private final EmployeeRepository employeeRepository;

    public RpAllDriveService(
            DriveRepository driveRepository,
            CollegeDriveRepository collegeDriveRepository,
            PanelistAvailabilityRepository panelistAvailabilityRepository,
            OnlineSlotRepository onlineSlotRepository,
            EmployeeRepository employeeRepository
    ) {
        this.driveRepository = driveRepository;
        this.collegeDriveRepository = collegeDriveRepository;
        this.panelistAvailabilityRepository = panelistAvailabilityRepository;
        this.onlineSlotRepository = onlineSlotRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<DriveListCardResponse> getAllDrivesForRecruiter(
            String type,
            String status,
            String college) {

        Integer employeeId = EmployeeContext.get();
        if (employeeId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "User not logged in");
        }

        employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Employee not found"));

        List<Drive> drives;

        if (college != null && !college.isBlank()) {

            List<CollegeDrive> collegeDrives =
                    collegeDriveRepository
                            .findByCollege_NameStartingWithIgnoreCase(college);

            drives = collegeDrives.stream()
                    .map(CollegeDrive::getDrive)
                    .distinct()
                    .filter(d ->
                            (type == null || type.isBlank()
                                    || d.getDriveType().getMode().equalsIgnoreCase(type))
                                    &&
                            (status == null || status.isBlank()
                                    || d.getDriveStatus().getStatusName().equalsIgnoreCase(status))
                    )
                    .toList();

        } else {

            drives = driveRepository
                    .findByDriveType_ModeContainingIgnoreCaseAndDriveStatus_StatusNameContainingIgnoreCase(
                            type == null ? "" : type,
                            status == null ? "" : status
                    );
        }

        List<DriveListCardResponse> response = new ArrayList<>();

        for (Drive drive : drives) {

            DriveListCardResponse card = new DriveListCardResponse();
            
            card.setId(drive.getId().longValue());  
            card.setStartDate(drive.getStartDate());
            card.setEndDate(drive.getEndDate());

            card.setDriveType(
                    "ONLINE".equalsIgnoreCase(drive.getDriveType().getMode())
                            ? DriveListCardResponse.DriveTypeEnum.ONLINE
                            : DriveListCardResponse.DriveTypeEnum.OFFLINE
            );

            DriveStatuss ds = new DriveStatuss();
            ds.setStatusName(drive.getDriveStatus().getStatusName());
            card.setDriveStatus(ds);

            List<CollegeDrive> collegeDrives =
                    collegeDriveRepository.findByDrive_Id(drive.getId());

            if (!collegeDrives.isEmpty()) {

                Collegeee collegeee = new Collegeee();

                StringBuilder names = new StringBuilder();

                for (int i = 0; i < collegeDrives.size(); i++) {
                    names.append(collegeDrives.get(i)
                            .getCollege()
                            .getName());

                    if (i < collegeDrives.size() - 1) {
                        names.append(", ");
                    }
                }

                collegeee.setCollegeName(names.toString());
                card.setCollegeNames(collegeee);
            }

            int appliedCount;

            if ("ONLINE".equalsIgnoreCase(drive.getDriveType().getMode())) {

                appliedCount = (int)
                        onlineSlotRepository
                                .countBySlotDriveDay_DriveDay_Drive_Id(
                                        drive.getId()
                                );

            } else {

                appliedCount = (int)
                        panelistAvailabilityRepository
                                .countByDriveDay_Drive_Id(
                                        drive.getId()
                                );
            }

            card.setAppliedCount(appliedCount);
            response.add(card);
        }

        return response;
    }}