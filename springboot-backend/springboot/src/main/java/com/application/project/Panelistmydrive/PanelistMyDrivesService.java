//panelist viewing all his drives
package com.application.project.Panelistmydrive;

import com.application.project.Drive.Drive;
import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.OnlineSlot.OnlineSlot;
import com.application.project.OnlineSlot.OnlineSlotRepository;
import com.application.project.PanelistAvailability.PanelistAvailabilityRepository;
import com.application.project.collegedrive.CollegeDriveRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.*;

import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PanelistMyDrivesService {

    private final PanelistAvailabilityRepository availabilityRepository;
    private final OnlineSlotRepository onlineSlotRepository;
    private final CollegeDriveRepository collegeDriveRepository;
    private final EmployeeRepository employeeRepository;

    public PanelistMyDrivesService(
            PanelistAvailabilityRepository availabilityRepository,
            OnlineSlotRepository onlineSlotRepository,
            CollegeDriveRepository collegeDriveRepository,
            EmployeeRepository employeeRepository) {

        this.availabilityRepository = availabilityRepository;
        this.onlineSlotRepository = onlineSlotRepository;
        this.collegeDriveRepository = collegeDriveRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<PanelistMyDriveCardResponse> getMyAppliedDrives() {

        Integer employeeId = EmployeeContext.get();
        if (employeeId == null) {
            throw new RuntimeException("Unauthorized");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (employee.getPannelistType() == null) {
            throw new RuntimeException("Only panelists can access this endpoint");
        }

        Set<Drive> allDrives = new HashSet<>();

        // OFFLINE drives
        availabilityRepository.findByEmployee_Id(employeeId)
                .forEach(pa ->
                        allDrives.add(pa.getDriveDay().getDrive())
                );

        // ONLINE drives
        onlineSlotRepository.findByEmployee_Id(employeeId)
                .forEach(slot -> {
                    if (slot.getSlotDriveDay() != null
                            && slot.getSlotDriveDay().getDriveDay() != null
                            && slot.getSlotDriveDay().getDriveDay().getDrive() != null) {

                        allDrives.add(
                                slot.getSlotDriveDay()
                                        .getDriveDay()
                                        .getDrive()
                        );
                    }
                });

        return allDrives.stream()
                .map(this::mapToCard)
                .collect(Collectors.toList());
    }

    private PanelistMyDriveCardResponse mapToCard(Drive drive) {

        PanelistMyDriveCardResponse card =
                new PanelistMyDriveCardResponse();
        
        card.setId(drive.getId().longValue());

        card.setDriveType(
                "ONLINE".equalsIgnoreCase(drive.getDriveType().getMode())
                        ? PanelistMyDriveCardResponse.DriveTypeEnum.ONLINE
                        : PanelistMyDriveCardResponse.DriveTypeEnum.OFFLINE
        );

        DriveStatuss status = new DriveStatuss();
        status.setStatusName(drive.getDriveStatus().getStatusName());
        card.setDriveStatus(status);

        card.setStartDate(drive.getStartDate());
        card.setEndDate(drive.getEndDate());

        List<Collegeee> colleges =
                collegeDriveRepository.findByDrive_Id(drive.getId())
                        .stream()
                        .map(cd -> {
                            Collegeee c = new Collegeee();
                            c.setCollegeName(cd.getCollege().getName());
                            return c;
                        })
                        .toList();

        card.setColleges(colleges);

        return card;
    }
}