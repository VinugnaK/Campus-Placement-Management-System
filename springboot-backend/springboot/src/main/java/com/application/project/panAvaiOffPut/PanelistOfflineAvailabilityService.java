//panelist updating his availability for an offline drive
package com.application.project.panAvaiOffPut;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import com.application.project.DriveDay.DriveDay;
import com.application.project.DriveDay.DriveDayRepository;
import com.application.project.Employee.Employee;
import com.application.project.PanelistAvailability.PanelistAvailability;
import com.application.project.PanelistAvailability.PanelistAvailabilityRepository;
import com.application.project.PanelistDrive.PanelistDrive;
import com.application.project.PanelistDrive.PanelistDriveRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.OfflineAvailabilityRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.ArrayList;
@Service
public class PanelistOfflineAvailabilityService {

    private final DriveRepository driveRepository;
    private final DriveDayRepository driveDayRepository;
    private final PanelistAvailabilityRepository availabilityRepository;
    private final PanelistDriveRepository panelistDriveRepository;

    public PanelistOfflineAvailabilityService(
            DriveRepository driveRepository,
            DriveDayRepository driveDayRepository,
            PanelistAvailabilityRepository availabilityRepository,
            PanelistDriveRepository panelistDriveRepository) {

        this.driveRepository = driveRepository;
        this.driveDayRepository = driveDayRepository;
        this.availabilityRepository = availabilityRepository;
        this.panelistDriveRepository = panelistDriveRepository;
    }

    @Transactional
    public void updateOfflineAvailability(
            Integer driveId,
            OfflineAvailabilityRequest request) {

        // Validate drive
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new RuntimeException("Drive not found"));

        if (!"OFFLINE".equalsIgnoreCase(drive.getDriveType().getMode())) {
            throw new RuntimeException("Not an offline drive");
        }

        // Logged-in employee
        Integer employeeId = EmployeeContext.get();
        if (employeeId == null) {
            throw new RuntimeException("Employee not logged in");
        }
        String status = drive.getDriveStatus().getStatusName();

        if (!"Scheduled".equalsIgnoreCase(status)) {
            throw new RuntimeException(
                    "Availability can only be updated for Scheduled drives"
            );
        }

        // Requested dates
        List<LocalDate> requestedDates = request.getDriveDays();

        // Fetch drive days
        List<DriveDay> driveDays = driveDayRepository.findByDrive(drive);

        List<DriveDay> selectedDays = driveDays.stream()
                .filter(d -> requestedDates.contains(d.getDates()))
                .toList();

        if (selectedDays.size() != requestedDates.size()) {
            throw new RuntimeException("Invalid drive day selection");
        }

        // frtching panelist requirement
        PanelistDrive requirement = panelistDriveRepository.findAll()
                .stream()
                .filter(p -> p.getDriveDay().getDrive().getId().equals(driveId))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Panelist requirement not found"));

        // Validate capacity PER DAY
        for (DriveDay day : selectedDays) {

            long hrCount =
                    availabilityRepository
                            .countByDriveDayAndEmployee_PannelistType(day, "HR");

            long techCount =
                    availabilityRepository
                            .countByDriveDayAndEmployee_PannelistType(day, "TECHNICAL");

            long g13Count =
                    availabilityRepository
                            .countByDriveDayAndEmployee_PannelistType(day, "G13");

            if (requirement.getPanelistHR() != null &&
                    hrCount >= requirement.getPanelistHR()) {
                throw new RuntimeException(
                        "HR capacity exceeded for " + day.getDates());
            }

            if (requirement.getPanelistTechnical() != null &&
                    techCount >= requirement.getPanelistTechnical()) {
                throw new RuntimeException(
                        "Technical capacity exceeded for " + day.getDates());
            }

            if (requirement.getPanelistG13() != null &&
                    g13Count >= requirement.getPanelistG13()) {
                throw new RuntimeException(
                        "G13 capacity exceeded for " + day.getDates());
            }
        }

       
        //deleting the old ones...and adding new days
        availabilityRepository.deleteByEmployee_IdAndDriveDay_Drive_Id(employeeId, driveId);
        // Save new availability
        Employee emp = new Employee();
        emp.setId(employeeId);

        for (DriveDay day : selectedDays) {
        	boolean exists = availabilityRepository
        		    .existsByEmployeeIdAndDriveDay(employeeId, day);

        		if (exists) {
        		    throw new RuntimeException("Already marked availability for " + day.getDates());
        		}
            PanelistAvailability availability = new PanelistAvailability();
            availability.setEmployee(emp);
            availability.setDriveDay(day);
            availabilityRepository.save(availability);
        }
    }
}