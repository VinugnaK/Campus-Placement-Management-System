//panelist posting his availability for the first time
package com.application.project.PanelistpostOfflineAvailability;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import com.application.project.DriveDay.DriveDay;
import com.application.project.DriveDay.DriveDayRepository;
import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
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

@Service
public class PanelistAvailabilityPostOfflineService {

    private final DriveRepository driveRepository;
    private final DriveDayRepository driveDayRepository;
    private final PanelistAvailabilityRepository availabilityRepository;
    private final PanelistDriveRepository panelistDriveRepository;
    private final EmployeeRepository employeeRepository;

    public PanelistAvailabilityPostOfflineService(
            DriveRepository driveRepository,
            DriveDayRepository driveDayRepository,
            PanelistAvailabilityRepository availabilityRepository,
            PanelistDriveRepository panelistDriveRepository,
            EmployeeRepository employeeRepository) {

        this.driveRepository = driveRepository;
        this.driveDayRepository = driveDayRepository;
        this.availabilityRepository = availabilityRepository;
        this.panelistDriveRepository = panelistDriveRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public void postOfflineAvailability(Integer driveId, OfflineAvailabilityRequest request) {

 //auth

        Integer empId = EmployeeContext.get();
        if (empId == null)
            throw new RuntimeException("Employee not logged in");

        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (employee.getPannelistType() == null)
            throw new RuntimeException("Employee is not a panelist");

        String role = employee.getPannelistType().trim().toUpperCase();


        //drive validation

        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new RuntimeException("Drive not found"));

        if (!"OFFLINE".equalsIgnoreCase(drive.getDriveType().getMode()))
            throw new RuntimeException("Not an offline drive");


       //first time apply check

        boolean alreadyApplied =
                availabilityRepository.existsByEmployee_IdAndDriveDay_Drive_Id(empId, driveId);

        if (alreadyApplied)
            throw new RuntimeException("Already applied. Use UPDATE API.");


       //validation of requested dates

        List<LocalDate> requestedDates = request.getDriveDays();

        List<DriveDay> selectedDays = driveDayRepository.findByDrive(drive)
                .stream()
                .filter(dd -> requestedDates.contains(dd.getDates()))
                .collect(Collectors.toList());

        if (selectedDays.size() != requestedDates.size())
            throw new RuntimeException("Invalid drive day selection");


        //per day capacity  validation

        for (DriveDay day : selectedDays) {

           
            PanelistDrive requirement = panelistDriveRepository
                    .findByDriveDay(day)
                    .orElseThrow(() ->
                            new RuntimeException("Panelist requirement missing for " + day.getDates()));
//applied count is calculated but not stored in db
            long appliedCount =
                    availabilityRepository.countByDriveDayAndEmployee_PannelistType(day, role);

            int requiredLimit;

            switch (role) {
                case "HR":
                    requiredLimit = requirement.getPanelistHR();
                    break;
                case "TECHNICAL":
                    requiredLimit = requirement.getPanelistTechnical();
                    break;
                case "G13":
                    requiredLimit = requirement.getPanelistG13();
                    break;
                default:
                    throw new RuntimeException("Employee role not allowed as panelist: " + role);
            }

            if (appliedCount >= requiredLimit)
                throw new RuntimeException("Capacity full for " + day.getDates());
        }


       //saving availability
        for (DriveDay day : selectedDays) {
            PanelistAvailability availability = new PanelistAvailability();
            availability.setEmployee(employee);
            availability.setDriveDay(day);
            availabilityRepository.save(availability);
        }

        
    }
}