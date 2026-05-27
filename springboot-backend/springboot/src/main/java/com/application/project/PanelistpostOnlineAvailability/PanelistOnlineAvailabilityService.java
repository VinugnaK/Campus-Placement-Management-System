//updating his availability for online drive by panelist for the first time
package com.application.project.PanelistpostOnlineAvailability;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import com.application.project.DriveDay.DriveDay;
import com.application.project.DriveDay.DriveDayRepository;
import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.OnlineSlot.OnlineSlot;
import com.application.project.OnlineSlot.OnlineSlotRepository;
import com.application.project.PanelistDrive.PanelistDrive;
import com.application.project.PanelistDrive.PanelistDriveRepository;
import com.application.project.SlotDriveDay.SlotDriveDay;
import com.application.project.SlotDriveDay.SlotDriveDayRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.OnlineAvailabilityRequest;
import com.application.project.model.OnlineAvailabilityRequestSelectionsInner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PanelistOnlineAvailabilityService {

    private final DriveRepository driveRepository;
    private final DriveDayRepository driveDayRepository;
    private final SlotDriveDayRepository slotDriveDayRepository;
    private final OnlineSlotRepository onlineSlotRepository;
    private final PanelistDriveRepository panelistDriveRepository;
    private final EmployeeRepository employeeRepository;

    public PanelistOnlineAvailabilityService(
            DriveRepository driveRepository,
            DriveDayRepository driveDayRepository,
            SlotDriveDayRepository slotDriveDayRepository,
            OnlineSlotRepository onlineSlotRepository,
            PanelistDriveRepository panelistDriveRepository,
            EmployeeRepository employeeRepository) {

        this.driveRepository = driveRepository;
        this.driveDayRepository = driveDayRepository;
        this.slotDriveDayRepository = slotDriveDayRepository;
        this.onlineSlotRepository = onlineSlotRepository;
        this.panelistDriveRepository = panelistDriveRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public void applyOnlineAvailability(Integer driveId, OnlineAvailabilityRequest request) {

        // auth
        Integer empId = EmployeeContext.get();
        if (empId == null)
            throw new RuntimeException("Employee not logged in");

        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        String role = employee.getPannelistType();
        if (role == null)
            throw new RuntimeException("Only panelists can apply");

        // drive validation
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new RuntimeException("Drive not found"));

        if (!"ONLINE".equalsIgnoreCase(drive.getDriveType().getMode()))
            throw new RuntimeException("Not an online drive");

        // Already applied check..like if it is first time only it is post..if it like changing his availability it comes under put
        boolean alreadyApplied =
                onlineSlotRepository.existsByEmployee_IdAndSlotDriveDay_DriveDay_Drive_Id(empId, driveId);

        if (alreadyApplied)
            throw new RuntimeException("Already applied. Use UPDATE API.");

        // for each selected slot(coz multiple sllots can be selected)
        for (OnlineAvailabilityRequestSelectionsInner sel : request.getSelections()) {

            LocalDate date = sel.getDate();

            // Driveday
            DriveDay driveDay = driveDayRepository.findByDrive(drive)
                    .stream()
                    .filter(d -> d.getDates().equals(date))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Invalid drive date " + date));

            // Get panelist requirement for that day
            PanelistDrive requirement = panelistDriveRepository.findByDriveDay(driveDay)
                    .orElseThrow(() -> new RuntimeException(
                            "Panelist requirement missing for " + date));

            // calculation of applied count...but it is not stored in db
            long appliedCount =
                    onlineSlotRepository.countBySlotDriveDay_DriveDayAndEmployee_PannelistType(driveDay, role);

            int requiredLimit = switch (role.toUpperCase()) {
                case "HR" -> requirement.getPanelistHR();
                case "TECHNICAL" -> requirement.getPanelistTechnical();
                case "G13" -> requirement.getPanelistG13();
                default -> throw new RuntimeException("Invalid panelist role");
            };

            if (appliedCount >= requiredLimit)
                throw new RuntimeException("Capacity full for " + date);

            // finding slotdriveday
            SlotDriveDay slotDriveDay = slotDriveDayRepository.findAll()
                    .stream()
                    .filter(sdd ->
                            sdd.getDriveDay().getId().equals(driveDay.getId()) &&
                            sdd.getSlot().getStartTime().toString().equals(sel.getStartTime()) &&
                            sdd.getSlot().getEndTime().toString().equals(sel.getEndTime())
                    )
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Invalid slot"));

            // saving availability
            OnlineSlot onlineSlot = new OnlineSlot();
            onlineSlot.setEmployee(employee);
            onlineSlot.setSlotDriveDay(slotDriveDay);
            onlineSlotRepository.save(onlineSlot);
        }
    }
}