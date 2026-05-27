//panelist withdrawing his availability from that particular offline drive
package com.application.project.panAvaiOffDelete;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.PanelistAvailability.PanelistAvailabilityRepository;
import com.application.project.context.EmployeeContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PanelistOffDeleteAvailService {

    private final PanelistAvailabilityRepository availabilityRepository;
    private final EmployeeRepository employeeRepository;
    private final DriveRepository driveRepository;

    public PanelistOffDeleteAvailService(
            PanelistAvailabilityRepository availabilityRepository,
            EmployeeRepository employeeRepository,
            DriveRepository driveRepository) {

        this.availabilityRepository = availabilityRepository;
        this.employeeRepository = employeeRepository;
        this.driveRepository = driveRepository;
    }

    @Transactional
    public void deleteOfflineAvailability(Integer driveId) {

        Integer empId = EmployeeContext.get();

        if (empId == null)
            throw new RuntimeException("Employee not logged in");

        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (!employee.getEmployeeStatus()
                .getDesignation()
                .equalsIgnoreCase("Pannelist"))
            throw new RuntimeException("Only panelist can delete availability");

        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new RuntimeException("Drive not found"));

        if (!"OFFLINE".equalsIgnoreCase(drive.getDriveType().getMode()))
            throw new RuntimeException("Not an offline drive");
        if (!"Scheduled".equalsIgnoreCase(
                drive.getDriveStatus().getStatusName())) {

            throw new RuntimeException(
                    "Availability can only be deleted for Scheduled drives"
            );
        }
        boolean exists =
                availabilityRepository
                        .existsByEmployee_IdAndDriveDay_Drive_Id(
                                empId,
                                driveId
                        );

        if (!exists)
            throw new RuntimeException("Panelist not applied to this drive");

        availabilityRepository
                .deleteByEmployee_IdAndDriveDay_Drive_Id(
                        empId,
                        driveId
                );
    }
}