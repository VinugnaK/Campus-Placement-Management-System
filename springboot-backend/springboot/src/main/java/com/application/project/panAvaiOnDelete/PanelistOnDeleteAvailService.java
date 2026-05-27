//panelist withdrawing his availability from that particular online drive
package com.application.project.panAvaiOnDelete;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.OnlineSlot.OnlineSlotRepository;
import com.application.project.context.EmployeeContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PanelistOnDeleteAvailService {

    private final OnlineSlotRepository onlineSlotRepository;
    private final EmployeeRepository employeeRepository;
    private final DriveRepository driveRepository;

    public PanelistOnDeleteAvailService(
            OnlineSlotRepository onlineSlotRepository,
            EmployeeRepository employeeRepository,
            DriveRepository driveRepository) {

        this.onlineSlotRepository = onlineSlotRepository;
        this.employeeRepository = employeeRepository;
        this.driveRepository = driveRepository;
    }

    @Transactional
    public void deleteOnlineAvailability(Integer driveId) {

        //  Get logged-in employee
        Integer empId = EmployeeContext.get();
        if (empId == null)
            throw new RuntimeException("Employee not logged in");

        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        //  Must be Pannelist
        if (!employee.getEmployeeStatus()
                .getDesignation()
                .equalsIgnoreCase("Pannelist"))
            throw new RuntimeException("Only panelist can delete availability");

        //  Drive validation
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new RuntimeException("Drive not found"));

        //  Must be ONLINE drive
        if (!"ONLINE".equalsIgnoreCase(drive.getDriveType().getMode()))
            throw new RuntimeException("Not an online drive");

        //  Must be Scheduled
        if (!"Scheduled".equalsIgnoreCase(
                drive.getDriveStatus().getStatusName()))
            throw new RuntimeException(
                    "Availability can only be deleted for Scheduled drives"
            );

        //  Must have applied
        boolean exists =
                onlineSlotRepository
                        .existsByEmployee_IdAndSlotDriveDay_DriveDay_Drive_Id(
                                empId,
                                driveId
                        );

        if (!exists)
            throw new RuntimeException("Panelist not applied to this drive");

        //  DELETE ONLY from onlineslot table
        onlineSlotRepository
                .deleteByEmployee_IdAndSlotDriveDay_DriveDay_Drive_Id(
                        empId,
                        driveId
                );
    }
}